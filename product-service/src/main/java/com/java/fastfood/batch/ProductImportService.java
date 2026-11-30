package com.java.fastfood.batch;

import com.java.fastfood.audit.AuditorAwareImpl;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductImportService {

    private final JobLauncher asyncJobLauncher;
    private final Job productCsvImportJob;
    private final JobExplorer jobExplorer;
    private final CsvImportHistoryRepository historyRepository;
    private final AuditorAwareImpl auditorAware;
    private final Path uploadDir;

    public ProductImportService(
            @Qualifier("asyncJobLauncher") JobLauncher asyncJobLauncher,
            Job productCsvImportJob,
            JobExplorer jobExplorer,
            CsvImportHistoryRepository historyRepository,
            AuditorAwareImpl auditorAware,
            @Value("${app.batch.import.upload-dir:/tmp/fastfood-imports}") String uploadDir) {
        this.asyncJobLauncher = asyncJobLauncher;
        this.productCsvImportJob = productCsvImportJob;
        this.jobExplorer = jobExplorer;
        this.historyRepository = historyRepository;
        this.auditorAware = auditorAware;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public ImportStartResponse startImport(MultipartFile file, boolean force) {
        if (file == null || file.isEmpty()) {
            throw new InvalidImportFileException("Uploaded CSV file must not be empty");
        }

        String safeFileName = validateAndExtractFileName(file.getOriginalFilename());
        byte[] content = readBytes(file);
        String fileHash = sha256Hex(content);

        if (!force) {
            checkNotDuplicate(fileHash, safeFileName);
        }

        Path storedFilePath = saveToUploadDirectory(safeFileName, content);
        String uploadedBy = auditorAware.getCurrentAuditor().orElse(AuditorAwareImpl.SYSTEM_AUDITOR);

        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("filePath", storedFilePath.toString())
                    .addString("fileHash", fileHash)
                    .addString("originalFileName", safeFileName)
                    .addLong("runId", System.currentTimeMillis())
                    .toJobParameters();

            JobExecution execution = asyncJobLauncher.run(productCsvImportJob, jobParameters);
            historyRepository.save(new CsvImportHistory(safeFileName, fileHash, execution.getId(), uploadedBy));

            return new ImportStartResponse(
                    execution.getId(),
                    execution.getStatus().name(),
                    safeFileName,
                    fileHash,
                    force
            );
        } catch (Exception e) {
            throw new IllegalStateException("Failed to launch CSV import batch job: " + e.getMessage(), e);
        }
    }

    public ImportStatusResponse getImportStatus(Long executionId) {
        JobExecution execution = jobExplorer.getJobExecution(executionId);
        if (execution == null) {
            throw new ImportExecutionNotFoundException(executionId);
        }

        long readCount = 0;
        long writeCount = 0;
        long filterCount = 0;
        long readSkipCount = 0;
        long processSkipCount = 0;
        long writeSkipCount = 0;

        for (StepExecution step : execution.getStepExecutions()) {
            readCount += step.getReadCount();
            writeCount += step.getWriteCount();
            filterCount += step.getFilterCount();
            readSkipCount += step.getReadSkipCount();
            processSkipCount += step.getProcessSkipCount();
            writeSkipCount += step.getWriteSkipCount();
        }

        long totalSkip = readSkipCount + processSkipCount + writeSkipCount;

        return new ImportStatusResponse(
                execution.getId(),
                execution.getJobInstance().getJobName(),
                execution.getStatus().name(),
                execution.getExitStatus().getExitCode(),
                execution.getStartTime(),
                execution.getEndTime(),
                readCount,
                writeCount,
                filterCount,
                totalSkip,
                readSkipCount,
                processSkipCount,
                writeSkipCount
        );
    }

    private String validateAndExtractFileName(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new InvalidImportFileException("File name must not be blank");
        }
        if (originalFilename.contains("..")
                || originalFilename.contains("/")
                || originalFilename.contains("\\")
                || originalFilename.contains("\0")) {
            throw new InvalidImportFileException("Invalid file name: path traversal is not allowed");
        }

        String fileName = Paths.get(originalFilename).getFileName().toString().trim();
        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new InvalidImportFileException("Only .csv files are supported");
        }
        return fileName;
    }

    private void checkNotDuplicate(String fileHash, String fileName) {
        Optional<CsvImportHistory> previous = historyRepository.findFirstByFileHashOrderByCreatedAtDesc(fileHash);
        if (previous.isEmpty()) {
            return;
        }

        CsvImportHistory record = previous.get();
        JobExecution previousExecution = jobExplorer.getJobExecution(record.getJobExecutionId());
        if (previousExecution == null || previousExecution.getStatus() != BatchStatus.FAILED) {
            throw new DuplicateImportException(
                    "File '" + fileName + "' (SHA-256: " + fileHash + ") was already imported in execution #"
                            + record.getJobExecutionId() + ". Pass force=true to re-run intentionally.");
        }
    }

    private Path saveToUploadDirectory(String safeFileName, byte[] content) {
        try {
            Files.createDirectories(uploadDir);
            Path targetPath = uploadDir.resolve(UUID.randomUUID() + "_" + safeFileName).normalize();
            if (!targetPath.startsWith(uploadDir)) {
                throw new InvalidImportFileException("Resolved file path escapes upload directory");
            }
            Files.write(targetPath, content);
            return targetPath;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store uploaded CSV file", e);
        }
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new InvalidImportFileException("Unable to read uploaded file content");
        }
    }

    private String sha256Hex(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}