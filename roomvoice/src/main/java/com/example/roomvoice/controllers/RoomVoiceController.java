package com.example.roomvoice.controllers;

import com.example.roomvoice.dto.ApiResponse;
import com.example.roomvoice.dto.RoomVoiceRequest;
import com.example.roomvoice.service.RoomVoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/roomvoice")
public class RoomVoiceController {

    @Autowired
    private RoomVoiceService roomVoiceService;

    /**
     * Tạo phòng mới
     */
    @PostMapping("/private/add")
    public ApiResponse addRoomVoice(@RequestBody RoomVoiceRequest request) {
        return roomVoiceService.addRoomVoiceToUser(request);
    }

    @GetMapping("/public/exsits/{id}")
    public ApiResponse getMethodName(@PathVariable("id") Integer roomId) {
        return roomVoiceService.checkRoomvoiceExsits(roomId);
    }

    /**
     * Lấy tất cả RoomVoice của một RoomChat
     */
    @GetMapping("/private/roomchat/{roomChatId}")
    public ApiResponse getAllRoomVoiceForRoomChat(@PathVariable("roomChatId") Integer roomChatId) {
        return roomVoiceService.getAllRoomVoiceForRoomChat(roomChatId);
    }

    /**
     * User join/leave/react room voice
     */
    @PutMapping("/private/user/react")
    public ApiResponse userJoinToRoomVoice(@RequestParam Integer userId,
            @RequestParam Integer roomvoiceId,
            @RequestParam String type) {
        return roomVoiceService.userJoinToRoomVoice(userId, roomvoiceId, type);
    }

    /**
     * Update room voice info
     */
    @PutMapping("/private/update")
    public ApiResponse updateRoomVoice(@RequestParam Integer roomvoiceId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer maxUser,
            @RequestParam(required = false) String status) {
        return roomVoiceService.UpdateRoomVoice(roomvoiceId, title, maxUser, status);
    }

    /**
     * Soft delete room voice
     */
    @DeleteMapping("/private/delete/{roomvoiceId}")
    public ApiResponse deleteRoomVoice(@PathVariable Integer roomvoiceId) {
        return roomVoiceService.DeleteRoomVoice(roomvoiceId);
    }
}
