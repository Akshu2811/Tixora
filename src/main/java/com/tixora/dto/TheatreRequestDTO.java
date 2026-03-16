package com.tixora.dto;

import jakarta.validation.constraints.NotBlank;

public class TheatreRequestDTO {

    @NotBlank(message = "Name is mandatory")
    private String name;

    @NotBlank(message = "City is mandatory")
    private String city;

    public TheatreRequestDTO() {
    }

    public TheatreRequestDTO(String name, String city) {
        this.name = name;
        this.city = city;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
