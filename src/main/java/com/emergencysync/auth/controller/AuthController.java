package com.emergencysync.auth.controller;

import com.emergencysync.auth.dto.AuthResponseDto;
import com.emergencysync.auth.dto.LoginRequestDto;
import com.emergencysync.auth.dto.RegisterRequestDto;
import com.emergencysync.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Void> register (@Valid @RequestBody RegisterRequestDto request){
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login (@Valid @RequestBody LoginRequestDto request){
        return ResponseEntity.ok(authService.login(request));
    }
}
