package com.ttn.ecommerce.shared.storage;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CloudinaryService {

  private final Cloudinary cloudinary;

  public CloudinaryService(
          @Value("${app.cloudinary.cloud-name}") String cloudName,
          @Value("${app.cloudinary.api-key}")    String apiKey,
          @Value("${app.cloudinary.api-secret}") String apiSecret) {

    this.cloudinary = new Cloudinary(ObjectUtils.asMap(
      "cloud_name", cloudName,
      "api_key",    apiKey,
      "api_secret", apiSecret,
      "secure",     true
    ));
  }

  public String upload(MultipartFile file, String folder, String publicId) {
    try {
        validate(file);

        Map<String, Object> options = new HashMap<>();
        options.put("folder",        "ecommerce/" + folder);
        options.put("resource_type", "image");
        options.put("overwrite",     true);

        if (publicId != null && !publicId.isBlank()) {
            options.put("public_id", publicId);
        }

        Map<?, ?> result = cloudinary.uploader()
            .upload(file.getBytes(), options);

        String url = (String) result.get("secure_url");
        log.info("Uploaded to Cloudinary: {}", url);
        return url;

    } catch (IOException e) {
        log.error("Upload failed", e);
        throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
    }
  }

  public void delete(String imageUrl) {
    try {
      if (imageUrl == null || imageUrl.isBlank()) return;
      String publicId = extractPublicId(imageUrl);
      cloudinary.uploader().destroy(publicId,
          ObjectUtils.asMap("resource_type", "image"));
      log.info("Deleted from Cloudinary: {}", publicId);
    } catch (IOException e) {
      // Không throw — xóa ảnh fail không block flow chính
      log.warn("Failed to delete image from Cloudinary: {}", imageUrl);
    }
  }

  private void validate(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new BusinessException(ErrorCode.FILE_EMPTY);
    }
    if (file.getSize() > 5 * 1024 * 1024) {
      throw new BusinessException(ErrorCode.FILE_TOO_LARGE);
    }
    String contentType = file.getContentType();
    if (contentType == null || !contentType.startsWith("image/")) {
      throw new BusinessException(ErrorCode.FILE_INVALID_TYPE);
    }
  }

  private String extractPublicId(String url) {
    // https://res.cloudinary.com/cloud/image/upload/v123/ecommerce/categories/abc.jpg
    // → ecommerce/categories/abc
    String[] parts = url.split("/upload/");
    if (parts.length < 2) return url;
    String path = parts[1].replaceAll("v\\d+/", "");
    return path.replaceAll("\\.[^.]+$", "");
  }
}