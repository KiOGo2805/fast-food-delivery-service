package com.java.fastfood.batch;

import com.java.fastfood.domain.model.Product;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileParseException;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import java.nio.charset.StandardCharsets;

@Configuration
public class ProductBatchConfig {

    @Bean(name = "asyncJobLauncher")
    public JobLauncher asyncJobLauncher(JobRepository jobRepository) throws Exception {
        TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
        launcher.setJobRepository(jobRepository);
        SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor("csv-import-");
        launcher.setTaskExecutor(executor);
        launcher.afterPropertiesSet();
        return launcher;
    }

    @Bean
    @StepScope
    public FlatFileItemReader<ProductCsvRow> productCsvReader(
            @Value("#{jobParameters['filePath']}") String filePath) {
        return new FlatFileItemReaderBuilder<ProductCsvRow>()
                .name("productCsvReader")
                .resource(new FileSystemResource(filePath))
                .encoding(StandardCharsets.UTF_8.name())
                .linesToSkip(1)
                .delimited()
                .delimiter(",")
                .names("name", "description", "category", "price", "stockQuantity", "active")
                .targetType(ProductCsvRow.class)
                .build();
    }

    @Bean
    public JpaItemWriter<Product> productJpaWriter(EntityManagerFactory entityManagerFactory) {
        return new JpaItemWriterBuilder<Product>()
                .entityManagerFactory(entityManagerFactory)
                .usePersist(false) // merge коректно обробляє і нові сутності (id == null), і оновлені
                .build();
    }

    @Bean
    public Step importProductsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<ProductCsvRow> productCsvReader,
            ProductCsvItemProcessor productCsvItemProcessor,
            JpaItemWriter<Product> productJpaWriter,
            ProductBatchListeners listeners,
            @Value("${app.batch.import.chunk-size:5}") int chunkSize,
            @Value("${app.batch.import.skip-limit:10}") int skipLimit) {

        return new StepBuilder("importProductsStep", jobRepository)
                .<ProductCsvRow, Product>chunk(chunkSize, transactionManager)
                .reader(productCsvReader)
                .processor(productCsvItemProcessor)
                .writer(productJpaWriter)
                .faultTolerant()
                .skipLimit(skipLimit)
                .skip(FlatFileParseException.class)
                .skip(CsvRowValidationException.class)
                .listener((org.springframework.batch.core.StepExecutionListener) listeners)
                .listener((org.springframework.batch.core.SkipListener<ProductCsvRow, Product>) listeners)
                .build();
    }

    @Bean
    public Job productCsvImportJob(JobRepository jobRepository, Step importProductsStep) {
        return new JobBuilder("productCsvImportJob", jobRepository)
                .start(importProductsStep)
                .build();
    }
}