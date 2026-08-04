package com.jiuzhou.kangpingludbsystem_backend.user.service;

import com.mybatisflex.core.service.IService;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.LoginRequest;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.RegisterRequest;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.UpdateProfileRequest;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.UserVO;
import com.jiuzhou.kangpingludbsystem_backend.user.entity.User;
import jakarta.servlet.http.HttpSession;

public interface UserService extends IService<User> {

    UserVO register(RegisterRequest request);

    UserVO login(LoginRequest request, HttpSession session);

    void logout(HttpSession session);

    UserVO getProfile(Long userId);

    UserVO updateProfile(Long userId, UpdateProfileRequest request);

    void deleteUser(Long currentUserId, String currentUserRole, Long targetId);
}
