package com.example.roomvoice.mapper;

import com.example.roomvoice.dto.RoomVoiceRequest;
import com.example.roomvoice.dto.RoomVoiceResponse;
import com.example.roomvoice.model.RoomVoice;

public class RoomMapper {
    public static RoomVoiceResponse EntityToResponse(RoomVoice room) {
        return new RoomVoiceResponse().builder()
                .Title(room.getTitle())
                .MaxUser(room.getMaxUser())
                .Status(room.getStatus())
                .build();
    }

    public static RoomVoice RequestToEntity(RoomVoiceRequest roomVoiceRequest) {
        return new RoomVoice().builder()

                .roomId(roomVoiceRequest.getRoomId())
                .title(roomVoiceRequest.getTitle())
                .currentCount(0)
                .maxUser(roomVoiceRequest.getMaxUser())
                .status("ACTIVE")
                .build();
    }
}
