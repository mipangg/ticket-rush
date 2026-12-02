package io.mipangg.ticketrush.domain.payment.service;

import io.mipangg.ticketrush.domain.payment.dto.PaymentCreateRequest;
import io.mipangg.ticketrush.domain.payment.dto.PaymentCreateResponse;
import io.mipangg.ticketrush.domain.payment.dto.PaymentMockResultRequest;
import io.mipangg.ticketrush.domain.payment.entity.Payment;
import io.mipangg.ticketrush.domain.payment.entity.PaymentResult;
import io.mipangg.ticketrush.domain.payment.entity.PaymentStatus;
import io.mipangg.ticketrush.domain.payment.repository.PaymentRepository;
import io.mipangg.ticketrush.domain.reservation.entity.Reservation;
import io.mipangg.ticketrush.domain.reservation.entity.ReservationSeat;
import io.mipangg.ticketrush.domain.reservation.entity.ReservationStatus;
import io.mipangg.ticketrush.domain.reservation.repository.ReservationRepository;
import io.mipangg.ticketrush.domain.reservation.repository.ReservationSeatRepository;
import io.mipangg.ticketrush.domain.seat.entity.Seat;
import io.mipangg.ticketrush.global.exception.CustomLogicException;
import io.mipangg.ticketrush.global.exception.ErrorCode;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationSeatRepository reservationSeatRepository;

    @Transactional
    public PaymentCreateResponse savePayment(PaymentCreateRequest req) {

        // 예약 정보 조회
        Reservation reservation = reservationRepository.findById(req.reservationId())
                .orElseThrow(() -> new CustomLogicException(
                        ErrorCode.NOT_FOUND, "예약 데이터를 찾을 수 없습니다."
                ));

        // 사용자 정보 검증
        if (!reservation.getUser().getId().equals(req.userId())) {
            throw new CustomLogicException(ErrorCode.BAD_REQUEST, "잘못된 사용자입니다.");
        }

        // 예약 상태 확인
        if (!reservation.getStatus().equals(ReservationStatus.PENDING)) {
            throw new CustomLogicException(
                    ErrorCode.BAD_REQUEST, "잘못된 예약에 대한 결제 요청입니다."
            );
        }

        // 결제 금액 계산
        List<ReservationSeat> reservationSeats =
                reservationSeatRepository.findByReservationId(req.reservationId());

        Set<Seat> seats = new HashSet<>();

        for (ReservationSeat reservationSeat : reservationSeats) {
            seats.add(reservationSeat.getSeat());
        }

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (Seat seat : seats) {
            totalPrice = totalPrice.add(seat.getSeatGrade().getPrice());
        }

        // Payment 생성
        String transactionId = UUID.randomUUID().toString();

        if (paymentRepository.existsByTransactionId(transactionId)) {
            throw new CustomLogicException(ErrorCode.CONFLICT, "이미 존재하는 결제 데이터입니다.");
        }

        Payment savedPayment = paymentRepository.save(
                Payment.builder()
                        .transactionId(transactionId)
                        .price(totalPrice)
                        .reservation(reservation)
                        .build()
        );

        return new PaymentCreateResponse(
                savedPayment.getId(),
                transactionId,
                totalPrice,
                savedPayment.getStatus(),
                savedPayment.getCreatedAt()
        );
    }

    @Transactional
    public void processMockPaymentResult(long paymentId, PaymentMockResultRequest req) {

        // 결제 정보 조회
        Payment targetPayment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new CustomLogicException(
                        ErrorCode.NOT_FOUND,
                        "결제 데이터를 찾을 수 없습니다."
                ));

        // 결제 상태 확인
        if (targetPayment.getStatus() != PaymentStatus.PENDING) {
            throw new CustomLogicException(ErrorCode.BAD_REQUEST, "잘못된 결제에 대한 요청입니다.");
        }

        // 결제 및 예약 상태 변경
        switch (req.result()) {
            case SUCCESS:
                targetPayment.markAsSuccess();
                targetPayment.getReservation().markAsConfirmed();
                break;
            case FAILED:
                targetPayment.markAsFailed();
                break;
            default:
                break;
        }

    }
}
