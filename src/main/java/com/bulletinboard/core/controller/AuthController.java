package com.bulletinboard.core.controller;

import com.bulletinboard.core.dto.request.LoginRequest;
import com.bulletinboard.core.dto.request.RegisterRequest;
import com.bulletinboard.core.dto.response.AuthResponse;
import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.security.JwtTokenProvider;
import com.bulletinboard.core.service.UserService;
import com.bulletinboard.modules.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Аутентификация", description = "Регистрация и вход в систему")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtTokenProvider tokenProvider;
    private final NotificationService notificationService;


    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    @PostMapping("/login")
    @Operation(summary = "Вход в систему public", description = "Аутентификация пользователя и получение JWT токена")
    public ResponseEntity<AuthResponse> login(
            @Parameter(description = "Данные для входа", required = true)
            @Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);

        User user = userService.findByEmail(loginRequest.getEmail());

        AuthResponse response = new AuthResponse(
                jwt,
                jwtExpiration,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    @Operation(summary = "Регистрация нового пользователя public", description = "Создание новой учетной записи")
    public ResponseEntity<?> register(
            @Parameter(description = "Данные для регистрации", required = true)
            @Valid @RequestBody RegisterRequest registerRequest) {
        User user = userService.registerUser(registerRequest);

        notificationService.sendWelcomeEmail(user.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("User registered successfully. Please login.");
    }

    @PostMapping("/logout")
    @Operation(summary = "Выход из системы", description = "Завершение сеанса (клиент должен удалить токен)")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Logged out successfully");
    }

    @GetMapping("/me")
    @Operation(summary = "Информация о текущем пользователе", description = "Получение данных авторизованного пользователя")
    public ResponseEntity<AuthResponse> getCurrentUser(
            @Parameter(hidden = true)
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService.findByEmail(userDetails.getUsername());

        AuthResponse response = new AuthResponse(
                null,
                jwtExpiration,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );

        return ResponseEntity.ok(response);
    }
}