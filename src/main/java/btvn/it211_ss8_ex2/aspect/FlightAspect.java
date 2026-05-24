package btvn.it211_ss8_ex2.aspect;

import btvn.it211_ss8_ex2.entity.ErrorLog;
import btvn.it211_ss8_ex2.repository.ErrorLogRepository;
import btvn.it211_ss8_ex2.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class FlightAspect {

    private final TicketRepository ticketRepository;
    private final ErrorLogRepository errorLogRepository;

    // 1. Data Sanitization (@Around) - Chuẩn hóa tên hành khách
    @Around("execution(* btvn.it211_ss8_ex2.service.FlightService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();

        // Lấy danh sách tham số. Theo thiết kế hàm bookTicket(String flightNumber, String passengerName)
        // passengerName nằm ở vị trí index = 1.
        if (args.length > 1 && args[1] instanceof String) {
            String originalName = (String) args[1];

            // Cắt khoảng trắng và viết hoa toàn bộ
            String sanitizedName = originalName.trim().toUpperCase();
            args[1] = sanitizedName;

            log.info("AOP Sanitizer: Đã chuyển '{}' thành '{}'", originalName, sanitizedName);
        }

        // Chạy hàm gốc với mảng tham số MỚI (chứng minh sự thay đổi)
        return joinPoint.proceed(args);
    }

    // 2. Business Rule Enforcement (@Before) - Chặn hủy vé sát giờ bay
    @Before("execution(* btvn.it211_ss8_ex2.service.FlightService.cancelTicket(..)) && args(ticketId)")
    public void enforceCancellationPolicy(Long ticketId) {
        LocalDateTime threshold24h = LocalDateTime.now().plusHours(24);

        // Gọi thẳng Database để check, không kéo Entity lên RAM
        boolean isTooCloseToDeparture = ticketRepository.isDepartureWithinTimeframe(ticketId, threshold24h);

        if (isTooCloseToDeparture) {
            throw new RuntimeException("Lỗi chính sách: Không thể hủy vé do thời gian đến lúc khởi hành ít hơn 24 giờ!");
        }
    }

    // 3. Failure Logging (@AfterThrowing) - Ghi Log tự động khi có lỗi
    @AfterThrowing(pointcut = "execution(* btvn.it211_ss8_ex2.service.FlightService.*(..))", throwing = "ex")
    public void logServiceErrors(JoinPoint joinPoint, Throwable ex) {
        ErrorLog errorLog = new ErrorLog();
        errorLog.setTimestamp(LocalDateTime.now());
        errorLog.setMethodName(joinPoint.getSignature().getName());
        errorLog.setExceptionMessage(ex.getMessage());

        errorLogRepository.save(errorLog);
        log.error("AOP Error Logger: Đã lưu lỗi từ hàm {} - Message: {}", errorLog.getMethodName(), ex.getMessage());
    }
}
