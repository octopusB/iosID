package com.iosid.backend.service;

import com.iosid.backend.common.BusinessException;
import com.iosid.backend.config.AppProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final AppProperties appProperties;

    public AdminService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public void requireAdmin(String password) {
        String expected = appProperties.getAdmin().getPassword();
        if (password == null || expected == null || !expected.equals(password)) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "管理员密码错误");
        }
    }
}
