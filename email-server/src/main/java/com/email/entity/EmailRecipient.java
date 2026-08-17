package com.email.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("email_recipient")
public class EmailRecipient {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long emailId;
    private Long recipientId;
    private Integer recipientStatus; // 0-收件箱, 1-回收箱
    private Integer isRead;          // 0-未读, 1-已读
    private LocalDateTime readTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String recipientName;
    @TableField(exist = false)
    private String subject;          // 邮件主题
    @TableField(exist = false)
    private String senderName;       // 发件人名称
    @TableField(exist = false)
    private LocalDateTime emailCreateTime; // 邮件发送时间
}
