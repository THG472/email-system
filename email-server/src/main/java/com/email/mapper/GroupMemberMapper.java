package com.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.email.entity.GroupMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GroupMemberMapper extends BaseMapper<GroupMember> {

    @Select("SELECT gm.*, u.nickname AS user_name, u.department_id, d.name AS department_name " +
            "FROM group_member gm " +
            "LEFT JOIN sys_user u ON gm.user_id = u.id " +
            "LEFT JOIN sys_department d ON u.department_id = d.id " +
            "WHERE gm.group_id = #{groupId}")
    List<GroupMember> selectMembersByGroupId(@Param("groupId") Long groupId);
}
