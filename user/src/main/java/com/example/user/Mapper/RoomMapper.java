package com.example.user.Mapper;

import com.example.user.Modal.RoomChat;
import com.example.user.dto.RoomRequest;
import com.example.user.dto.RoomResponse;

public class RoomMapper {
    public static RoomChat requestToEntity(RoomRequest room, Integer ownerId) {
        return new RoomChat().builder()
                .title(room.getTitle())
                .ownerId(ownerId)
                .typeRoom(room.getTypeRoom())
                .welcome(room.getWelcome())
                .build();

    }

    public static RoomResponse entityToResponse(RoomChat roomChat) {
        return new RoomResponse().builder()
                .Id(roomChat.getId())
                .title(roomChat.getTitle())
                .typeRoom(roomChat.getTypeRoom())
                .welcome(roomChat.getWelcome())
                .build();
    }

}
