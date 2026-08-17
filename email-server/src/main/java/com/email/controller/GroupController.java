package com.email.controller;

import com.email.dto.Result;
import com.email.entity.GroupInfo;
import com.email.entity.GroupMember;
import com.email.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/group")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @GetMapping("/list")
    public Result<List<GroupInfo>> getUserGroups(@RequestParam Long userId) {
        try {
            List<GroupInfo> groups = groupService.getUserGroups(userId);
            return Result.success(groups);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<Void> createGroup(@RequestBody Map<String, Object> params) {
        try {
            GroupInfo group = new GroupInfo();
            group.setName((String) params.get("name"));
            group.setDescription((String) params.get("description"));
            group.setCreateUserId(Long.valueOf(params.get("createUserId").toString()));
            @SuppressWarnings("unchecked")
            List<Object> rawMemberIds = (List<Object>) params.get("memberIds");
            List<Long> memberIds = rawMemberIds != null ? rawMemberIds.stream()
                    .map(obj -> Long.valueOf(obj.toString()))
                    .collect(java.util.stream.Collectors.toList()) : null;
            groupService.createGroup(group, memberIds);
            return Result.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/update")
    public Result<Void> updateGroup(@RequestBody Map<String, Object> params) {
        try {
            Long groupId = Long.valueOf(params.get("groupId").toString());
            String name = (String) params.get("name");
            String description = (String) params.get("description");
            @SuppressWarnings("unchecked")
            List<Object> rawMemberIds = (List<Object>) params.get("memberIds");
            List<Long> memberIds = rawMemberIds != null ? rawMemberIds.stream()
                    .map(obj -> Long.valueOf(obj.toString()))
                    .collect(java.util.stream.Collectors.toList()) : null;
            groupService.updateGroup(groupId, name, description, memberIds);
            return Result.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/members")
    public Result<List<GroupMember>> getGroupMembers(@RequestParam Long groupId) {
        try {
            List<GroupMember> members = groupService.getGroupMembers(groupId);
            return Result.success(members);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/delete")
    public Result<Void> deleteGroup(@RequestParam Long groupId) {
        try {
            groupService.deleteGroup(groupId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
