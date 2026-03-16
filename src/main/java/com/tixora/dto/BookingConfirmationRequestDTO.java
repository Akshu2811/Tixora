package com.tixora.dto;

import java.util.List;

import org.eclipse.jdt.annotation.NonNull;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/*
* Data Transfer Object for booking confirmation requests.
*/
public class BookingConfirmationRequestDTO {
    @NotNull(message = "Show ID cannot be null")
    private Integer showId;

    @NotNull(message = "User ID cannot be null")
    private Integer userId;

    @NotEmpty(message = "Seat IDs cannot be empty")
    private List<@NonNull Integer> seatIds;

    // Getters and setters
    public Integer getShowId() {
        return showId;
    }

    public void setShowId(Integer showId) {
        this.showId = showId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public List<@NonNull Integer> getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(List<@NonNull Integer> seatIds) {
        this.seatIds = seatIds;
    }
}
