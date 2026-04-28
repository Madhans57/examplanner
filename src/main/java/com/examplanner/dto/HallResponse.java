package com.examplanner.dto;

public record HallResponse(
        Long id,
        String code,
        String name,
        Integer capacity,
        Integer rowsCount,
        Integer columnsCount,
        boolean active
) {
}
