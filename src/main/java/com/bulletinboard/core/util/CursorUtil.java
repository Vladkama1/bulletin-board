package com.bulletinboard.core.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;

public class CursorUtil {

    public static String encodeCursor(LocalDateTime dateTime, Long id) {
        String raw = dateTime.toString() + ":" + id;
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public static CursorData decodeCursor(String cursor) {
        try {
            String decoded = new String(
                    Base64.getUrlDecoder().decode(cursor),
                    StandardCharsets.UTF_8
            );
            String[] parts = decoded.split(":");
            return new CursorData(
                    LocalDateTime.parse(parts[0]),
                    Long.parseLong(parts[1])
            );
        } catch (Exception e) {
            return null;
        }
    }

    @Getter
    @AllArgsConstructor
    public static class CursorData {
        private final LocalDateTime dateTime;
        private final Long id;
    }
}