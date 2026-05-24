package btvn.it211_ss8_ex2.repository;

import btvn.it211_ss8_ex2.entity.ErrorLog;
import btvn.it211_ss8_ex2.entity.Flight;
import btvn.it211_ss8_ex2.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // JPQL kiểm tra xem vé này có thuộc chuyến bay sắp khởi hành trong khoảng thời gian threshold không.
    // Trả về true nếu departureTime < thời điểm hiện tại + 24h.
    @Query("SELECT CASE WHEN (f.departureTime < :threshold) THEN true ELSE false END " +
            "FROM Ticket t JOIN t.flight f WHERE t.id = :ticketId")
    boolean isDepartureWithinTimeframe(@Param("ticketId") Long ticketId,
                                       @Param("threshold") LocalDateTime threshold);
}

