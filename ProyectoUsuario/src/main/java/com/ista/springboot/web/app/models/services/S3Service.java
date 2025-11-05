package com.ista.springboot.web.app.models.services;

import java.io.File;

import org.springframework.stereotype.Service;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.S3Object;

@Service
public class S3Service {
    private final AmazonS3 amazonS3;

    public S3Service(AmazonS3 amazonS3) {
        this.amazonS3 = amazonS3;
    }

    public void uploadFile(String key, File file) {
        amazonS3.putObject("usuarioproyecto450", key, file);
    }

    public S3Object downloadFile(String key) {
        return amazonS3.getObject("usuarioproyecto450", key);
    }

    public void deleteFile(String key) {
        amazonS3.deleteObject("usuarioproyecto450", key);
    }
}
