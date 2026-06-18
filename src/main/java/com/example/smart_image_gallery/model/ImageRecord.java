package com.example.smart_image_gallery.model;

import lombok.Getter;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import java.util.List;

@Setter
@DynamoDbBean
public class ImageRecord {
    private String imageId;
    @Getter
    private String s3Url;
    @Getter
    private List<String> detectedLabels;

    @DynamoDbPartitionKey
    public String getImageId() {
        return imageId;
    }
}