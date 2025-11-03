package com.example.roomvoice.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.roomvoice.dto.ApiResponse;
import com.example.roomvoice.dto.RoomVoiceRequest;
import com.example.roomvoice.dto.RoomVoiceResponse;
import com.example.roomvoice.exceptions.UserNotFoundException;
import com.example.roomvoice.exceptions.ValidationFailedException;
import com.example.roomvoice.mapper.RoomMapper;
import com.example.roomvoice.model.RoomVoice;
import com.example.roomvoice.repository.RoomVoiceRepository;

import reactor.core.publisher.Mono;

@Service
public class RoomVoiceService {
    @Autowired
    private RoomVoiceRepository roomvoiceRepository;

    @Autowired
    private WebClient webClient;

    public ApiResponse addRoomVoiceToUser(RoomVoiceRequest room) {
        RoomVoice roomExsits = roomvoiceRepository.findRoomVoiceByTitle(room.getTitle());
        if (roomExsits != null) {
            throw new UserNotFoundException("room exsits");
        }
        RoomVoice roomCreate = RoomMapper.RequestToEntity(room);

        RoomVoice NewRoom = roomvoiceRepository.save(roomCreate);
        RoomVoiceResponse RoomResponse = RoomMapper.EntityToResponse(NewRoom);
        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("RoomVoice", RoomResponse);
        dataResponse.put("msg", "Add room success");

        return new ApiResponse().builder()
                .Data(dataResponse)
                .success(true)
                .build();
    }

    public ApiResponse getAllRoomVoiceForRoomChat(Integer RoomChatId) {

        List<RoomVoice> roomList = roomvoiceRepository.findAllByRoomChat(RoomChatId);
        List<RoomVoiceResponse> roomResponse = roomList.stream().map(item -> RoomMapper.EntityToResponse(item))
                .toList();
        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("RoomVoice", roomResponse);
        dataResponse.put("msg", "get rooms success");

        return new ApiResponse().builder()
                .Data(dataResponse)
                .success(true)
                .build();
    }

    public ApiResponse userJoinToRoomVoice(Integer userId, Integer roomvoiceId, String type) {
        RoomVoice roomVoice = roomvoiceRepository.findById(roomvoiceId)
                .orElseThrow(() -> new UserNotFoundException("room not found"));

        if (roomVoice.getCurrentCount() >= roomVoice.getMaxUser()) {
            throw new ValidationFailedException("room has limited exceed");
        }
        Mono<ApiResponse> result = webClient.put()
                .uri(uriBuilder -> uriBuilder
                        .path("/public/react/room")
                        .queryParam("userid", userId)
                        .queryParam("roomid", roomvoiceId)
                        .queryParam("type", type)
                        .build())
                .retrieve()
                .bodyToMono(ApiResponse.class);
        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("msg", " user join rooms success");
        return new ApiResponse().builder()
                .Data(dataResponse)
                .success(true)
                .build();

    }

    public ApiResponse UpdateRoomVoice(Integer roomvoiceId, String title, Integer MaxUser, String Status) {
        RoomVoice roomVoice = roomvoiceRepository.findById(roomvoiceId)
                .orElseThrow(() -> new UserNotFoundException("room not found"));

        if (title != null) {
            roomVoice.setTitle(title);
        }
        if (MaxUser != null) {
            roomVoice.setMaxUser(MaxUser);
        }
        if (Status != null) {
            roomVoice.setStatus(Status);
        }
        RoomVoice roomUpdate = roomvoiceRepository.save(roomVoice);
        RoomVoiceResponse roomResponse = RoomMapper.EntityToResponse(roomUpdate);

        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("RoomVoice", roomResponse);
        dataResponse.put("msg", "add user rooms success");
        return new ApiResponse().builder()
                .Data(dataResponse)
                .success(true)
                .build();

    }

    public ApiResponse checkRoomvoiceExsits(Integer roomId) {
        RoomVoice roomVoice = roomvoiceRepository.findById(roomId)
                .orElseThrow(() -> new UserNotFoundException("room not found"));
        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("msg", "room exsits");
        return new ApiResponse().builder()
                .Data(dataResponse)
                .success(true)
                .build();
    }

    public ApiResponse DeleteRoomVoice(Integer roomvoiceId) {
        RoomVoice roomVoice = roomvoiceRepository.findById(roomvoiceId)
                .orElseThrow(() -> new UserNotFoundException("room not found"));
        roomVoice.setIsDelete(true);
        RoomVoice roomUpdate = roomvoiceRepository.save(roomVoice);
        RoomVoiceResponse roomResponse = RoomMapper.EntityToResponse(roomUpdate);

        Map<String, Object> dataResponse = new HashMap<>();
        dataResponse.put("RoomVoice", roomResponse);
        dataResponse.put("msg", "delete room success");
        return new ApiResponse().builder()
                .Data(dataResponse)
                .success(true)
                .build();
    }
}
