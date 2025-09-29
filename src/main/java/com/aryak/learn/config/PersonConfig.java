package com.aryak.learn.config;

import com.aryak.batchprofiler.BatchProfiler;
import com.aryak.learn.model.Person;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import static java.lang.Integer.MAX_VALUE;

@Configuration
public class PersonConfig {

    @Bean
    public FlatFileItemReader<Person> personItemReader() {
        return new FlatFileItemReaderBuilder<Person>()
                .name("personItemReader")
                .resource(new ClassPathResource("mock-data.csv"))
                .delimited()
                .names("id", "firstName", "lastName", "email", "gender", "ipAddress")
                .fieldSetMapper(fieldSet -> {
                    Person p = new Person();
                    p.setId(fieldSet.readLong("id"));
                    p.setFirstName(fieldSet.readString("firstName"));
                    p.setLastName(fieldSet.readString("lastName"));
                    p.setEmail(fieldSet.readString("email"));
                    p.setGender(fieldSet.readString("gender"));
                    p.setIpAddress(fieldSet.readString("ipAddress"));
                    return p;
                })
                .build();
    }

    @Bean
    public FlatFileItemWriter<Person> personItemWriter() {
        return new FlatFileItemWriterBuilder<Person>()
                .name("personItemWriter")
                .resource(new FileSystemResource("output.csv"))
                .delimited()
                .delimiter(",")
                .names("id", "firstName", "lastName", "email", "gender", "ipAddress")
                .build();
    }

    @Bean
    public Step personStep1(JobRepository jobRepository,
                            PlatformTransactionManager transactionManager,
                            ItemReader<Person> reader,
                            ItemProcessor<Person, Person> processor,
                            ItemWriter<Person> writer) {

        return new StepBuilder("step1", jobRepository)
                .<Person, Person>chunk(2, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(RuntimeException.class) // allow skip
                .skipLimit(MAX_VALUE) // max skip
                .build();
    }

    @Bean
    public Step personStep2(JobRepository jobRepository,
                            PlatformTransactionManager transactionManager,
                            ItemReader<Person> reader,
                            ItemProcessor<Person, Person> processor,
                            ItemWriter<Person> writer,
                            BatchProfiler profiler) {
        // Same as step1, but just for demo purposes
        return new StepBuilder("step2", jobRepository)
                .<Person, Person>chunk(2, transactionManager)
                .reader(reader)
                .listener(profiler)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(RuntimeException.class)
                .skipLimit(MAX_VALUE)
                .build();
    }

    @Bean
    public Job personJob(JobRepository jobRepository, Step personStep1, Step personStep2, BatchProfiler profiler) {
        return new JobBuilder("personJob", jobRepository)
                .listener(profiler)
                .start(personStep1)
                .next(personStep2)
                .build();
    }

}
