package com.campus.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.trade.common.Result;
import com.campus.trade.dto.RegisterDTO;
import com.campus.trade.entity.User;
import com.campus.trade.mapper.UserMapper;
import com.campus.trade.security.utils.JwtUtils;
import com.campus.trade.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public Result login(String username, String password) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            return Result.badRequest("Username or password is incorrect");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return Result.badRequest("Username or password is incorrect");
        }
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userInfo", user);
        return Result.success(data);
    }

    @Override
    public Result register(RegisterDTO dto) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            return Result.badRequest("Username already exists");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole("USER");
        user.setCreditScore(100);
        userMapper.insert(user);
        return Result.success();
    }

    @Override
    public Result getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("User not found");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @Override
    public Result updateProfile(Long userId, User updateData) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("User not found");
        }
        user.setEmail(updateData.getEmail());
        user.setPhone(updateData.getPhone());
        user.setAvatar(updateData.getAvatar());
        userMapper.updateById(user);
        return Result.success();
    }

    @Override
    public Result changePassword(Long userId, String oldPwd, String newPwd) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("User not found");
        }
        if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
            return Result.badRequest("Old password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPwd));
        userMapper.updateById(user);
        return Result.success();
    }
}
