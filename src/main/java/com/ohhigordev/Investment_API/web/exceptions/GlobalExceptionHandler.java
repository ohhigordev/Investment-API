package com.ohhigordev.Investment_API.web.exceptions;

import com.ohhigordev.Investment_API.domain.exceptions.BusinessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice // Intercepta exceções em todos os controllers
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<String> handleBusinessException(BusinessException ex){
        // Transforma um erro de negócio em um 400 (Bad request)
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
