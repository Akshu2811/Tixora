package com.tixora.dto;

public class ScreenRequestDTO {
    private String name;
    private Long theatreId;

    public ScreenRequestDTO() {
    }

    public ScreenRequestDTO(String name, Long theatreId) {
        this.name = name;
        this.theatreId = theatreId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getTheatreId() {
        return theatreId;
    }

    public void setTheatreId(Long theatreId) {
        this.theatreId = theatreId;
    }
}
