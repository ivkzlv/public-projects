package ru.projects;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = WebEnvironment.MOCK)
public abstract class AbstractApplicationTest {

  @Container
  private final static PostgreSQLContainer<?> POSTGRE_SQL_CONTAINER =
      new PostgreSQLContainer<>("postgres:14-alpine3.18")
          .withDatabaseName("test_db");

  @Container
  private final static MinIOContainer MIN_IO_CONTAINER =
      new MinIOContainer("minio/minio")
          .withUserName("access-key")
          .withPassword("secret-key");

  static {
    POSTGRE_SQL_CONTAINER.start();
    MIN_IO_CONTAINER.start();
  }

  @DynamicPropertySource
  static void setProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRE_SQL_CONTAINER::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRE_SQL_CONTAINER::getUsername);
    registry.add("spring.datasource.password", POSTGRE_SQL_CONTAINER::getPassword);

    registry.add("s3.url", MIN_IO_CONTAINER::getS3URL);
    registry.add("s3.access-key", MIN_IO_CONTAINER::getUserName);
    registry.add("s3.secret-key", MIN_IO_CONTAINER::getPassword);
  }
}
