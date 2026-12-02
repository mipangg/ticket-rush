package io.mipangg.ticketrush.domain.payment.controller;

import io.mipangg.ticketrush.domain.payment.dto.PaymentCreateRequest;
import io.mipangg.ticketrush.domain.payment.dto.PaymentCreateResponse;
import io.mipangg.ticketrush.domain.payment.dto.PaymentMockResultRequest;
import io.mipangg.ticketrush.domain.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(
            summary = "결제 생성",
            description = "정보를 입력하여 결제를 생성합니다."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "결제 생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 사용자를 포함한 결제"),
            @ApiResponse(responseCode = "400", description = "잘못된 예약에 대한 결제"),
            @ApiResponse(responseCode = "404", description = "존재하지 않는 예약"),
            @ApiResponse(responseCode = "409", description = "이미 존재하는 결제")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentCreateResponse createPayment(
            @Valid @RequestBody PaymentCreateRequest req
    ) {
        return paymentService.savePayment(req);
    }

    @PatchMapping("/{paymentId}/mock-result")
    @ResponseStatus(HttpStatus.OK)
    public void mockPaymentResult(
            @PathVariable long paymentId,
            @RequestBody @Valid PaymentMockResultRequest req
    ) {
        paymentService.processMockPaymentResult(paymentId, req);
    }

}
