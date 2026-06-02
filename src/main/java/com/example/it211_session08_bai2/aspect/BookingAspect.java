package com.example.it211_session08_bai2.aspect;

import com.example.it211_session08_bai2.entity.*;
import com.example.it211_session08_bai2.repository.ErrorLogRepository;
import com.example.it211_session08_bai2.repository.FlightRepository;
import com.example.it211_session08_bai2.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class BookingAspect {

    private final ErrorLogRepository errorLogRepository;
    private final TicketRepository ticketRepository;
    private final FlightRepository flightRepository;

    @Around("execution(* com.example.it211_session08_bai2.service.TicketService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();

        if (args.length >= 2 && args[1] instanceof String rawName) {
            String sanitized = rawName.trim().toUpperCase();

            log.info("Data Sanitization: passengerName '{}' -> '{}'", rawName, sanitized);
            args[1] = sanitized;
        }

        return joinPoint.proceed(args);
    }

    @Before("execution(* com.example.it211_session08_bai2.service.TicketService.cancelTicket(..)) && args(ticketId)")
    public void enforce24hCancellationRule(Long ticketId) {
        log.info("Business Rule check: kiểm tra quy tắc 24h cho ticketId={}", ticketId);

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException(
                        "Không tìm thấy vé với ID: " + ticketId));

        Long hoursLeft = flightRepository.hoursUntilDeparture(ticket.getFlightId())
                .orElseThrow(() -> new RuntimeException(
                        "Không tìm thấy chuyến bay liên kết với vé ID: " + ticketId));

        log.info("Còn {} giờ đến giờ bay cho ticketId={}", hoursLeft, ticketId);

        if (hoursLeft < 24) {
            throw new RuntimeException(
                    "Không thể hủy vé. Chuyến bay khởi hành trong " + hoursLeft +
                            " giờ nữa. Quy định: phải hủy trước ít nhất 24 giờ."
            );
        }

        log.info("Business Rule PASSED: ticketId={} được phép hủy (còn {} giờ)", ticketId, hoursLeft);
    }

    @AfterThrowing(
            pointcut = "execution(* com.example.it211_session08_bai2.service.TicketService.*(..))",
            throwing = "ex"
    )
    public void logFailureToDatabase(JoinPoint joinPoint, Exception ex) {
        String methodName = joinPoint.getSignature().toShortString();

        log.error("Failure Logging Aspect bắt được lỗi tại {}: {}", methodName, ex.getMessage());

        try {
            ErrorLog errorLog = new ErrorLog();
            errorLog.setTimestamp(LocalDateTime.now());
            errorLog.setMethodName(methodName);
            errorLog.setExceptionMessage(ex.getMessage());

            errorLogRepository.save(errorLog);
            log.info("ErrorLog đã lưu vào DB: method={}", methodName);
        } catch (Exception dbEx) {
            log.error("Không thể lưu ErrorLog vào DB: {}", dbEx.getMessage());
        }
    }
}
