package com.nfclick.regtag.application.dto;

public record RegTagRequest(
        String tag_uid,
        String user_email,
        String user_phone
) {}
