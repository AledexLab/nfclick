package com.nfclick.regtag.application.dto;

import com.nfclick.regtag.domain.model.RegTag;

import java.time.LocalDateTime;

public record RegTagResponse(
        Long reg_tag_id,
        String tag_uid,
        String user_email,
        String user_phone,
        LocalDateTime registration_date
) {
    public static RegTagResponse from(RegTag t) {
        return new RegTagResponse(t.getRegTagId(), t.getTagUid(), t.getUserEmail(),
                t.getUserPhone(), t.getRegistrationDate());
    }
}
