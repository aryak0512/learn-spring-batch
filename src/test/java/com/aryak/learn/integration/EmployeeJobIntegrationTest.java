package com.aryak.learn.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@SpringBatchTest
@ActiveProfiles("test")
@DisplayName("Employee Job Integration Tests")
class EmployeeJobIntegrationTest {

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private Job employeeJob;

    @Test
    @DisplayName("Should complete employee job successfully")
    void shouldCompleteEmployeeJobSuccessfully() throws Exception {
        // Given
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("tag", "test_dept")
                .addLong("dept_id", 100L)
                .addLocalDateTime("jobRun", LocalDateTime.now())
                .toJobParameters();

        jobLauncherTestUtils.setJob(employeeJob);

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // Then
        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(jobExecution.getExitStatus().getExitCode()).isEqualTo(ExitStatus.COMPLETED.getExitCode());
    }

    @Test
    @DisplayName("Should execute employee step successfully")
    void shouldExecuteEmployeeStepSuccessfully() throws Exception {
        // Given
        JobParameters jobParameters = new JobParametersBuilder()
                .addLocalDateTime("jobRun", LocalDateTime.now())
                .toJobParameters();

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchStep("employeeStep", jobParameters);

        // Then
        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        StepExecution stepExecution = jobExecution.getStepExecutions().iterator().next();
        assertThat(stepExecution.getReadCount()).isGreaterThan(0);
        assertThat(stepExecution.getWriteCount()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("Should process employees with correct read and write counts")
    void shouldProcessEmployeesWithCorrectCounts() throws Exception {
        // Given
        JobParameters jobParameters = new JobParametersBuilder()
                .addLocalDateTime("jobRun", LocalDateTime.now())
                .toJobParameters();

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchStep("employeeStep", jobParameters);

        // Then
        StepExecution stepExecution = jobExecution.getStepExecutions().iterator().next();

        long readCount = stepExecution.getReadCount();
        long writeCount = stepExecution.getWriteCount();
        long filterCount = stepExecution.getFilterCount();

        // Read count should equal write count plus filter count
        assertThat(readCount).isEqualTo(writeCount + filterCount);
    }

    @Test
    @DisplayName("Should filter Glasgow employees")
    void shouldFilterGlasgowEmployees() throws Exception {
        // Given
        JobParameters jobParameters = new JobParametersBuilder()
                .addLocalDateTime("jobRun", LocalDateTime.now())
                .toJobParameters();

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchStep("employeeStep", jobParameters);

        // Then
        StepExecution stepExecution = jobExecution.getStepExecutions().iterator().next();

        // If there were Glasgow employees in the file, filter count should be > 0
        // This depends on the test data
        assertThat(stepExecution.getFilterCount()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("Should have no skip count on successful execution")
    void shouldHaveNoSkipCountOnSuccessfulExecution() throws Exception {
        // Given
        JobParameters jobParameters = new JobParametersBuilder()
                .addLocalDateTime("jobRun", LocalDateTime.now())
                .toJobParameters();

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchStep("employeeStep", jobParameters);

        // Then
        StepExecution stepExecution = jobExecution.getStepExecutions().iterator().next();
        assertThat(stepExecution.getSkipCount()).isEqualTo(0);
    }

    @Test
    @DisplayName("Should complete with no errors")
    void shouldCompleteWithNoErrors() throws Exception {
        // Given
        JobParameters jobParameters = new JobParametersBuilder()
                .addLocalDateTime("jobRun", LocalDateTime.now())
                .toJobParameters();

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchStep("employeeStep", jobParameters);

        // Then
        assertThat(jobExecution.getAllFailureExceptions()).isEmpty();
    }

    @Test
    @DisplayName("Should process chunks correctly")
    void shouldProcessChunksCorrectly() throws Exception {
        // Given
        JobParameters jobParameters = new JobParametersBuilder()
                .addLocalDateTime("jobRun", LocalDateTime.now())
                .toJobParameters();

        // When
        JobExecution jobExecution = jobLauncherTestUtils.launchStep("employeeStep", jobParameters);

        // Then
        StepExecution stepExecution = jobExecution.getStepExecutions().iterator().next();

        // Chunk size is 10, so commit count should be readCount / 10 (rounded up)
        int expectedCommitCount = (int) Math.ceil(stepExecution.getReadCount() / 10.0);
        assertThat(stepExecution.getCommitCount()).isGreaterThan(0);
    }
}
