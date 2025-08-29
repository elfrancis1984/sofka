package com.sofka.accounts.api;

import com.sofka.accounts.service.MovimientoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MovimientoService.SaldoInsuficienteException.class)
    public ResponseEntity<Map<String,Object>> saldoInsuficiente(MovimientoService.SaldoInsuficienteException ex) {
        Map<String,Object> body = new HashMap<>();
        body.put("type", "https://errors.sofka.com/insufficient-funds");
        body.put("title", "Saldo no disponible");
        body.put("status", 422);
        body.put("detail", ex.getMessage());
        return ResponseEntity.status(422).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> invalid(MethodArgumentNotValidException ex) {
        Map<String,Object> body = new HashMap<>();
        body.put("title", "Solicitud inválida");
        body.put("status", 400);
        body.put("detail", ex.getFieldError() != null ? ex.getFieldError().getDefaultMessage() : "Datos inválidos");
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> generic(Exception ex) {
        Map<String,Object> body = new HashMap<>();
        body.put("title", "Error interno");
        body.put("status", 500);
        body.put("detail", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}

