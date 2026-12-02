package io.mipangg.ticketrush.domain.payment.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.mipangg.ticketrush.domain.payment.dto.PaymentCreateRequest;
import io.mipangg.ticketrush.domain.payment.dto.PaymentCreateResponse;
import io.mipangg.ticketrush.domain.payment.entity.PaymentStatus;
import io.mipangg.ticketrush.domain.payment.service.PaymentService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PaymentController.class)
class PaymentControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PaymentService paymentService;

    @Test
    @DisplayName("결제 생성 성공 테스트")
    void createReservationSuccessTest() throws Exception {

        PaymentCreateRequest req = new PaymentCreateRequest(1L, 1001L, "CARD");
        PaymentCreateResponse resp = new PaymentCreateResponse(
                5001L,
                "MOCK-20260921-000001",
                BigDecimal.valueOf(300000),
                PaymentStatus.SUCCESS,
                LocalDateTime.of(2026, 9, 21, 16, 30)
        );

        when(paymentService.savePayment(req)).thenReturn(resp);

        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5001L))
                .andExpect(jsonPath("$.transactionId").value("MOCK-20260921-000001"))
                .andExpect(jsonPath("$.price").value(300000))
                .andExpect(jsonPath("$.status").value(PaymentStatus.SUCCESS.toString()))
                .andDo(print());

        verify(paymentService).savePayment(req);

    }

}