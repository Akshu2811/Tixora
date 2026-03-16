package com.tixora.dto;

import com.tixora.model.BookingStatus;
import java.time.LocalDateTime;
import java.util.List;

public class BookingResponseDTO {
    private Long bookingId;
    private Long userId;
    private Long showId;
    private String showTitle;
    private LocalDateTime startTime;
    private String screenName;
    private List<BookingSeatDTO> seats;
    private Double totalAmount;
    private BookingStatus bookingStatus;

    // Getters and Setters
    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getShowId() {
        return showId;
    }

    public void setShowId(Long showId) {
        this.showId = showId;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(BookingStatus bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public String getShowTitle() {
        return showTitle;
    }

    public void setShowTitle(String showTitle) {
        this.showTitle = showTitle;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public String getScreenName() {
        return screenName;
    }

    public void setScreenName(String screenName) {
        this.screenName = screenName;
    }

    public List<BookingSeatDTO> getSeats() {
        return seats;
    }

    public void setSeats(List<BookingSeatDTO> seats) {
        this.seats = seats;
    }
}
