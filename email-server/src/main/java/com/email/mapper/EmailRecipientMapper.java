package com.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.email.entity.EmailRecipient;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface EmailRecipientMapper extends BaseMapper<EmailRecipient> {
    
    @Select("SELECT * FROM email_recipient WHERE id = #{id}")
    EmailRecipient selectByRecipientId(@Param("id") Long id);
    
    @Update("UPDATE email_recipient SET deleted = #{deleted} WHERE id = #{id}")
    int updateDeletedStatus(@Param("id") Long id, @Param("deleted") Integer deleted);
}
