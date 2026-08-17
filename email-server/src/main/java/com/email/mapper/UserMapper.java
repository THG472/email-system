package com.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.email.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT u.*, d.name AS departmentName FROM sys_user u " +
            "LEFT JOIN sys_department d ON u.department_id = d.id " +
            "WHERE u.id = #{id} AND u.deleted = 0")
    User selectUserWithDept(@Param("id") Long id);

    @Select("SELECT u.*, d.name AS departmentName FROM sys_user u " +
            "LEFT JOIN sys_department d ON u.department_id = d.id " +
            "WHERE u.deleted = 0 AND u.status = 1")
    List<User> selectAllUsersWithDept();

    @Select("<script>" +
            "SELECT u.*, " +
            "  CONCAT( " +
            "    IFNULL(d4.name, ''), " +
            "    IF(d4.name IS NOT NULL AND d3.name IS NOT NULL, '/', ''), " +
            "    IFNULL(d3.name, ''), " +
            "    IF(d3.name IS NOT NULL AND d2.name IS NOT NULL, '/', ''), " +
            "    IFNULL(d2.name, ''), " +
            "    IF(d2.name IS NOT NULL AND d1.name IS NOT NULL, '/', ''), " +
            "    IFNULL(d1.name, '') " +
            "  ) AS departmentName " +
            "FROM sys_user u " +
            "LEFT JOIN sys_department d1 ON u.department_id = d1.id " +
            "LEFT JOIN sys_department d2 ON d1.parent_id = d2.id " +
            "LEFT JOIN sys_department d3 ON d2.parent_id = d3.id " +
            "LEFT JOIN sys_department d4 ON d3.parent_id = d4.id " +
            "WHERE u.deleted = 0 AND u.status = 1" +
            "</script>")
    List<User> selectAllUsersWithFullDept();
}
