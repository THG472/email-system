package com.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.email.entity.GroupInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GroupInfoMapper extends BaseMapper<GroupInfo> {

    @Select("SELECT g.*, " +
            "(SELECT COUNT(*) FROM group_member m WHERE m.group_id = g.id) AS member_count, " +
            "(SELECT GROUP_CONCAT(u.nickname) FROM group_member m " +
            " LEFT JOIN sys_user u ON m.user_id = u.id WHERE m.group_id = g.id) AS member_names " +
            "FROM group_info g WHERE g.deleted = 0 AND g.create_user_id = #{userId}")
    List<GroupInfo> selectGroupsWithMembers(@Param("userId") Long userId);
}
