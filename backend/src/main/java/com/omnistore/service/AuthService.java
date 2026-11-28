package com.omnistore.service;

import com.omnistore.dto.LoginRequest;
import com.omnistore.dto.LoginResponse;
import com.omnistore.model.AdminUser;
import com.omnistore.repository.AdminUserRepository;
import com.omnistore.security.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(AdminUserRepository adminUserRepository,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public void ensureDefaultAdminExists() {
        if (adminUserRepository.count() == 0) {
            AdminUser admin = new AdminUser();
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setDisplayName("Chủ cửa hàng");
            admin.setRole("ADMIN");
            adminUserRepository.save(admin);
            log.info("Created default admin account: username='admin'");
        }
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String username = request.username().trim();
        AdminUser user = adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không đúng"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không đúng");
        }

        TokenService.IssuedToken issued = tokenService.issue(user.getUsername(), user.getRole());
        return new LoginResponse(
                issued.token(),
                user.getUsername(),
                user.getDisplayName(),
                user.getRole(),
                issued.expiresAtEpochSeconds()
        );
    }

    @Transactional(readOnly = true)
    public AdminUser getByUsername(String username) {
        return adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản quản trị"));
    }
}
