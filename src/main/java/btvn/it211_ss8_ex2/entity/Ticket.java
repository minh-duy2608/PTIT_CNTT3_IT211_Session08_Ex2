package btvn.it211_ss8_ex2.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tickets")
@Data
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String passengerName;

    // Lưu thẳng Flight ID hoặc dùng @ManyToOne tùy kiến trúc, ở đây dùng quan hệ ID để tối giản
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id")
    private Flight flight;

    private String status; // BOOKED, CANCELED
}
