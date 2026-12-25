package com.example.englishlearning.service;

import com.example.englishlearning.entity.User;
import com.example.englishlearning.mapper.UserMapper;
import com.example.englishlearning.util.PasswordUtil;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user != null && PasswordUtil.matches(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    /** 返回 null 表示注册成功，否则返回错误提示 */
    public String register(String username, String password, String email) {
        if (username == null || username.trim().length() < 2 || username.trim().length() > 20) {
            return "用户名长度需为 2~20 个字符";
        }
        if (password == null || password.length() < 4) {
            return "密码长度不能少于 4 位";
        }
        if (userMapper.selectByUsername(username.trim()) != null) {
            return "该用户名已被注册";
        }
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(PasswordUtil.encode(password));
        user.setEmail(email == null ? "" : email.trim());
        user.setRole("user");
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
        return null;
    }

    public User findById(Long id) {
        return userMapper.selectById(id);
    }
}
