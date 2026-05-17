package com.iosid.backend.dto;

import javax.validation.constraints.NotBlank;

public class LoginRequest {

    @NotBlank(message = "不能为空")
    private String account;

    @NotBlank(message = "不能为空")
    private String password;

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
