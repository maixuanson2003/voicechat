
package com.example.user.controller;

import com.example.user.dto.ApiResponse;
import com.example.user.dto.RoomRequest;
import com.example.user.service.RoomChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users") // tránh trùng bean name với UserController
public class RoomChatController {

    @Autowired
    private RoomChatService roomChatService;

    @PostMapping("/private/create/room/{ownerId}")
    public ApiResponse createRoom(@PathVariable("ownerId") Integer ownerId,
            @RequestBody RoomRequest request) {
        return roomChatService.CreateRoomChat(ownerId, request);
    }

    @PostMapping("/private/add-user/{roomId}")
    public ApiResponse addUserToRoom(@PathVariable("roomId") Integer roomId,
            @RequestParam String email) {
        return roomChatService.AddUserToRoom(email, roomId);
    }

    @DeleteMapping("/private/kick")
    public ApiResponse kickUserFromRoom(@RequestParam Integer roomId,
            @RequestParam Integer userId) {
        return roomChatService.KickUserFromRoom(userId, roomId);
    }

    @GetMapping("/private/user/{userId}")
    public ApiResponse getAllRoomsForUser(@PathVariable("userId") Integer userId) {
        return roomChatService.getAllRoomForUser(userId);
    }

    @GetMapping("/public/search/room")
    public ApiResponse searchRooms(@RequestParam String keyword) {
        return roomChatService.searchRoomChat(keyword);
    }

    @GetMapping("/public/room/exsits/{id}")
    public ApiResponse searchRooms(@PathVariable("id") Integer roomId) {
        return roomChatService.checkExsitsRoomChat(roomId);
    }
}
