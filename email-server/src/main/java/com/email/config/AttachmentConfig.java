package com.email.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.io.File;

@Configuration
public class AttachmentConfig {

    @Value("${email.attachment.path}")
    private String attachmentPath;

    public String getAttachmentPath() {
        return attachmentPath;
    }

    @PostConstruct
    public void init() {
        // 确保附件目录存在
        File dir = new File(attachmentPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
