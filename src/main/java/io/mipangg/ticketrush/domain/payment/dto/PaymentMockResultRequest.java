package io.mipangg.ticketrush.domain.payment.dto;

import io.mipangg.ticketrush.domain.payment.entity.PaymentResult;
import jakarta.validation.constraints.NotNull;

public record PaymentMockResultRequest(

        @NotNull
        PaymentResult result
) {

}
