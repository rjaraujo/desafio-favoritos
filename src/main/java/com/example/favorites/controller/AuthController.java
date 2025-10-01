package com.example.favorites.controller;

import com.example.favorites.dto.LoginUserDto;
import com.example.favorites.dto.RegisterUserDto;
import com.example.favorites.entity.User;
import com.example.favorites.repository.UserRepository;
import com.example.favorites.security.JwtService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository repo;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    // Registro de usuário
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterUserDto request) {
        if (repo.findByUserName(request.getUserName()).isPresent()) {
            return ResponseEntity.badRequest().body("Usuário já existe!");
        }

        User user = new User();
        user.setUserName(request.getUserName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        repo.save(user);
        return ResponseEntity.ok("Usuário registrado com sucesso!");
    }

    // Login de usuário
    @PostMapping("/login")
    public ResponseEntity<LoginUserDto> login(@RequestBody LoginUserDto request) {

        // Autenticação usando username (ou email se preferir)
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUserName(),   
                        request.getPassword()    
                )
        );

        // Recupera UserDetails do Authentication
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Gera token JWT
        String token = jwtService.generateToken(authentication);

        return ResponseEntity.ok(new LoginUserDto());
    }
}
