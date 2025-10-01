package com.example.favorites.dto;

import lombok.Data;

@Data
public class LoginUserDto {
    private String userName;
    private String password;

    @Override
    public String toString() {
        return "LoginUserDto{" +
                "userName='" + userName + '\'' +
                ", password='" + password + '\'' +
                '}';
    }

}
