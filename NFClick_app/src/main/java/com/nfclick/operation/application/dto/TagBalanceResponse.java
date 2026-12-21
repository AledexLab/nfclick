package com.nfclick.operation.application.dto;

import com.nfclick.operation.domain.model.TagBalance;

import java.time.LocalDateTime;

public record TagBalanceResponse(
        Long tag_balance_id,
        String tag_uid,
        int tag_balance,
        LocalDateTime last_change_date
) {
    public static TagBalanceResponse from(TagBalance balance) {
        return new TagBalanceResponse(balance.getTagBalanceId(), balance.getTagUid(),
                balance.getTagBalance(), balance.getLastChangeDate());
    }
}
