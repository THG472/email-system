package com.email.controller;

import com.email.dto.Result;
import com.email.dto.SendEmailDTO;
import com.email.entity.Email;
import com.email.entity.EmailRecipient;
import com.email.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/send")
    public Result<Void> sendEmail(@RequestBody SendEmailDTO dto) {
        try {
            emailService.sendEmail(dto);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/outbox")
    public Result<List<Email>> getOutbox(@RequestParam Long userId, @RequestParam(defaultValue = "0") Integer status) {
        try {
            List<Email> emails = emailService.getOutbox(userId, status);
            return Result.success(emails);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/inbox")
    public Result<List<Email>> getInbox(@RequestParam Long userId, @RequestParam(defaultValue = "0") Integer status) {
        try {
            List<Email> emails = emailService.getInbox(userId, status);
            return Result.success(emails);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/detail")
    public Result<Email> getEmailDetail(@RequestParam Long emailId) {
        try {
            Email email = emailService.getEmailDetail(emailId);
            return Result.success(email);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/markRead")
    public Result<Void> markAsRead(@RequestParam Long emailId, @RequestParam Long recipientId) {
        try {
            emailService.markAsRead(emailId, recipientId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/moveToSenderTrash")
    public Result<Void> moveToSenderTrash(@RequestParam Long emailId, @RequestParam Long senderId) {
        try {
            emailService.moveToSenderTrash(emailId, senderId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/moveToRecipientTrash")
    public Result<Void> moveToRecipientTrash(@RequestParam Long emailId, @RequestParam Long recipientId) {
        try {
            emailService.moveToRecipientTrash(emailId, recipientId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/restoreFromSenderTrash")
    public Result<Void> restoreFromSenderTrash(@RequestParam Long emailId, @RequestParam Long senderId) {
        try {
            emailService.restoreFromSenderTrash(emailId, senderId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/restoreFromRecipientTrash")
    public Result<Void> restoreFromRecipientTrash(@RequestParam Long emailId, @RequestParam Long recipientId) {
        try {
            emailService.restoreFromRecipientTrash(emailId, recipientId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/permanentlyDeleteSender")
    public Result<Void> permanentlyDeleteSender(@RequestParam Long emailId, @RequestParam Long senderId) {
        try {
            emailService.permanentlyDeleteSender(emailId, senderId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/permanentlyDeleteRecipient")
    public Result<Void> permanentlyDeleteRecipient(@RequestParam Long emailId, @RequestParam Long recipientId) {
        try {
            emailService.permanentlyDeleteRecipient(emailId, recipientId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/forward")
    public Result<Void> forwardEmail(@RequestBody ForwardDTO dto) {
        try {
            emailService.forwardEmail(dto.getOriginalEmailId(), dto.getSenderId(),
                    dto.getSubject(), dto.getContent(), dto.getAttachments(), dto.getRecipientIds());
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // DTO for forward
    public static class ForwardDTO {
        private Long originalEmailId;
        private Long senderId;
        private String subject;
        private String content;
        private String attachments;
        private List<Long> recipientIds;

        public Long getOriginalEmailId() { return originalEmailId; }
        public void setOriginalEmailId(Long originalEmailId) { this.originalEmailId = originalEmailId; }
        public Long getSenderId() { return senderId; }
        public void setSenderId(Long senderId) { this.senderId = senderId; }
        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getAttachments() { return attachments; }
        public void setAttachments(String attachments) { this.attachments = attachments; }
        public List<Long> getRecipientIds() { return recipientIds; }
        public void setRecipientIds(List<Long> recipientIds) { this.recipientIds = recipientIds; }
    }
}
