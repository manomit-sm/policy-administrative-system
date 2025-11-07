package com.ipas.backend.util;

import com.ipas.backend.dto.event.PolicyDocumentDeletedEvent;
import com.ipas.backend.dto.response.PolicyDocumentUploadResponse;
import com.ipas.backend.dto.response.UploadMetadata;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;

@Component
@Slf4j
public class S3Upload {

    private final String bucketName;
    private final S3Client s3Client;

    private final String region;
    private final ExecutorService executor = Executors.newFixedThreadPool(8);
    private final String folder;

    public S3Upload(
            @Value("${aws.s3.bucket}") String bucketName,
            @Value("${aws.s3.folder}") String folder,
            S3Client s3Client,
            @Value("${aws.s3.region}") String region
    ) {
        this.bucketName = bucketName;
        this.s3Client = s3Client;
        this.region = region;
        this.folder = folder;
    }

    public PolicyDocumentUploadResponse futureFileUpload(MultipartFile file) {
        try {
            return uploadSingleLargeFileResumable(
                    file,
                    meta -> new PolicyDocumentUploadResponse(
                            meta.bucketName(),
                            meta.fileName(),
                            meta.contentType(),
                            meta.size()
                    )
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String genericDocumentUpload(MultipartFile file) {
        try {
            return uploadSingleLargeFileResumable(file, UploadMetadata::fileName);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private <T> T uploadSingleLargeFileResumable(
            MultipartFile file,
            Function<UploadMetadata, T> resultMapper
    ) throws IOException {

        var fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        CreateMultipartUploadResponse multipartUploadResponse = s3Client.createMultipartUpload(
                CreateMultipartUploadRequest.builder()
                        .bucket(bucketName)
                        .key(folder + "/" + fileName)
                        .contentType(file.getContentType())
                        .build()
        );
        var uploadId = multipartUploadResponse.uploadId();

        final long partSize = 5 * 1024 * 1024; // 5MB minimum
        List<CompletableFuture<CompletedPart>> partFutures = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream()) {
            byte[] buffer = new byte[(int) partSize];
            int bytesRead;
            int partNumber = 1;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                final int currentPartNumber = partNumber;
                final byte[] partBytes = Arrays.copyOf(buffer, bytesRead);

                CompletableFuture<CompletedPart> partFuture = CompletableFuture.supplyAsync(() -> {
                    UploadPartResponse uploadPartResponse = s3Client.uploadPart(
                            UploadPartRequest.builder()
                                    .bucket(bucketName)
                                    .key(folder + "/" + fileName)
                                    .uploadId(uploadId)
                                    .partNumber(currentPartNumber)
                                    .contentLength((long) partBytes.length)
                                    .build(),
                            RequestBody.fromBytes(partBytes)
                    );

                    return CompletedPart.builder()
                            .partNumber(currentPartNumber)
                            .eTag(uploadPartResponse.eTag())
                            .build();
                }, executor);

                partFutures.add(partFuture);
                partNumber++;
            }
        }

        // Wait for all uploads to complete
        CompletableFuture.allOf(partFutures.toArray(new CompletableFuture[0])).join();

        List<CompletedPart> allCompletedParts = partFutures.stream()
                .map(CompletableFuture::join)
                .sorted(Comparator.comparingInt(CompletedPart::partNumber))
                .toList();

        // Complete upload
        s3Client.completeMultipartUpload(
                CompleteMultipartUploadRequest.builder()
                        .bucket(bucketName)
                        .key(folder + "/" + fileName)
                        .uploadId(uploadId)
                        .multipartUpload(
                                CompletedMultipartUpload.builder()
                                        .parts(allCompletedParts)
                                        .build()
                        )
                        .build()
        );

        UploadMetadata metadata = new UploadMetadata(
                bucketName,
                fileName,
                file.getContentType(),
                file.getSize()
        );

        return resultMapper.apply(metadata);
    }

    public void deleteFile(String fileName) {
        s3Client.deleteObject(builder ->
                builder.bucket(bucketName).key(folder + "/" + fileName).build()
        );
    }

    public String preSignDownload(String key) {
        S3Presigner preSigner = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();

        GetObjectRequest.Builder get = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(folder + "/" + key);

        PresignedGetObjectRequest req = preSigner.presignGetObject(b ->
                b.signatureDuration(Duration.ofHours(1L)).getObjectRequest(get.build())
        );
        return req.url().toString();
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePolicyDocumentDelete(PolicyDocumentDeletedEvent policyDocumentDeletedEvent) {
        try {
            deleteFile(policyDocumentDeletedEvent.fileName());
            log.info("Deleted S3 file {} for user {}", policyDocumentDeletedEvent.fileName(), policyDocumentDeletedEvent.currentUserId());
        } catch (Exception e) {
            log.error("Failed to delete S3 file {}", policyDocumentDeletedEvent.fileName(), e);
        }
    }
}
