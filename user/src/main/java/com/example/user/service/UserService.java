package com.example.user.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.user.Mapper.UserMapper;
import com.example.user.Modal.User;
import com.example.user.config.JwtConfig;
import com.example.user.config.rabbirmq.Producer;
import com.example.user.dto.ApiResponse;
import com.example.user.dto.LoginInfo;
import com.example.user.dto.UserRegister;
import com.example.user.dto.UserResponse;
import com.example.user.exceptions.AuthenticationFailedException;
import com.example.user.exceptions.UserNotFoundException;
import com.example.user.repository.UserRepository;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtConfig jwtConfig;

    @Autowired
    private Producer comunicationService;

    public ApiResponse register(UserRegister user) {
        User checkUser = userRepository.findByEmail(user.getEmail());
        if (checkUser != null) {
            throw new UserNotFoundException("User have already exsits");
        }
        String hashPassword = passwordEncoder.encode(user.getPassword());
        User dataCreate = UserMapper.RequestToEntity(user, hashPassword);
        User userCreate = userRepository.save(dataCreate);

        UserResponse response = UserMapper.EntityToResponse(userCreate);
        String token = jwtConfig.createToken(userCreate, userCreate.getRole());
        Map<String, Object> responseData = new HashMap<>();

        responseData.put("user", response);

        responseData.put("token", token);
        new ApiResponse();
        return ApiResponse.builder()
                .Data(responseData)
                .success(true)
                .build();
    }

    public User getUserByType(String type, String loginsignature) {
        if (type.equals("phone")) {

            User user = userRepository.findByPhone(loginsignature);
            System.out.println(user);
            return user;
        }
        if (type.equals("email")) {
            System.out.print("email");
            User user = userRepository.findByEmail(loginsignature);
            System.out.println(user);
            return user;
        }
        return null;

    }

    public ApiResponse login(LoginInfo login, String type) {
        User user = getUserByType(type, login.getLoginSignature());
        if (user == null) {
            throw new AuthenticationFailedException("phone or email not correct");
        }
        boolean isPasswordMatch = passwordEncoder.matches(login.getPassword(), user.getPassword());
        if (!isPasswordMatch) {
            throw new AuthenticationFailedException("Invalid password");
        }
        UserResponse userResponse = UserMapper.EntityToResponse(user);
        String token = jwtConfig.createToken(user, user.getRole());
        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("user", userResponse);
        dataResponse.put("token", token);
        return ApiResponse.builder()
                .Data(dataResponse)
                .success(true)
                .build();
    }

    public ApiResponse getAllUser() {

        List<User> userList = userRepository.findAllUser();
        List<UserResponse> response = userList.stream().map((user) -> UserMapper.EntityToResponse(user)).toList();

        return ApiResponse.builder()
                .Data(response)
                .success(true)
                .build();

    }

    public ApiResponse getUserById(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("not found"));
        UserResponse response = UserMapper.EntityToResponse(user);
        return ApiResponse.builder()
                .Data(response)
                .success(true)
                .build();
    }

    public ApiResponse bannedUser(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("not found"));

        user.setStatus("BANNED");

        User userUpdate = userRepository.save(user);
        UserResponse response = UserMapper.EntityToResponse(userUpdate);
        return ApiResponse.builder()
                .Data(response)
                .success(true)
                .build();
    }

    public ApiResponse UpdateUserProfile(Integer userId, String email, String phone, String password) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("not found"));
        if (email != null) {
            user.setEmail(email);

        }
        if (phone != null) {
            user.setPhone(phone);
        }
        if (password != null) {
            String hashPassword = passwordEncoder.encode(password);
            user.setPassword(hashPassword);
        }
        User userUpdate = userRepository.save(user);
        UserResponse response = UserMapper.EntityToResponse(userUpdate);
        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("user", response);
        dataResponse.put("msg", "update Profile user success");
        return ApiResponse.builder()
                .Data(dataResponse)
                .success(true)
                .build();
    }

    public ApiResponse DeleteUserAccount(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("not found"));

        user.setIsDelete(true);
        user.getRoomChats().clear();
        User userUpdate = userRepository.save(user);
        comunicationService.sendMessage(userId);
        UserResponse response = UserMapper.EntityToResponse(userUpdate);
        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("user", response);
        dataResponse.put("msg", "delete user success");
        return ApiResponse.builder()
                .Data(dataResponse)
                .success(true)
                .build();
    }

    public ApiResponse UserReactRoomVoice(Integer roomvoiceId, Integer userId, String type) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("not found"));
        if (type == "LEAVE") {
            user.setRoomVoiceId(null);
        }
        if (type == "JOIN") {
            user.setRoomVoiceId(roomvoiceId);
        }
        User userUpdate = userRepository.save(user);
        UserResponse response = UserMapper.EntityToResponse(userUpdate);
        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("user", response);
        dataResponse.put("msg", "delete user success");
        return ApiResponse.builder()
                .Data(dataResponse)
                .success(true)
                .build();

    }

}
