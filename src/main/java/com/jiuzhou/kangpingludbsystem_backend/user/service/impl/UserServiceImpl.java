package com.jiuzhou.kangpingludbsystem_backend.user.service.impl;

import com.jiuzhou.kangpingludbsystem_backend.common.BusinessException;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.LoginRequest;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.RegisterRequest;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.UpdateProfileRequest;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.UserVO;
import com.jiuzhou.kangpingludbsystem_backend.user.entity.User;
import com.jiuzhou.kangpingludbsystem_backend.user.mapper.UserMapper;
import com.jiuzhou.kangpingludbsystem_backend.user.service.UserService;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    @Override
    public UserVO register(RegisterRequest request) {
        QueryWrapper wrapper = QueryWrapper.create();
        wrapper.where(User::getUsername).eq(request.getUsername());
        long exists = count(wrapper);
        if (exists > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PASSWORD_ENCODER.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole("普通用户");
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);
        save(user);
        log.info("user registered username={}", request.getUsername());
        return UserVO.from(user);
    }

    @Override
    public UserVO login(LoginRequest request, HttpSession session) {
        QueryWrapper wrapper = QueryWrapper.create();
        wrapper.where(User::getUsername).eq(request.getUsername());
        User user = getOne(wrapper);
        if (user == null || !PASSWORD_ENCODER.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        session.setAttribute("userId", user.getId());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("role", user.getRole());
        log.info("user logged in id={}", user.getId());
        return UserVO.from(user);
    }

    @Override
    public void logout(HttpSession session) {
        try {
            session.invalidate();
        } catch (IllegalStateException ignored) {
            // session 已失效，视为已登出
        }
    }

    @Override
    public UserVO getProfile(Long userId) {
        return UserVO.from(requireUser(userId));
    }

    @Override
    public UserVO updateProfile(Long userId, UpdateProfileRequest request) {
        User user = requireUser(userId);
        if (StringUtils.hasText(request.getNewPassword())) {
            boolean oldPasswordOk = StringUtils.hasText(request.getOldPassword())
                    && PASSWORD_ENCODER.matches(request.getOldPassword(), user.getPassword());
            if (!oldPasswordOk) {
                throw new BusinessException(400, "原密码错误");
            }
            user.setPassword(PASSWORD_ENCODER.encode(request.getNewPassword()));
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);
        log.info("user profile updated id={}", userId);
        return UserVO.from(user);
    }

    @Override
    public void deleteUser(Long currentUserId, String currentUserRole, Long targetId) {
        User target = requireUser(targetId);
        boolean isAdmin = "管理员".equals(currentUserRole);
        if (!isAdmin && !targetId.equals(currentUserId)) {
            throw new BusinessException(403, "无权删除该用户");
        }
        removeById(targetId);
        log.info("user logically deleted id={} operator={}", targetId, currentUserId);
    }

    private User requireUser(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }
}
