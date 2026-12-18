package com.nfclick.tagscan.application.dto;

/// DTO - data transfer obj то есть объект для передачи данных
/// здесь мы просто описываем объект который будет содержать передаваемую информацию

public record TagScanRequest (
        String tag_uid,
        String device_id
) {}
