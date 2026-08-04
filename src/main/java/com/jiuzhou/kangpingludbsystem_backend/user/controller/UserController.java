package com.jiuzhou.kangpingludbsystem_backend.user.controller;

import com.jiuzhou.kangpingludbsystem_backend.common.BusinessException;
import com.jiuzhou.kangpingludbsystem_backend.common.Result;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.LoginRequest;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.RegisterRequest;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.UpdateProfileRequest;
import com.jiuzhou.kangpingludbsystem_backend.user.dto.UserVO;
import com.jiuzhou.kangpingludbsystem_backend.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户登录、注册、删除与个人信息接口")
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    @Operation(summary = "注册", description = "使用用户名和密码注册新用户")
    public ResponseEntity<Result<UserVO>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(Result.ok(userService.register(request)));
    }

    @PostMapping("/login")
    @Operation(summary = "登录", description = "校验用户名密码并建立会话")
    public ResponseEntity<Result<UserVO>> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        return ResponseEntity.ok(Result.ok(userService.login(request, session)));
    }

    @PostMapping("/logout")
    @Operation(summary = "登出", description = "销毁当前会话")
    public ResponseEntity<Result<Void>> logout(HttpSession session) {
        userService.logout(session);
        return ResponseEntity.ok(Result.ok());
    }

    @GetMapping("/profile")
    @Operation(summary = "查看个人信息", description = "返回当前登录用户的信息")
    public ResponseEntity<Result<UserVO>> profile(HttpSession session) {
        return ResponseEntity.ok(Result.ok(userService.getProfile(requireUserId(session))));
    }

    @PutMapping("/profile")
    @Operation(summary = "修改个人信息", description = "修改昵称/邮箱/手机号，可修改密码（需原密码）")
    public ResponseEntity<Result<UserVO>> updateProfile(@Valid @RequestBody UpdateProfileRequest request,
                                                        HttpSession session) {
        return ResponseEntity.ok(Result.ok(userService.updateProfile(requireUserId(session), request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "逻辑删除用户，仅本人或管理员可操作")
    public ResponseEntity<Result<Void>> delete(@PathVariable Long id, HttpSession session) {
        Long currentUserId = (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            throw new BusinessException(401, "未登录");
        }
        String role = (String) session.getAttribute("role");
        userService.deleteUser(currentUserId, role, id);
        return ResponseEntity.ok(Result.ok());
    }

    private Long requireUserId(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new BusinessException(401, "未登录");
        }
        return userId;
    }
}
