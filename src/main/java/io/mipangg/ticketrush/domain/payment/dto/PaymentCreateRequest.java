package io.mipangg.ticketrush.domain.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentCreateRequest(

        @NotNull
        @Positive
        Long userId,

        @NotNull
        @Positive
        Long reservationId,

        @NotBlank
        String paymentMethod
) {

}
