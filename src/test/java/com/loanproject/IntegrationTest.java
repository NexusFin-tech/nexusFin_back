package com.loanproject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** 실제 PostgreSQL(Testcontainers)과 Flyway 마이그레이션으로 전체 컨텍스트를 띄우는 테스트의 부모 클래스. */
@SpringBootTest(properties = {
        "JWT_SECRET=" + IntegrationTest.TEST_JWT_SECRET,
        "DB_PASSWORD=unused-overridden-by-testcontainers"
})
@AutoConfigureMockMvc
@Import(IntegrationTest.PostgresConfig.class)
public abstract class IntegrationTest {

    protected static final String TEST_JWT_SECRET = "test-only-secret-test-only-secret-0123456789";

    @Autowired
    protected MockMvc mockMvc;

    @TestConfiguration(proxyBeanMethods = false)
    static class PostgresConfig {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:17");
        }
    }
}
