package com.example.user.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.user.Modal.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    // Tìm user theo email, dùng Optional để tránh null
    @Query("SELECT u FROM User u WHERE u.email = :email")
    User findByEmail(@Param("email") String email);

    // Tìm user theo số điện thoại
    @Query("SELECT u FROM User u WHERE u.phone = :phone")
    User findByPhone(@Param("phone") String phone);

    @Query("SELECT u FROM User u WHERE u.isDelete = false")
    List<User> findAllUser();

}