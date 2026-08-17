package com.email.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.email.entity.Department;
import com.email.entity.User;
import com.email.mapper.DepartmentMapper;
import com.email.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DepartmentMapper departmentMapper;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 登录
     */
    public User login(String username, String password) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = this.getOne(wrapper);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户尚未审批通过，请联系管理员");
        }
        if (!encoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        user.setPassword(null);
        // 填充部门名称
        User full = userMapper.selectUserWithDept(user.getId());
        if (full != null) {
            full.setPassword(null);
            return full;
        }
        user.setPassword(null);
        return user;
    }

    /**
     * 机构树
     */
    public List<Department> getOrgTree() {
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Department::getSortOrder);
        List<Department> all = departmentMapper.selectList(wrapper);

        // 构建树形结构
        List<Department> roots = new ArrayList<>();
        Map<Long, Department> map = new HashMap<>();
        for (Department d : all) {
            d.setChildren(new ArrayList<>());
            map.put(d.getId(), d);
        }
        for (Department d : all) {
            if (d.getParentId() == null) {
                roots.add(d);
            } else {
                Department parent = map.get(d.getParentId());
                if (parent != null) {
                    parent.getChildren().add(d);
                } else {
                    roots.add(d);
                }
            }
        }
        return roots;
    }

    /**
     * 获取所有用户（含完整部门路径名称）
     */
    public List<User> getAllUsers() {
        return userMapper.selectAllUsersWithFullDept();
    }

    /**
     * 修改用户部门
     */
    public void updateDepartment(Long userId, Long departmentId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setDepartmentId(departmentId);
        this.updateById(user);
    }

    /**
     * 重置密码
     */
    public void resetPassword(Long userId, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(encoder.encode(newPassword));
        this.updateById(user);
    }

    /**
     * 设为/取消管理员
     */
    public void setRole(Long userId, Integer role) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setRole(role);
        this.updateById(user);
    }

    /**
     * 删除用户
     */
    public void deleteUser(Long userId) {
        this.removeById(userId);
    }

    /**
     * 用户注册（默认未审批）
     */
    public void register(String username, String password, String nickname, String email, Long departmentId) {
        System.out.println("UserService.register - departmentId: " + departmentId);
        // 检查用户名是否存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setNickname(nickname);
        user.setEmail(email);
        user.setDepartmentId(departmentId);
        System.out.println("User 对象 - departmentId: " + user.getDepartmentId());
        user.setRole(0);  // 普通用户
        user.setStatus(0); // 未审批
        this.save(user);
        System.out.println("保存后的 User ID: " + user.getId());
    }

    /**
     * 获取未审批用户列表
     */
    public List<User> getUnapprovedUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStatus, 0);
        List<User> users = this.list(wrapper);
        // 填充部门名称
        for (User u : users) {
            User full = userMapper.selectUserWithDept(u.getId());
            if (full != null) {
                u.setDepartmentName(full.getDepartmentName());
            }
            u.setPassword(null);
        }
        return users;
    }

    /**
     * 获取已审批用户列表
     */
    public List<User> getApprovedUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStatus, 1);
        List<User> users = this.list(wrapper);
        // 填充部门名称
        for (User u : users) {
            User full = userMapper.selectUserWithDept(u.getId());
            if (full != null) {
                u.setDepartmentName(full.getDepartmentName());
            }
            u.setPassword(null);
        }
        return users;
    }

    /**
     * 审批通过用户
     */
    public void approveUser(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(1);
        this.updateById(user);
    }
}
