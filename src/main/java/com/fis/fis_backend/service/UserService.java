package com.fis.fis_backend.service;

import com.fis.fis_backend.dto.CreateStaffRequest;
import com.fis.fis_backend.dto.UserResponse;
import com.fis.fis_backend.entity.Role;
import com.fis.fis_backend.entity.User;
import com.fis.fis_backend.exception.BusinessException;
import com.fis.fis_backend.exception.ResourceNotFoundException;
import com.fis.fis_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /** Lấy danh sách tất cả tài khoản Staff */
    public List<UserResponse> getAllStaff() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ROLE_STAFF)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /** Tạo tài khoản Staff mới — chỉ OWNER gọi được */
    @Transactional
    public UserResponse createStaff(CreateStaffRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email '" + request.getEmail() + "' đã được sử dụng");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(Role.ROLE_STAFF);
        user.setIsActive(true);

        return toResponse(userRepository.save(user));
    }

    /** Vô hiệu hóa tài khoản Staff (soft-disable) */
    @Transactional
    public UserResponse toggleActive(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản với ID: " + userId));

        if (user.getRole() == Role.ROLE_OWNER) {
            throw new BusinessException("Không thể vô hiệu hóa tài khoản OWNER");
        }

        user.setIsActive(!user.getIsActive());
        return toResponse(userRepository.save(user));
    }

    /** Đặt lại mật khẩu */
    @Transactional
    public void resetPassword(UUID userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản: " + userId));

        if (user.getRole() == Role.ROLE_OWNER) {
            throw new BusinessException("Không thể đổi mật khẩu tài khoản OWNER qua API này");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(
                u.getId(),
                u.getEmail(),
                u.getFullName(),
                u.getPhoneNumber(),
                u.getRole().name(),
                u.getIsActive(),
                u.getCreatedAt()
        );
    }
}
