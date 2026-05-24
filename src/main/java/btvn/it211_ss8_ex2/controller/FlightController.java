package btvn.it211_ss8_ex2.controller;

import btvn.it211_ss8_ex2.BookTicketRequest;
import btvn.it211_ss8_ex2.entity.Ticket;
import btvn.it211_ss8_ex2.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final FlightService flightService;

    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(@Valid @RequestBody BookTicketRequest request) {
        Ticket bookedTicket = flightService.bookTicket(request.getFlightNumber(), request.getPassengerName());
        return ResponseEntity.ok(Map.of(
                "message", "Đặt vé thành công",
                "ticketId", bookedTicket.getId(),
                "passengerName", bookedTicket.getPassengerName()
        ));
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<String> cancelTicket(@PathVariable Long ticketId) {
        flightService.cancelTicket(ticketId);
        return ResponseEntity.ok("Hủy vé thành công");
    }
}

