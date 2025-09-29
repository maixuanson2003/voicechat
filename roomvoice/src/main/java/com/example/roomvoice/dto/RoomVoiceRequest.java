package com.example.roomvoice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RoomVoiceRequest {
    private Integer userId;
    private Integer RoomId;
    private String Title;
    private Integer MaxUser;
}
