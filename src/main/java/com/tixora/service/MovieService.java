package com.tixora.service;

import com.tixora.dto.MovieRequestDTO;
import com.tixora.dto.MovieResponseDTO;
import com.tixora.exception.MovieNotFoundException;
import com.tixora.model.Movie;
import com.tixora.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {
    @Autowired
    private MovieRepository movieRepository;

    public MovieResponseDTO addMovie(MovieRequestDTO movieRequestDTO) {
        Movie movie = new Movie();
        movie.setTitle(movieRequestDTO.getTitle());
        movie.setDescription(movieRequestDTO.getDescription());
        movie.setDuration(movieRequestDTO.getDuration());
        movie.setReleaseDate(movieRequestDTO.getReleaseDate());
        Movie savedMovie = movieRepository.save(movie);
        return toMovieResponseDTO(savedMovie);
    }

    public List<MovieResponseDTO> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::toMovieResponseDTO)
                .collect(Collectors.toList());
    }

    public MovieResponseDTO getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + id));
        return toMovieResponseDTO(movie);
    }

    public MovieResponseDTO updateMovie(Long id, MovieRequestDTO movieRequestDTO) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + id));
        movie.setTitle(movieRequestDTO.getTitle());
        movie.setDescription(movieRequestDTO.getDescription());
        movie.setDuration(movieRequestDTO.getDuration());
        movie.setReleaseDate(movieRequestDTO.getReleaseDate());
        Movie updatedMovie = movieRepository.save(movie);
        return toMovieResponseDTO(updatedMovie);
    }

    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new MovieNotFoundException("Movie not found with id: " + id);
        }
        movieRepository.deleteById(id);
    }

    public List<MovieResponseDTO> searchMoviesByTitle(String title) {
        List<Movie> movies = movieRepository.findByTitleContainingIgnoreCase(title);
        return movies.stream()
                .map(this::toMovieResponseDTO)
                .collect(Collectors.toList());
    }

    private MovieResponseDTO toMovieResponseDTO(Movie movie) {
        return new MovieResponseDTO(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getDuration(),
                movie.getReleaseDate()
        );
    }
}
