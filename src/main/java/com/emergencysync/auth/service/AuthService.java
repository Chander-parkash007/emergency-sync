package com.emergencysync.auth.service;

import com.emergencysync.auth.dto.AuthResponseDto;
import com.emergencysync.auth.dto.LoginRequestDto;
import com.emergencysync.auth.dto.RegisterRequestDto;
import com.emergencysync.user.domain.User;
import com.emergencysync.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void register(RegisterRequestDto request){
        if (userRepository.existsByEmail(request.getEmail())){
            throw new IllegalArgumentException("Email already exists : "+request.getEmail());
        }
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(request.getRole())
                .isActive(false)
                .build();

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(user);


    }

    public AuthResponseDto login (LoginRequestDto request){
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(()-> new IllegalArgumentException("User not found"));
        if (!user.isActive()){
            throw new IllegalArgumentException(
                    "Account is not activated. Please contact your administrator");
        }
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        String token = jwtService.generateToken(user);
        return AuthResponseDto.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .build();



    }
}
