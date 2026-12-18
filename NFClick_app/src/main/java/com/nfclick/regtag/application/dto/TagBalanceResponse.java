package com.nfclick.regtag.application.dto;

import com.nfclick.regtag.domain.model.TagBalance;

import java.time.LocalDateTime;

public record TagBalanceResponse(
        Long tag_balance_id,
        String tag_uid,
        int tag_balance,
        LocalDateTime last_change_date
) {
    public static TagBalanceResponse from(TagBalance b) {
        return new TagBalanceResponse(b.getTagBalanceId(), b.getTagUid(), b.getTagBalance(), b.getLastChangeDate());
    }
}
