package com.example.productservice.config;

import com.example.productservice.common.BaseResponse;
import com.example.productservice.exception.ApplicationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse<Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        var listErrors = ex.getBindingResult().getFieldErrors();
        List<String> message = new ArrayList<>();
        for (var error : listErrors){
            message.add(error.getField() + ": " + error.getDefaultMessage() );
        };
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponse<>(null, String.join("; ",message)));
    }

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<BaseResponse<Object>> handleApplicationException(ApplicationException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new BaseResponse<>(null, ex.getMessage()));
    }

//    @ExceptionHandler(RuntimeException.class)
//    public ResponseEntity<BaseResponse<Object>> handleRuntimeException(RuntimeException ex) {
//        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseResponse<>(null, ex.getMessage()));
//    }
}
