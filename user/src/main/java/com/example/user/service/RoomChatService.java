package com.example.user.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.user.Mapper.RoomMapper;
import com.example.user.Modal.RoomChat;
import com.example.user.Modal.User;
import com.example.user.dto.ApiResponse;
import com.example.user.dto.RoomRequest;
import com.example.user.dto.RoomResponse;
import com.example.user.exceptions.UserNotFoundException;
import com.example.user.repository.RoomChatRepository;
import com.example.user.repository.UserRepository;

@Service
public class RoomChatService {
        @Autowired
        private RoomChatRepository roomChatRepository;
        @Autowired
        private UserRepository userRepository;

        public ApiResponse CreateRoomChat(Integer ownerId, RoomRequest request) {
                RoomChat room = RoomMapper.requestToEntity(request, ownerId);
                RoomChat roomCreate = roomChatRepository.save(room);

                return new ApiResponse().builder()
                                .Data(roomCreate)
                                .success(true)
                                .build();
        }

        public ApiResponse AddUserToRoom(String email, Integer roomId) {
                User user = userRepository.findByEmail(email);
                if (user == null) {
                        throw new UserNotFoundException("user not found");
                }
                RoomChat roomChat = roomChatRepository.findById(roomId)
                                .orElseThrow(() -> new UserNotFoundException("not found"));

                roomChat.getUsers().add(user);
                user.getRoomChats().add(roomChat);
                RoomChat roomUpdate = roomChatRepository.save(roomChat);
                Map<String, Object> dataResponse = new HashMap<>();
                dataResponse.put("room", roomUpdate);
                dataResponse.put("msg", "Add user to room success");

                return new ApiResponse().builder()
                                .Data(dataResponse)
                                .success(true)
                                .build();
        }

        public ApiResponse KickUserFromRoom(Integer userid, Integer roomId) {
                User user = userRepository.findById(userid)
                                .orElseThrow(() -> new UserNotFoundException("user not found"));
                RoomChat roomChat = roomChatRepository.findById(roomId)
                                .orElseThrow(() -> new UserNotFoundException("room not found"));
                user.getRoomChats().remove(roomChat);
                roomChat.getUsers().remove(user);
                RoomChat roomUpdate = roomChatRepository.save(roomChat);
                Map<String, Object> dataResponse = new HashMap<>();
                dataResponse.put("room", roomUpdate);
                dataResponse.put("msg", "kick user to room success");

                return new ApiResponse().builder()
                                .Data(dataResponse)
                                .success(true)
                                .build();

        }

        public ApiResponse checkExsitsRoomChat(Integer roomId) {
                RoomChat roomCheck = this.roomChatRepository.findById(roomId).orElseThrow(
                                () -> new UserNotFoundException("room not found"));
                Map<String, Object> dataResponse = new HashMap<>();
                dataResponse.put("msg", "room exsits");
                return new ApiResponse().builder()
                                .Data(dataResponse)
                                .success(true)
                                .build();
        }

        public ApiResponse getAllRoomForUser(Integer userId) {
                List<RoomChat> roomList = roomChatRepository.findAll();
                List<RoomResponse> responses = roomList.stream().map(item -> RoomMapper.entityToResponse(item))
                                .toList();
                return new ApiResponse().builder()
                                .Data(responses)
                                .success(true)
                                .build();

        }

        public ApiResponse searchRoomChat(String Keyword) {
                List<RoomChat> roomList = roomChatRepository.searchRoomChat(Keyword);
                List<RoomResponse> responses = roomList.stream()
                                .filter(item -> item.getIsDelete() != true)
                                .filter(item -> item.getTypeRoom() != "PRIVATE")
                                .map(RoomMapper::entityToResponse)
                                .collect(Collectors.toList());

                return new ApiResponse().builder()
                                .Data(responses)
                                .success(true)
                                .build();
        }

}
