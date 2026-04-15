package com.bulletinboard.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class CursorResponse<T> {
    private List<T> items;
    private String nextCursor;
    private String previousCursor;
    private int limit;
    private boolean hasNext;
    private boolean hasPrevious;
    private long totalCount;
}