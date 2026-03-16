package com.tixora.dto;

import java.util.List;

public class SeatLockResponseDTO {
    private boolean success;
    private String message;
    private List<Long> lockedSeatIds;

    public SeatLockResponseDTO(boolean success, String message, List<Long> lockedSeatIds) {
        this.success = success;
        this.message = message;
        this.lockedSeatIds = lockedSeatIds;
    }

    public SeatLockResponseDTO(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Long> getLockedSeatIds() {
        return lockedSeatIds;
    }

    public void setLockedSeatIds(List<Long> lockedSeatIds) {
        this.lockedSeatIds = lockedSeatIds;
    }
}
