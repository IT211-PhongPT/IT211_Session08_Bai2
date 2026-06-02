package com.example.it211_session08_bai2.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingRequest {

    @NotBlank(message = "Số hiệu chuyến bay không được để trống")
    private String flightNumber;
    @NotBlank(message = "Tên hành khách không được để trống")
    private String passengerName;
}
