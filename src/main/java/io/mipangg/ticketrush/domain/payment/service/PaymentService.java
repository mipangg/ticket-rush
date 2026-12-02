package io.mipangg.ticketrush.domain.payment.service;

import io.mipangg.ticketrush.domain.payment.dto.PaymentCreateRequest;
import io.mipangg.ticketrush.domain.payment.dto.PaymentCreateResponse;
import io.mipangg.ticketrush.domain.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional
    public PaymentCreateResponse savePayment(PaymentCreateRequest req) {
        return null;
    }

}
