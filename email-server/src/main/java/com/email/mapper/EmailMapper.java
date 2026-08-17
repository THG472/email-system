package com.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.email.entity.Email;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface EmailMapper extends BaseMapper<Email> {

    @Select("SELECT e.*, u.nickname AS sender_name " +
            "FROM email e " +
            "LEFT JOIN sys_user u ON e.sender_id = u.id " +
            "WHERE e.deleted = 0 AND e.sender_id = #{senderId} " +
            "AND e.sender_status = #{senderStatus} " +
            "ORDER BY e.create_time DESC")
    List<Email> selectOutbox(@Param("senderId") Long senderId, @Param("senderStatus") Integer senderStatus);

    @Select("SELECT e.*, u.nickname AS sender_name, r.is_read AS isRead " +
            "FROM email e " +
            "INNER JOIN email_recipient r ON e.id = r.email_id " +
            "LEFT JOIN sys_user u ON e.sender_id = u.id " +
            "WHERE r.deleted = 0 AND r.recipient_id = #{recipientId} " +
            "AND r.recipient_status = #{recipientStatus} " +
            "ORDER BY e.create_time DESC")
    List<Email> selectInbox(@Param("recipientId") Long recipientId, @Param("recipientStatus") Integer recipientStatus);

    @Select("SELECT e.* FROM email e " +
            "WHERE e.id = #{emailId} " +
            "LIMIT 1")
    Email selectByEmailId(@Param("emailId") Long emailId);

    @Update("UPDATE email SET deleted = #{deleted} WHERE id = #{emailId}")
    int updateDeletedStatus(@Param("emailId") Long emailId, @Param("deleted") Integer deleted);

    @Select("SELECT e.* FROM email e " +
            "WHERE e.deleted = 0 AND e.id = #{emailId} " +
            "LIMIT 1")
    Email selectEmailDetail(@Param("emailId") Long emailId);
}
