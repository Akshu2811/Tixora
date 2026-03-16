package com.tixora.dto;

import com.tixora.model.SeatType;
import com.tixora.model.ShowSeatStatus;
import java.math.BigDecimal;

public class SeatDTO {
    private Long id;
    private String seatNumber;
    private SeatType seatType;
    private BigDecimal price;
    private ShowSeatStatus status;

    public SeatDTO() {
    }

    public SeatDTO(Long id, String seatNumber, SeatType seatType, BigDecimal price, ShowSeatStatus status) {
        this.id = id;
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.price = price;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public SeatType getSeatType() {
        return seatType;
    }

    public void setSeatType(SeatType seatType) {
        this.seatType = seatType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public ShowSeatStatus getStatus() {
        return status;
    }

    public void setStatus(ShowSeatStatus status) {
        this.status = status;
    }
}
