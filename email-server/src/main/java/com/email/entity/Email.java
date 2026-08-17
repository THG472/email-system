package com.email.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("email")
public class Email {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long senderId;
    private String subject;
    private String content;
    private String attachments;     // 附件路径列表（JSON格式）
    private Integer senderStatus; // 0-发件箱, 1-回收箱
    private Integer isDraft;      // 0-已发送, 1-草稿
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String senderName;
    @TableField(exist = false)
    private String recipientNames; // 接收者名称，逗号分隔
    @TableField(exist = false)
    private Integer isRead;        // 收件箱用：是否已读
}
