package com.tixora.dto;

public class ScreenResponseDTO {
    private Long id;
    private String name;
    private Long theatreId;

    public ScreenResponseDTO() {
    }

    public ScreenResponseDTO(Long id, String name, Long theatreId) {
        this.id = id;
        this.name = name;
        this.theatreId = theatreId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
