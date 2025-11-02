package com.example.user.Mapper;

import javax.swing.text.html.parser.Entity;

import com.example.user.Modal.User;

import com.example.user.dto.UserRegister;
import com.example.user.dto.UserResponse;

public class UserMapper {
    public static UserResponse EntityToResponse(User user) {
        return new UserResponse().builder()
                .Id(user.getId())
                .email(user.getEmail())
                .phone(user.getPhone())
                .status(user.getStatus())
                .role(user.getRole())
                .build();
    }

    public static User RequestToEntity(UserRegister request, String hashPassword) {
        return new User().builder()
                .email(request.getEmail())
                .phone(null)
                .password(hashPassword)
                .status("ACTIVE")
                .role("USER")
                .isDelete(false)
                .build();
    }
}
