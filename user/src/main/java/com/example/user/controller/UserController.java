
package com.example.user.controller;

import com.example.user.dto.ApiResponse;
import com.example.user.dto.LoginInfo;
import com.example.user.dto.UserRegister;
import com.example.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users") // tránh trùng bean name với controller khác
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/public/register")
    public ApiResponse register(@RequestBody UserRegister userRegister) {
        return userService.register(userRegister);
    }

    @PostMapping("/public/login")
    public ApiResponse login(@RequestBody LoginInfo login,
            @RequestParam(defaultValue = "email") String type) {
        System.out.println(type);
        return userService.login(login, type);
    }

    @GetMapping("/private/all")
    public ApiResponse getAllUsers() {
        return userService.getAllUser();
    }

    @GetMapping("/private/{id}")
    public ApiResponse getUserById(@PathVariable("id") Integer userId) {
        return userService.getUserById(userId);
    }

    @PutMapping("/private/{id}/ban")
    public ApiResponse banUser(@PathVariable("id") Integer userId) {
        return userService.bannedUser(userId);
    }

    @PutMapping("/private/{id}/update")
    public ApiResponse updateProfile(@PathVariable("id") Integer userId,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String password) {
        return userService.UpdateUserProfile(userId, email, phone, password);
    }

    @DeleteMapping("/{id}/delete")
    public ApiResponse deleteUser(@PathVariable("id") Integer userId) {
        return userService.DeleteUserAccount(userId);
    }

    @PutMapping("/public/react/room")
    public ApiResponse reactRoom(@RequestParam Integer userid, @RequestParam Integer roomid,
            @RequestParam String type) {
        return userService.UserReactRoomVoice(roomid, userid, type);
    }
}
