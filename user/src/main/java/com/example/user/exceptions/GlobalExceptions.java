
package com.example.user.exceptions;

import com.example.user.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptions {

    // Lỗi validation
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleValidationException(ValidationFailedException ex) {
        Map<String, Object> data = new HashMap<>();
        data.put("msg", ex.getMessage());
        ApiResponse response = ApiResponse.builder()
                .Data(data)
                .success(false)
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // Lỗi user không tồn tại
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiResponse> handleUserNotFound(UserNotFoundException ex) {
        Map<String, Object> data = new HashMap<>();
        data.put("msg", ex.getMessage());
        ApiResponse response = ApiResponse.builder()
                .Data(data)

                .success(false)

                .build();

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    // Lỗi xác thực (login sai)
    @ExceptionHandler(AuthenticationFailedException.class)
    public ResponseEntity<ApiResponse> handleAuthenticationFailed(AuthenticationFailedException ex) {
        Map<String, Object> data = new HashMap<>();
        data.put("msg", ex.getMessage());
        ApiResponse response = ApiResponse.builder()
                .Data(data)

                .success(false)

                .build();

        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    // Lỗi phân quyền (không có quyền)
    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<ApiResponse> handleAuthorizationException(AuthorizationException ex) {
        Map<String, Object> data = new HashMap<>();
        data.put("msg", ex.getMessage());
        ApiResponse response = ApiResponse.builder()
                .Data(data)
                .success(false)
                .build();

        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    // Lỗi runtime khác
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse> handleRuntimeException(RuntimeException ex) {
        Map<String, Object> data = new HashMap<>();
        data.put("msg", ex.getMessage());
        ApiResponse response = ApiResponse.builder()
                .Data(data)
                .success(false)
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // Lỗi chung nhất
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleException(Exception ex) {
        Map<String, Object> data = new HashMap<>();
        data.put("msg", ex.getMessage());
        ApiResponse response = ApiResponse.builder()
                .Data(data)
                .success(false)
                .build();
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
