package com.iosid.backend.service;

import com.iosid.backend.common.BusinessException;
import com.iosid.backend.dto.LoginRequest;
import com.iosid.backend.dto.LoginResponse;
import com.iosid.backend.dto.MeResponse;
import com.iosid.backend.dto.UserResponse;
import com.iosid.backend.model.User;
import com.iosid.backend.model.UserStatus;
import com.iosid.backend.repository.UserRepository;
import com.iosid.backend.security.JwtTokenProvider;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final AccessService accessService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository, JwtTokenProvider jwtTokenProvider, AccessService accessService) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.accessService = accessService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String account = normalizeAccount(request.getAccount());
        String password = normalizePassword(request.getPassword());
        User user = findByAccount(account).orElseGet(() -> createUser(account, password));

        if (user.getStatus() == UserStatus.DISABLED) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "账号已禁用");
        }
        if (!StringUtils.hasText(user.getPasswordHash())) {
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setUpdatedAt(LocalDateTime.now());
            user = userRepository.save(user);
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "账号或密码错误");
        }

        String token = jwtTokenProvider.createToken(user.getId());
        return new LoginResponse(token, toUserResponse(user), accessService.currentAccess(user.getId()));
    }

    public MeResponse me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "用户不存在"));
        return new MeResponse(toUserResponse(user), accessService.currentAccess(userId));
    }

    private Optional<User> findByAccount(String account) {
        return isPhone(account)
                ? userRepository.findByPhone(account)
                : userRepository.findByUsername(account);
    }

    private User createUser(String account, String password) {
        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        if (isPhone(account)) {
            user.setPhone(account);
            user.setUsername("u" + account);
        } else {
            user.setUsername(account);
        }
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException(HttpStatus.CONFLICT, "账号已存在，请直接登录");
        }
    }

    private String normalizeAccount(String account) {
        String value = account == null ? "" : account.trim();
        if (value.length() < 3 || value.length() > 32) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "账号长度需为 3-32 位");
        }
        if (!value.matches("^[A-Za-z0-9_@.\\-]+$")) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "账号只能包含字母、数字、下划线、点、横线或 @");
        }
        return value;
    }

    private String normalizePassword(String password) {
        String value = password == null ? "" : password;
        if (value.length() < 6 || value.length() > 64) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "密码长度需为 6-64 位");
        }
        return value;
    }

    private boolean isPhone(String value) {
        return value.matches("^1\\d{10}$");
    }

    private UserResponse toUserResponse(User user) {
        String name = user.getPhone() != null ? user.getPhone() : user.getUsername();
        return new UserResponse(user.getId(), name);
    }
}
