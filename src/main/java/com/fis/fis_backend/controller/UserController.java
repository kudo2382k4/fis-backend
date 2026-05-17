package com.fis.fis_backend.controller;

import com.fis.fis_backend.dto.CreateStaffRequest;
import com.fis.fis_backend.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_OWNER')")  // Tất cả endpoint ở đây đều chỉ OWNER
public class UserController {

    private final UserService userService;

    /** GET /api/users/staff — Danh sách tài khoản Staff */
    @GetMapping("/staff")
    public ResponseEntity<?> getAllStaff() {
        return ResponseEntity.ok(userService.getAllStaff());
    }

    /** POST /api/users/staff — Tạo tài khoản Staff mới */
    @PostMapping("/staff")
    public ResponseEntity<?> createStaff(@Valid @RequestBody CreateStaffRequest request) {
        return ResponseEntity.ok(userService.createStaff(request));
    }

    /** PATCH /api/users/{id}/toggle-active — Bật/Tắt tài khoản */
    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<?> toggleActive(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.toggleActive(id));
    }

    /** PATCH /api/users/{id}/reset-password — Đặt lại mật khẩu */
    @PatchMapping("/{id}/reset-password")
    public ResponseEntity<?> resetPassword(@PathVariable UUID id, @Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(id, request.getNewPassword());
        return ResponseEntity.ok("Đặt lại mật khẩu thành công");
    }

    @Data
    static class ResetPasswordRequest {
        @NotBlank(message = "Mật khẩu mới không được để trống")
        @Size(min = 6, message = "Mật khẩu phải có ít nhất 6 ký tự")
        private String newPassword;
    }
}
