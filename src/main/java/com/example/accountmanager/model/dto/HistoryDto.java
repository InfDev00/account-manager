package com.example.accountmanager.model.dto;

import java.time.LocalDateTime;

public record HistoryDto(long id,
                         long accountId,
                         long amount,
                         String memo,
                         LocalDateTime createdAt) {
}
