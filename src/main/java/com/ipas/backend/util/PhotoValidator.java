package com.ipas.backend.util;

import com.ipas.backend.annotations.ValidPhoto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;
import java.util.Arrays;
import java.util.Objects;

public class PhotoValidator implements ConstraintValidator<ValidPhoto, MultipartFile> {

    private long maxSize;
    private String[] allowedExtensions;
    private boolean required;

    @Override
    public void initialize(ValidPhoto constraintAnnotation) {
        this.maxSize = constraintAnnotation.maxSize();
        this.allowedExtensions = constraintAnnotation.allowedExtensions();
        this.required = constraintAnnotation.required();
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        // Handle required
        if (required) {
            if (file == null || file.isEmpty()) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("Photo is required.")
                        .addConstraintViolation();
                return false;
            }
        } else {
            // Not required → allow null or empty
            if (file == null || file.isEmpty()) {
                return true;
            }
        }

        // Size validation
        if (file.getSize() > maxSize) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("File size exceeds the allowed limit (" + maxSize / (1024 * 1024) + "MB).")
                    .addConstraintViolation();
            return false;
        }

        // Extension validation
        if (allowedExtensions.length > 0) {
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                return false;
            }
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
            if (!Arrays.asList(allowedExtensions).contains(fileExtension)) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("Invalid file type. Allowed extensions: " + String.join(", ", allowedExtensions))
                        .addConstraintViolation();
                return false;
            }
        }

        return true;
    }
}
