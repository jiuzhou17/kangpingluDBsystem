package com.jiuzhou.kangpingludbsystem_backend.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    @Size(max = 64, message = "昵称最长 64 个字符")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @Size(max = 128, message = "邮箱最长 128 个字符")
    private String email;

    @Size(max = 32, message = "手机号最长 32 个字符")
    private String phone;

    @Size(max = 64, message = "原密码最长 64 个字符")
    private String oldPassword;

    @Size(min = 6, max = 64, message = "新密码长度须在 6-64 之间")
    private String newPassword;
}
