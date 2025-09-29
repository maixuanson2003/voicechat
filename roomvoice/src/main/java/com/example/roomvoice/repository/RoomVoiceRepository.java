package com.example.roomvoice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.roomvoice.model.RoomVoice;

@Repository
public interface RoomVoiceRepository extends JpaRepository<RoomVoice, Integer> {
    @Query("SELECT u FROM RoomVoice u WHERE u.title = :title")
    RoomVoice findRoomVoiceByTitle(@Param("title") String title);

    @Query("SELECT u FROM RoomVoice u WHERE u.roomId = :roomid AND u.isDelete=false AND u.status='ACTIVE'")
    List<RoomVoice> findAllByRoomChat(@Param("roomid") Integer roomid);

}
