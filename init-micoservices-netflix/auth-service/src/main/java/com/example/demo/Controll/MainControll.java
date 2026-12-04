package com.example.demo.Controll;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.DTO.AuthDTOS;
import com.example.demo.Servise.RedisSerivce;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "auth", description = "Регистрация и вход пользователя")
@RestController
@RequestMapping("/auth-public")
public class MainControll {

    private final RedisSerivce redisS;

    public MainControll(RedisSerivce redisS) {
        this.redisS = redisS;
    }

    @Operation(description = "Регистрация нового пользователя")
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody AuthDTOS dto) {
        String result = redisS.register(dto);

        return switch (result) {
            case "BAD_REQUEST" -> ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
            case "GONE" -> ResponseEntity.status(HttpStatus.GONE).body(result);
            default -> ResponseEntity.status(HttpStatus.CREATED).body(result);
        };
    }

    @Operation(description = "Вход пользователя")
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody AuthDTOS dto) {
        try {
            return ResponseEntity.ok(redisS.login(dto));
        } catch (BadCredentialsException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        }
    }
}
