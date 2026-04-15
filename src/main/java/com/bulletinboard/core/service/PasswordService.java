package com.bulletinboard.core.service;

import com.bulletinboard.core.dto.request.ChangePasswordRequest;
import com.bulletinboard.core.dto.request.ForgotPasswordRequest;
import com.bulletinboard.core.dto.request.ResetPasswordRequest;
import com.bulletinboard.core.entity.PasswordResetToken;
import com.bulletinboard.core.entity.User;
import com.bulletinboard.core.exception.ResourceNotFoundException;
import com.bulletinboard.core.repository.PasswordResetTokenRepository;
import com.bulletinboard.core.repository.UserRepository;
import com.bulletinboard.modules.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    @Transactional
    public void changePassword(String userEmail, ChangePasswordRequest request) {
        log.info("Смена пароля для пользователя: {}", userEmail);

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Новый пароль и подтверждение не совпадают");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Неверный текущий пароль");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Пароль успешно изменён для пользователя: {}", userEmail);

        notificationService.sendPasswordChangedNotification(
                user.getId(),
                user.getEmail(),
                user.getName()
        );
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        log.info("Запрос на сброс пароля для email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь с таким email не найден"));

        tokenRepository.deleteByUser(user);
        PasswordResetToken resetToken = new PasswordResetToken(user);
        tokenRepository.save(resetToken);

        notificationService.sendPasswordResetEmail(
                user.getId(),
                user.getEmail(),
                user.getName(),
                resetToken.getToken()
        );
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        log.info("Сброс пароля по токену");

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Пароли не совпадают");
        }

        PasswordResetToken resetToken = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new IllegalArgumentException("Недействительный токен"));

        if (!resetToken.isValid()) {
            throw new IllegalArgumentException("Токен истёк или уже использован");
        }

        User user = resetToken.getUser();

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        log.info("Пароль успешно сброшен для пользователя: {}", user.getEmail());

        notificationService.sendPasswordResetSuccessNotification(
                user.getId(),
                user.getEmail(),
                user.getName()
        );
    }

    public boolean validateResetToken(String token) {
        return tokenRepository.findByToken(token)
                .map(PasswordResetToken::isValid)
                .orElse(false);
    }
}