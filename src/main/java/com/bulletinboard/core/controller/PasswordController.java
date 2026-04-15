package com.bulletinboard.core.controller;

import com.bulletinboard.core.dto.request.ChangePasswordRequest;
import com.bulletinboard.core.dto.request.ForgotPasswordRequest;
import com.bulletinboard.core.dto.request.ResetPasswordRequest;
import com.bulletinboard.core.service.PasswordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/password")
@RequiredArgsConstructor
@Tag(name = "Управление паролем", description = "Смена и восстановление пароля")
@Slf4j
public class PasswordController {

    private final PasswordService passwordService;

    @PostMapping("/change")
    @PreAuthorize("isAuthenticated()")
    @Operation(
            summary = "Смена пароля",
            description = "Позволяет авторизованному пользователю сменить свой пароль"
    )
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        passwordService.changePassword(userDetails.getUsername(), request);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Пароль успешно изменён");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot")
    @Operation(
            summary = "Забыли пароль",
            description = "Отправляет на email ссылку для сброса пароля"
    )
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        passwordService.forgotPassword(request);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Инструкции по восстановлению пароля отправлены на " + request.getEmail());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset")
    @Operation(
            summary = "Сброс пароля",
            description = "Устанавливает новый пароль по токену из письма"
    )
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordService.resetPassword(request);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Пароль успешно сброшен. Теперь вы можете войти с новым паролем.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate-token")
    @Operation(
            summary = "Проверить токен",
            description = "Проверяет, действителен ли токен для сброса пароля"
    )
    public ResponseEntity<Map<String, Boolean>> validateToken(
            @RequestParam String token) {

        boolean isValid = passwordService.validateResetToken(token);

        Map<String, Boolean> response = new HashMap<>();
        response.put("valid", isValid);
        return ResponseEntity.ok(response);
    }
}