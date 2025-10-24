package ru.projects.configuration.s3;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties("s3")
public class S3Properties {

  private String url;
  private String accessKey;
  private String secretKey;
  private String bucket;
}
