package com.tixora.dto;

import java.time.LocalDate;

public class MovieResponseDTO {
    private Long id;
    private String title;
    private String description;
    private int duration;
    private LocalDate releaseDate;

    public MovieResponseDTO() {
    }

    public MovieResponseDTO(Long id, String title, String description, int duration, LocalDate releaseDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.duration = duration;
        this.releaseDate = releaseDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }
}
