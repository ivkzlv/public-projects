package ru.projects.configuration.s3;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({S3Properties.class})
public class S3Configuration {

  @Bean
  public MinioClient minioClient(S3Properties properties) throws Exception {
    MinioClient client = MinioClient.builder()
        .endpoint(properties.getUrl())
        .credentials(properties.getAccessKey(), properties.getSecretKey())
        .build();

    BucketExistsArgs bucketExistsArgs = BucketExistsArgs.builder()
        .bucket(properties.getBucket())
        .build();

    if (!client.bucketExists(bucketExistsArgs)) {
      client.makeBucket(MakeBucketArgs.builder()
          .bucket(properties.getBucket())
          .build());
    }

    return client;
  }
}
