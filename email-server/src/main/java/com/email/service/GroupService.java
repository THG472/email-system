package com.email.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.email.entity.Department;
import com.email.entity.GroupInfo;
import com.email.entity.GroupMember;
import com.email.mapper.GroupInfoMapper;
import com.email.mapper.GroupMemberMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GroupService extends ServiceImpl<GroupInfoMapper, GroupInfo> {

    @Autowired
    private GroupInfoMapper groupInfoMapper;
    @Autowired
    private GroupMemberMapper groupMemberMapper;
    @Autowired
    private com.email.mapper.DepartmentMapper departmentMapper;

    /**
     * 获取当前用户的群组列表
     */
    public List<GroupInfo> getUserGroups(Long userId) {
        return groupInfoMapper.selectGroupsWithMembers(userId);
    }

    /**
     * 创建群组
     */
    @Transactional
    public void createGroup(GroupInfo group, List<Long> memberIds) {
        this.save(group);

        if (memberIds != null) {
            for (Long memberId : memberIds) {
                GroupMember member = new GroupMember();
                member.setGroupId(group.getId());
                member.setUserId(memberId);
                groupMemberMapper.insert(member);
            }
        }
    }

    /**
     * 更新群组
     */
    @Transactional
    public void updateGroup(Long groupId, String name, String description, List<Long> memberIds) {
        GroupInfo group = this.getById(groupId);
        if (group == null) {
            throw new RuntimeException("群组不存在");
        }
        group.setName(name);
        group.setDescription(description);
        this.updateById(group);

        // 先删除原有成员
        LambdaQueryWrapper<GroupMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupMember::getGroupId, groupId);
        groupMemberMapper.delete(wrapper);

        // 添加新成员
        if (memberIds != null) {
            for (Long memberId : memberIds) {
                GroupMember member = new GroupMember();
                member.setGroupId(groupId);
                member.setUserId(memberId);
                groupMemberMapper.insert(member);
            }
        }
    }

    /**
     * 获取群组成员
     */
    public List<GroupMember> getGroupMembers(Long groupId) {
        List<GroupMember> members = groupMemberMapper.selectMembersByGroupId(groupId);
        
        // 为每个成员填充完整的部门路径
        Map<Long, String> deptPathCache = new HashMap<>();
        for (GroupMember member : members) {
            if (member.getDepartmentId() != null) {
                String fullPath = deptPathCache.get(member.getDepartmentId());
                if (fullPath == null) {
                    fullPath = buildDepartmentPath(member.getDepartmentId());
                    deptPathCache.put(member.getDepartmentId(), fullPath);
                }
                member.setDepartmentName(fullPath);
            } else {
                member.setDepartmentName("无部门");
            }
        }
        
        return members;
    }
    
    /**
     * 构建完整的部门路径
     */
    private String buildDepartmentPath(Long departmentId) {
        StringBuilder path = new StringBuilder();
        Long currentId = departmentId;
        
        // 最多递归10层，防止无限循环
        for (int i = 0; i < 10 && currentId != null; i++) {
            Department dept = departmentMapper.selectById(currentId);
            if (dept == null) {
                break;
            }
            
            if (path.length() > 0) {
                path.insert(0, "/");
            }
            path.insert(0, dept.getName());
            
            currentId = dept.getParentId();
            // 如果 parentId 为 null 或 0，说明到了根节点
            if (currentId == null || currentId == 0) {
                break;
            }
        }
        
        return path.toString();
    }

    /**
     * 删除群组
     */
    @Transactional
    public void deleteGroup(Long groupId) {
        // 先删除成员
        LambdaQueryWrapper<GroupMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupMember::getGroupId, groupId);
        groupMemberMapper.delete(wrapper);
        // 删除群组
        this.removeById(groupId);
    }
}
