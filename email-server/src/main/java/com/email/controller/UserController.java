package com.email.controller;

import com.email.dto.Result;
import com.email.entity.Department;
import com.email.entity.User;
import com.email.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestBody Map<String, String> params) {
        try {
            String username = params.get("username");
            String password = params.get("password");
            User user = userService.login(username, password);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/org/tree")
    public Result<List<Department>> getOrgTree() {
        try {
            List<Department> tree = userService.getOrgTree();
            return Result.success(tree);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/user/all")
    public Result<List<User>> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return Result.success(users);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/user/updateDepartment")
    public Result<Void> updateDepartment(@RequestParam Long userId, @RequestParam Long departmentId) {
        try {
            userService.updateDepartment(userId, departmentId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/user/resetPassword")
    public Result<Void> resetPassword(@RequestParam Long userId, @RequestParam String newPassword) {
        try {
            userService.resetPassword(userId, newPassword);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/user/setRole")
    public Result<Void> setRole(@RequestParam Long userId, @RequestParam Integer role) {
        try {
            userService.setRole(userId, role);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/user/delete")
    public Result<Void> deleteUser(@RequestParam Long userId) {
        try {
            userService.deleteUser(userId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody Map<String, String> params) {
        try {
            String username = params.get("username");
            String password = params.get("password");
            String nickname = params.get("nickname");
            String email = params.get("email");
            String departmentIdStr = params.get("departmentId");
            System.out.println("注册参数 - departmentIdStr: " + departmentIdStr);
            Long departmentId = departmentIdStr != null && !departmentIdStr.isEmpty() ? Long.parseLong(departmentIdStr) : null;
            System.out.println("注册参数 - departmentId: " + departmentId);
            userService.register(username, password, nickname, email, departmentId);
            return Result.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/user/unapproved")
    public Result<List<User>> getUnapprovedUsers() {
        try {
            List<User> users = userService.getUnapprovedUsers();
            return Result.success(users);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/user/approved")
    public Result<List<User>> getApprovedUsers() {
        try {
            List<User> users = userService.getApprovedUsers();
            return Result.success(users);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/user/approve")
    public Result<Void> approveUser(@RequestParam Long userId) {
        try {
            userService.approveUser(userId);
            return Result.success(null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
