package com.example.it211_session08_bai2.controller;

import com.example.it211_session08_bai2.dto.BookingRequest;
import com.example.it211_session08_bai2.entity.Ticket;
import com.example.it211_session08_bai2.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {
    private final TicketService ticketService;

    @PostMapping("/book")
    public ResponseEntity<Ticket> bookTicket(@Valid @RequestBody BookingRequest request) {
        Ticket ticket = ticketService.bookTicket(
                request.getFlightNumber(),
                request.getPassengerName()
        );
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<Map<String, String>> cancelTicket(@PathVariable Long ticketId) {
        ticketService.cancelTicket(ticketId);
        return ResponseEntity.ok(Map.of("message", "Hủy vé thành công"));
    }
}