package com.example.it211_session08_bai2.service;

import com.example.it211_session08_bai2.entity.*;
import com.example.it211_session08_bai2.repository.FlightRepository;
import com.example.it211_session08_bai2.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {
    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    @Transactional
    public Ticket bookTicket(String flightNumber, String passengerName) {
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new RuntimeException(
                        "Không tìm thấy chuyến bay: " + flightNumber));

        int updated = flightRepository.decrementSeat(flight.getId());
        if (updated == 0) {
            throw new RuntimeException(
                    "Chuyến bay " + flightNumber + " đã hết chỗ trống.");
        }

        Ticket ticket = new Ticket();
        ticket.setPassengerName(passengerName);
        ticket.setFlightId(flight.getId());
        ticket.setStatus("BOOKED");

        Ticket saved = ticketRepository.save(ticket);
        log.info("Đặt vé thành công: ticketId={}, passenger={}, flight={}",
                saved.getId(), passengerName, flightNumber);
        return saved;
    }

    @Transactional
    public void cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException(
                        "Không tìm thấy vé với ID: " + ticketId));

        if ("CANCELED".equals(ticket.getStatus())) {
            throw new RuntimeException("Vé ID=" + ticketId + " đã bị hủy trước đó.");
        }

        ticketRepository.updateStatus(ticketId, "CANCELED");
        log.info("Hủy vé thành công: ticketId={}", ticketId);
    }
}