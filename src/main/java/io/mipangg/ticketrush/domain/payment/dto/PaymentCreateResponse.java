package io.mipangg.ticketrush.domain.payment.dto;

import io.mipangg.ticketrush.domain.payment.entity.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentCreateResponse(

        @Schema(description = "결제 ID", example = "5001")
        Long id,

        @Schema(description = "결제 코드", example = "MOCK-20260921-000001")
        String transactionId,

        @Schema(description = "결제 금액", example = "300000")
        BigDecimal price,

        @Schema(description = "결제 상태", example = "SUCCESS")
        PaymentStatus status,

        @Schema(description = "결제 생성 시각", example = "2026-09-21T16:30:00")
        LocalDateTime createdAt
) {

}