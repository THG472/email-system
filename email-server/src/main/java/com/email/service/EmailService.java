package com.email.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.email.dto.SendEmailDTO;
import com.email.entity.Email;
import com.email.entity.EmailRecipient;
import com.email.entity.GroupMember;
import com.email.entity.User;
import com.email.mapper.EmailMapper;
import com.email.mapper.EmailRecipientMapper;
import com.email.mapper.GroupMemberMapper;
import com.email.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EmailService extends ServiceImpl<EmailMapper, Email> {

    @Autowired
    private EmailMapper emailMapper;
    @Autowired
    private EmailRecipientMapper recipientMapper;
    @Autowired
    private GroupMemberMapper groupMemberMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 发送邮件
     */
    @Transactional
    public void sendEmail(SendEmailDTO dto) {
        // 1. 创建邮件记录
        Email email = new Email();
        email.setSenderId(dto.getSenderId());
        email.setSubject(dto.getSubject());
        email.setContent(dto.getContent());
        email.setAttachments(dto.getAttachments());
        email.setSenderStatus(0); // 发件箱
        email.setIsDraft(dto.getIsDraft() != null ? dto.getIsDraft() : 0);
        this.save(email);

        // 2. 确定接收者
        List<Long> recipientIds = new ArrayList<>();
        if (dto.getRecipientIds() != null && !dto.getRecipientIds().isEmpty()) {
            recipientIds.addAll(dto.getRecipientIds());
        }
        if (dto.getGroupId() != null) {
            List<GroupMember> members = groupMemberMapper.selectMembersByGroupId(dto.getGroupId());
            for (GroupMember m : members) {
                if (!m.getUserId().equals(dto.getSenderId())) {
                    recipientIds.add(m.getUserId());
                }
            }
        }

        // 去重
        Set<Long> uniqueRecipients = recipientIds.stream().collect(Collectors.toSet());

        // 3. 创建接收者记录
        for (Long recipientId : uniqueRecipients) {
            EmailRecipient recipient = new EmailRecipient();
            recipient.setEmailId(email.getId());
            recipient.setRecipientId(recipientId);
            recipient.setRecipientStatus(0); // 收件箱
            recipient.setIsRead(0);
            recipientMapper.insert(recipient);
        }
    }

    /**
     * 发件箱列表
     */
    public List<Email> getOutbox(Long senderId, Integer status) {
        List<Email> emails = emailMapper.selectOutbox(senderId, status);
        // 填充接收者名称
        for (Email email : emails) {
            List<EmailRecipient> recipients = getRecipientsByMailId(email.getId());
            if (!recipients.isEmpty()) {
                List<String> names = new ArrayList<>();
                for (EmailRecipient r : recipients) {
                    User u = userMapper.selectById(r.getRecipientId());
                    if (u != null) {
                        names.add(u.getNickname() != null ? u.getNickname() : u.getUsername());
                    }
                }
                email.setRecipientNames(String.join(", ", names));
            }
        }
        return emails;
    }

    /**
     * 收件箱列表
     */
    public List<Email> getInbox(Long recipientId, Integer status) {
        return emailMapper.selectInbox(recipientId, status);
    }

    /**
     * 邮件详情
     */
    public Email getEmailDetail(Long emailId) {
        return emailMapper.selectEmailDetail(emailId);
    }

    /**
     * 标记已读
     */
    public void markAsRead(Long emailId, Long recipientId) {
        LambdaUpdateWrapper<EmailRecipient> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(EmailRecipient::getEmailId, emailId)
               .eq(EmailRecipient::getRecipientId, recipientId)
               .eq(EmailRecipient::getIsRead, 0);
        EmailRecipient recipient = new EmailRecipient();
        recipient.setIsRead(1);
        recipient.setReadTime(java.time.LocalDateTime.now());
        recipientMapper.update(recipient, wrapper);
    }

    /**
     * 移动到回收箱（发件人）
     */
    public void moveToSenderTrash(Long emailId, Long senderId) {
        LambdaUpdateWrapper<Email> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Email::getId, emailId)
               .eq(Email::getSenderId, senderId);
        Email email = new Email();
        email.setSenderStatus(1); // 回收箱
        emailMapper.update(email, wrapper);
    }

    /**
     * 移动到回收箱（收件人）
     */
    public void moveToRecipientTrash(Long emailId, Long recipientId) {
        LambdaUpdateWrapper<EmailRecipient> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(EmailRecipient::getEmailId, emailId)
               .eq(EmailRecipient::getRecipientId, recipientId)
               .eq(EmailRecipient::getRecipientStatus, 0);
        EmailRecipient recipient = new EmailRecipient();
        recipient.setRecipientStatus(1); // 回收箱
        recipientMapper.update(recipient, wrapper);
    }

    /**
     * 从回收箱还原（发件人）
     */
    public void restoreFromSenderTrash(Long emailId, Long senderId) {
        LambdaUpdateWrapper<Email> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Email::getId, emailId)
               .eq(Email::getSenderId, senderId)
               .eq(Email::getSenderStatus, 1);
        Email email = new Email();
        email.setSenderStatus(0);
        emailMapper.update(email, wrapper);
    }

    /**
     * 从回收箱还原（收件人）
     */
    public void restoreFromRecipientTrash(Long emailId, Long recipientId) {
        LambdaUpdateWrapper<EmailRecipient> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(EmailRecipient::getEmailId, emailId)
               .eq(EmailRecipient::getRecipientId, recipientId)
               .eq(EmailRecipient::getRecipientStatus, 1);
        EmailRecipient recipient = new EmailRecipient();
        recipient.setRecipientStatus(0);
        recipientMapper.update(recipient, wrapper);
    }

    /**
     * 彻底删除（发件人）
     */
    public void permanentlyDeleteSender(Long emailId, Long senderId) {
        System.out.println("\n========== 彻底删除发件人邮件 ==========");
        System.out.println("输入参数 - emailId: " + emailId + ", senderId: " + senderId);
        
        Email email = this.getById(emailId);
        System.out.println("查询到的邮件 - ID: " + (email != null ? email.getId() : "null"));
        if (email != null) {
            System.out.println("  - senderId: " + email.getSenderId());
            System.out.println("  - deleted: " + email.getDeleted());
            System.out.println("  - senderStatus: " + email.getSenderStatus());
            System.out.println("  - subject: " + email.getSubject());
        }
        
        if (email == null || !email.getSenderId().equals(senderId)) {
            System.out.println("权限验证失败！");
            throw new RuntimeException("无权操作");
        }
        
        // 检查是否所有收件人也已删除
        LambdaUpdateWrapper<EmailRecipient> rWrapper = new LambdaUpdateWrapper<>();
        rWrapper.eq(EmailRecipient::getEmailId, emailId);
        long remaining = recipientMapper.selectCount(rWrapper);
        System.out.println("剩余收件人数量: " + remaining);
        
        if (remaining == 0) {
            System.out.println("执行：物理删除邮件 (removeById)");
            this.removeById(emailId);
            
            Email verify = this.getById(emailId);
            System.out.println("验证结果: " + (verify != null ? "邮件还在 (deleted=" + verify.getDeleted() + ")" : "邮件已物理删除"));
        } else {
            System.out.println("执行：自定义SQL更新 deleted=1");
            System.out.println("SQL: UPDATE email SET deleted = 1 WHERE id = " + emailId);
            int rows = emailMapper.updateDeletedStatus(emailId, 1);
            System.out.println("更新结果: " + rows + " 行受影响");
            
            Email verify = emailMapper.selectByEmailId(emailId);
            if (verify != null) {
                System.out.println("验证查询 - ID: " + verify.getId() + ", deleted: " + verify.getDeleted());
            } else {
                System.out.println("验证查询: 未找到记录");
            }
        }
        System.out.println("==========================================\n");
    }

    /**
     * 彻底删除（收件人）
     */
    public void permanentlyDeleteRecipient(Long emailId, Long recipientId) {
        System.out.println("=== 彻底删除收件人邮件 ===");
        System.out.println("emailId: " + emailId + ", recipientId: " + recipientId);
        
        // 先查询记录
        EmailRecipient recipient = recipientMapper.selectOne(
            new LambdaQueryWrapper<EmailRecipient>()
                .eq(EmailRecipient::getEmailId, emailId)
                .eq(EmailRecipient::getRecipientId, recipientId)
                .eq(EmailRecipient::getRecipientStatus, 1)
        );
        
        System.out.println("查询到的记录: " + (recipient != null ? "ID=" + recipient.getId() + ", deleted=" + recipient.getDeleted() : "null"));
        
        if (recipient != null) {
            System.out.println("使用自定义SQL设置 deleted=1");
            int rows = recipientMapper.updateDeletedStatus(recipient.getId(), 1);
            System.out.println("更新结果: " + rows + " 行受影响");
            
            // 验证更新是否成功 - 使用原生SQL查询
            EmailRecipient verify = recipientMapper.selectByRecipientId(recipient.getId());
            System.out.println("验证查询: deleted=" + (verify != null ? verify.getDeleted() : "null"));
        } else {
            System.out.println("未找到匹配的记录！");
        }
    }

    /**
     * 转发邮件
     */
    @Transactional
    public void forwardEmail(Long originalEmailId, Long senderId, String subject, String content, 
                            String attachments, List<Long> recipientIds) {
        Email original = this.getById(originalEmailId);
        if (original == null) {
            throw new RuntimeException("原邮件不存在");
        }

        SendEmailDTO dto = new SendEmailDTO();
        dto.setSenderId(senderId);
        dto.setSubject(subject != null ? subject : "转发：" + original.getSubject());
        dto.setContent(content + "<br><br>---------- 原邮件内容 ----------<br>" + original.getContent());
        dto.setAttachments(attachments);  // 设置附件
        dto.setRecipientIds(recipientIds);
        dto.setIsDraft(0);

        this.sendEmail(dto);
    }

    /**
     * 获取邮件的接收者列表
     */
    public List<EmailRecipient> getRecipientsByMailId(Long emailId) {
        LambdaUpdateWrapper<EmailRecipient> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(EmailRecipient::getEmailId, emailId);
        return recipientMapper.selectList(wrapper);
    }
}
