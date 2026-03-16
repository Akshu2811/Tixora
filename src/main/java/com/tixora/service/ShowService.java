package com.tixora.service;

import com.tixora.dto.ShowRequestDTO;
import com.tixora.dto.ShowResponseDTO;
import com.tixora.dto.ShowRequestDTO;
import com.tixora.dto.ShowResponseDTO;
import com.tixora.exception.MovieNotFoundException;
import com.tixora.exception.ScreenNotFoundException;
import com.tixora.exception.ShowNotFoundException;
import com.tixora.model.Movie;
import com.tixora.model.Screen;
import com.tixora.model.Seat;
import com.tixora.model.Show;
import com.tixora.model.ShowSeat;
import com.tixora.model.ShowSeatStatus;
import com.tixora.repository.MovieRepository;
import com.tixora.repository.ScreenRepository;
import com.tixora.repository.SeatRepository;
import com.tixora.repository.ShowRepository;
import com.tixora.repository.ShowSeatRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ShowService {
    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final ShowSeatRepository showSeatRepository;
    private final SeatRepository seatRepository;

    public ShowService(ShowRepository showRepository, MovieRepository movieRepository, ScreenRepository screenRepository, ShowSeatRepository showSeatRepository, SeatRepository seatRepository) {
        this.showRepository = showRepository;
        this.movieRepository = movieRepository;
        this.screenRepository = screenRepository;
        this.showSeatRepository = showSeatRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public ShowResponseDTO addShow(ShowRequestDTO showRequestDTO) {
        Movie movie = movieRepository.findById(showRequestDTO.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + showRequestDTO.getMovieId()));
        Screen screen = screenRepository.findById(showRequestDTO.getScreenId())
                .orElseThrow(() -> new ScreenNotFoundException("Screen not found with id: " + showRequestDTO.getScreenId()));
        Show show = new Show(movie, screen, showRequestDTO.getPricePerSeat(), showRequestDTO.getStartTime());
        Show savedShow = showRepository.save(show);

        List<Seat> seats = seatRepository.findByScreenId(screen.getId());
        for (Seat seat : seats) {
            ShowSeat showSeat = new ShowSeat(null, savedShow, seat, ShowSeatStatus.AVAILABLE, null, null, showRequestDTO.getPricePerSeat());
            showSeatRepository.save(showSeat);
        }

        return toShowResponseDTO(savedShow);
    }

    public List<ShowResponseDTO> getAllShows() {
        return showRepository.findAll().stream()
                .map(this::toShowResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ShowResponseDTO> findShowsByMovieId(Long movieId) {
        if (!movieRepository.existsById(movieId)) {
            throw new MovieNotFoundException("Movie with id " + movieId + " not found");
        }
        return showRepository.findByMovieId(movieId).stream()
                .map(this::toShowResponseDTO)
                .collect(Collectors.toList());
    }

    public ShowResponseDTO getShowById(Long id) throws ShowNotFoundException {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ShowNotFoundException("Show not found with id: " + id));
        return toShowResponseDTO(show);
    }

    @Transactional
    public ShowResponseDTO updateShow(Long id, ShowRequestDTO showRequestDTO) throws ShowNotFoundException {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ShowNotFoundException("Show not found with id: " + id));
        Movie movie = movieRepository.findById(showRequestDTO.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id: " + showRequestDTO.getMovieId()));
        Screen screen = screenRepository.findById(showRequestDTO.getScreenId())
                .orElseThrow(() -> new ScreenNotFoundException("Screen not found with id: " + showRequestDTO.getScreenId()));
        show.setMovie(movie);
        show.setScreen(screen);
        show.setPricePerSeat(showRequestDTO.getPricePerSeat());
        show.setStartTime(showRequestDTO.getStartTime());
        Show updatedShow = showRepository.save(show);
        return toShowResponseDTO(updatedShow);
    }

    @Transactional
    public void deleteShow(Long id) throws ShowNotFoundException {
        if (!showRepository.existsById(id)) {
            throw new ShowNotFoundException("Show not found with id: " + id);
        }
        showRepository.deleteById(id);
    }

    private ShowResponseDTO toShowResponseDTO(Show show) {
        ShowResponseDTO dto = new ShowResponseDTO();
        dto.setId(show.getId());
        dto.setMovieId(show.getMovie().getId());
        dto.setMovieTitle(show.getMovie().getTitle());
        dto.setScreenId(show.getScreen().getId());
        dto.setTheatreName(show.getScreen().getTheatre().getName());
        dto.setPricePerSeat(show.getPricePerSeat());
        dto.setStartTime(show.getStartTime());
        return dto;
    }
}
