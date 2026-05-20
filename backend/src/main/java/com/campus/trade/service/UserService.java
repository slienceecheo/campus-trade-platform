package com.campus.trade.service;

import com.campus.trade.common.Result;
import com.campus.trade.dto.RegisterDTO;
import com.campus.trade.entity.User;

public interface UserService {
    Result login(String username, String password);

    Result register(RegisterDTO dto);

    Result getUserInfo(Long userId);

    Result updateProfile(Long userId, User updateData);

    Result changePassword(Long userId, String oldPwd, String newPwd);
}
