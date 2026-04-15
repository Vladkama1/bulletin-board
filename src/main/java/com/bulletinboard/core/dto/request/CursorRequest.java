package com.bulletinboard.core.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class CursorRequest {
    private String cursor;
    private int limit = 10;
    private String direction = "next";
    private String sortBy = "createdAt";
    private String sortDir = "desc";
}