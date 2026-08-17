package com.email.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("group_member")
public class GroupMember {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long groupId;
    private Long userId;

    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private Long departmentId;
    @TableField(exist = false)
    private String departmentName;
}
