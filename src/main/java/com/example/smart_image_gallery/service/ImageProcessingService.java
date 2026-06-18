package com.example.smart_image_gallery.service;

import com.example.smart_image_gallery.model.ImageRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.rekognition.RekognitionClient;
import software.amazon.awssdk.services.rekognition.model.DetectLabelsRequest;
import software.amazon.awssdk.services.rekognition.model.Image;
import software.amazon.awssdk.services.rekognition.model.S3Object;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ImageProcessingService {

    private final S3Client s3Client;
    private final RekognitionClient rekognitionClient;
    private final DynamoDbTable<ImageRecord> dynamoDbTable;

    @Value("${app.s3.bucket-name}")
    private String bucketName;

    public ImageProcessingService(S3Client s3Client, RekognitionClient rekognitionClient,
                                  DynamoDbEnhancedClient enhancedClient,
                                  @Value("${app.dynamodb.table-name}") String tableName) {
        this.s3Client = s3Client;
        this.rekognitionClient = rekognitionClient;
        this.dynamoDbTable = enhancedClient.table(tableName, TableSchema.fromBean(ImageRecord.class));
    }

    public ImageRecord processAndSaveImage(MultipartFile file) throws IOException {
        String imageId = UUID.randomUUID().toString();
        String fileName = imageId + "-" + file.getOriginalFilename();

        // 1. Upload to S3 (Grade 7)
        s3Client.putObject(PutObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .build(), RequestBody.fromBytes(file.getBytes()));

        // 2. Analyze with Rekognition (Grade 10)
        DetectLabelsRequest detectLabelsRequest = DetectLabelsRequest.builder()
                .image(Image.builder()
                        .s3Object(S3Object.builder().bucket(bucketName).name(fileName).build())
                        .build())
                .maxLabels(5)
                .minConfidence(75F)
                .build();

        List<String> labels = rekognitionClient.detectLabels(detectLabelsRequest).labels().stream()
                .map(label -> label.name())
                .collect(Collectors.toList());

        // 3. Save to DynamoDB (Grade 5)
        ImageRecord record = new ImageRecord();
        record.setImageId(imageId);
        record.setS3Url("https://" + bucketName + ".s3.amazonaws.com/" + fileName);
        record.setDetectedLabels(labels);

        dynamoDbTable.putItem(record);

        return record;
    }
}