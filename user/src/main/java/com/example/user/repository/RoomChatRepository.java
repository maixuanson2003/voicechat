package com.example.user.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.user.Modal.RoomChat;

@Repository
public interface RoomChatRepository extends JpaRepository<RoomChat, Integer> {
    @Query("SELECT r FROM RoomChat r WHERE r.title LIKE %:title%")
    List<RoomChat> searchRoomChat(@Param("title") String title);

}
