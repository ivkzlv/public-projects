package ru.projects.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectsArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import ru.projects.AbstractApplicationTest;

public class ImageServiceTest extends AbstractApplicationTest {

  @Autowired
  private ImageService imageService;

  @Autowired
  private MinioClient minioClient;

  @Value("${s3.bucket}")
  private String bucket;

  @BeforeEach
  public void setUp() {

    minioClient.removeObjects(RemoveObjectsArgs.builder()
        .bucket(bucket)
        .build());
  }

  @Test
  public void shouldSaveFile() throws Exception {

    byte[] expectedFileBytes = new byte[128];

    String actualFileId = imageService.save(
        new MockMultipartFile("file", "file.jpg", "image/png", expectedFileBytes));

    try (InputStream stream = minioClient.getObject(
        GetObjectArgs.builder().bucket(bucket).object(actualFileId).build())) {

      byte[] actualFileBytes = stream.readAllBytes();

      assertNotNull(actualFileId);
      assertArrayEquals(actualFileBytes, expectedFileBytes);
    }
  }

  @Test
  public void shouldReturnFile()
      throws Exception {

    String fileId = "some_id";
    byte[] expectedFileBytes = new byte[128];

    minioClient.putObject(
        PutObjectArgs.builder()
            .bucket(bucket)
            .object(fileId)
            .stream(new ByteArrayInputStream(expectedFileBytes), expectedFileBytes.length, -1)
            .build()
    );

    byte[] actualFileBytes = imageService.getImage(fileId);

    assertArrayEquals(expectedFileBytes, actualFileBytes);
  }
}
