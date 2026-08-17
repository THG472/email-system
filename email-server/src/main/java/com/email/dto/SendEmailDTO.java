package com.email.dto;

import lombok.Data;

import java.util.List;

@Data
public class SendEmailDTO {
    private Long senderId;
    private String subject;
    private String content;
    private String attachments;        // 附件JSON字符串
    private List<Long> recipientIds; // 选择的用户ID列表
    private Long groupId;            // 或选择某个群组（可选）
    private Integer isDraft;         // 0-直接发送, 1-存草稿
}
