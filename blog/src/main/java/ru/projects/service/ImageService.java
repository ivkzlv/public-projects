package ru.projects.service;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import java.io.InputStream;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.projects.configuration.s3.S3Properties;

@Service
@RequiredArgsConstructor
public class ImageService {

  private final MinioClient minioClient;
  private final S3Properties properties;

  public String save(MultipartFile file) throws Exception {
    String originalName = UUID.randomUUID().toString();

    minioClient.putObject(
        PutObjectArgs.builder()
            .bucket(properties.getBucket())
            .object(originalName)
            .stream(file.getInputStream(), file.getSize(), -1)
            .build()
    );

    return originalName;
  }

  public byte[] getImage(String id) throws Exception {
    try (InputStream stream = minioClient.getObject(
        GetObjectArgs.builder().bucket(properties.getBucket()).object(id).build())) {

      return stream.readAllBytes();
    }
  }
}
