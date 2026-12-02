package io.mipangg.ticketrush.domain.payment.service;

import static io.mipangg.ticketrush.util.TestUtil.genConcert;
import static io.mipangg.ticketrush.util.TestUtil.genSeats;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.mipangg.ticketrush.domain.payment.dto.PaymentCreateRequest;
import io.mipangg.ticketrush.domain.payment.dto.PaymentCreateResponse;
import io.mipangg.ticketrush.domain.payment.entity.Payment;
import io.mipangg.ticketrush.domain.payment.repository.PaymentRepository;
import io.mipangg.ticketrush.domain.reservation.entity.Reservation;
import io.mipangg.ticketrush.domain.reservation.entity.ReservationSeat;
import io.mipangg.ticketrush.domain.reservation.repository.ReservationRepository;
import io.mipangg.ticketrush.domain.reservation.repository.ReservationSeatRepository;
import io.mipangg.ticketrush.domain.seat.entity.Seat;
import io.mipangg.ticketrush.domain.user.entity.User;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTests {

    @InjectMocks
    private PaymentService paymentService;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ReservationSeatRepository reservationSeatRepository;

    @Test
    @DisplayName("결제를 생성할 수 있다")
    void savePaymentSuccessTest() {

        PaymentCreateRequest req = new PaymentCreateRequest(1L, 1001L, "CARD");

        User user = User.builder()
                .email("user1@example.com")
                .build();

        ReflectionTestUtils.setField(user, "id", 1L);

        Reservation reservation = Reservation.builder()
                .concert(genConcert())
                .user(user)
                .build();

        List<Seat> seats = genSeats();

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<ReservationSeat> reservationSeats = new ArrayList<>();
        for (Seat seat : seats) {
            reservationSeats.add(
                    ReservationSeat.builder()
                            .reservation(reservation)
                            .seat(seat)
                            .build()
            );

            totalPrice = totalPrice.add(seat.getSeatGrade().getPrice());
        }

        Payment payment = Payment.builder()
                .price(totalPrice)
                .reservation(reservation)
                .build();

        when(reservationRepository.findById(anyLong())).thenReturn(Optional.of(reservation));
        when(reservationSeatRepository.findByReservationId(anyLong())).thenReturn(reservationSeats);
        when(paymentRepository.existsByTransactionId(anyString())).thenReturn(false);
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        PaymentCreateResponse resp = paymentService.savePayment(req);

        assertThat(resp.price()).isEqualTo(totalPrice);
        assertThat(resp.status().toString()).hasToString("PENDING");

        verify(paymentRepository).save(any(Payment.class));

    }

}