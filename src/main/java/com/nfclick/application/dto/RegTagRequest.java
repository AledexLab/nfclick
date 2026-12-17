package com.nfclick.application.dto;

public record RegTagRequest(
        String tag_uid,
        String user_email,
        String user_phone
) {}
