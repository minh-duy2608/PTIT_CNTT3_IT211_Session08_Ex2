package btvn.it211_ss8_ex2.service;

import btvn.it211_ss8_ex2.entity.Flight;
import btvn.it211_ss8_ex2.entity.Ticket;
import btvn.it211_ss8_ex2.repository.FlightRepository;
import btvn.it211_ss8_ex2.repository.TicketRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    @Transactional
    public Ticket bookTicket(String flightNumber, String passengerName) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyến bay: " + flightNumber));

        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("Chuyến bay đã hết chỗ!");
        }

        // Giảm số ghế trống
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        // Tạo vé mới
        Ticket ticket = new Ticket();
        ticket.setFlight(flight);
        ticket.setPassengerName(passengerName);
        ticket.setStatus("BOOKED");

        return ticketRepository.save(ticket);
    }

    @Transactional
    public void cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã vé: " + ticketId));

        if ("CANCELED".equals(ticket.getStatus())) {
            throw new RuntimeException("Vé này đã được hủy trước đó!");
        }

        // Đổi trạng thái vé
        ticket.setStatus("CANCELED");

        // Hoàn lại 1 ghế trống cho chuyến bay
        Flight flight = ticket.getFlight();
        flight.setAvailableSeats(flight.getAvailableSeats() + 1);

        ticketRepository.save(ticket);
        flightRepository.save(flight);
    }
}
