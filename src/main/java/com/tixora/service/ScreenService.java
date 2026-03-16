package com.tixora.service;

import com.tixora.dto.ScreenRequestDTO;
import com.tixora.dto.ScreenResponseDTO;
import com.tixora.dto.SeatDTO;
import com.tixora.exception.ScreenNotFoundException;
import com.tixora.exception.SeatAlreadyExistsException;
import com.tixora.exception.TheatreNotFoundException;
import com.tixora.model.Screen;
import com.tixora.model.Seat;
import com.tixora.model.Theatre;
import com.tixora.repository.ScreenRepository;
import com.tixora.repository.SeatRepository;
import com.tixora.repository.TheatreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final TheatreRepository theatreRepository;
    private final SeatRepository seatRepository;

    public ScreenService(ScreenRepository screenRepository, TheatreRepository theatreRepository, SeatRepository seatRepository) {
        this.screenRepository = screenRepository;
        this.theatreRepository = theatreRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public ScreenResponseDTO createScreen(ScreenRequestDTO screenRequestDTO) {
        Theatre theatre = theatreRepository.findById(screenRequestDTO.getTheatreId())
                .orElseThrow(() -> new TheatreNotFoundException("Theatre not found with id: " + screenRequestDTO.getTheatreId()));
        Screen screen = new Screen();
        screen.setName(screenRequestDTO.getName());
        screen.setTheatre(theatre);
        Screen savedScreen = screenRepository.save(screen);
        return toScreenResponseDTO(savedScreen);
    }

    @Transactional(readOnly = true)
    public List<ScreenResponseDTO> findAllScreens() {
        return screenRepository.findAll().stream()
                .map(this::toScreenResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ScreenResponseDTO findScreenById(Long id) {
        return screenRepository.findById(id)
                .map(this::toScreenResponseDTO)
                .orElseThrow(() -> new ScreenNotFoundException("Screen not found with id: " + id));
    }

    @Transactional
    public ScreenResponseDTO updateScreen(Long id, ScreenRequestDTO screenRequestDTO) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new ScreenNotFoundException("Screen not found with id: " + id));
        Theatre theatre = theatreRepository.findById(screenRequestDTO.getTheatreId())
                .orElseThrow(() -> new TheatreNotFoundException("Theatre not found with id: " + screenRequestDTO.getTheatreId()));
        screen.setName(screenRequestDTO.getName());
        screen.setTheatre(theatre);
        Screen updatedScreen = screenRepository.save(screen);
        return toScreenResponseDTO(updatedScreen);
    }

    @Transactional
    public void deleteScreen(Long id) {
        if (!screenRepository.existsById(id)) {
            throw new ScreenNotFoundException("Screen not found with id: " + id);
        }
        screenRepository.deleteById(id);
    }

    private ScreenResponseDTO toScreenResponseDTO(Screen screen) {
        return new ScreenResponseDTO(
                screen.getId(),
                screen.getName(),
                screen.getTheatre().getId()
        );
    }

    @Transactional
    public void addSeats(Long screenId, List<SeatDTO> seats) {
        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ScreenNotFoundException("Screen not found with id: " + screenId));

        Set<String> existingSeatNumbers = seatRepository.findSeatNumbersByScreenId(screenId);

        for (SeatDTO seatDTO : seats) {
            if (existingSeatNumbers.contains(seatDTO.getSeatNumber())) {
                throw new SeatAlreadyExistsException("Seat " + seatDTO.getSeatNumber() + " already exists in screen " + screenId);
            }

            Seat seat = new Seat();
            seat.setSeatNumber(seatDTO.getSeatNumber());
            seat.setSeatType(seatDTO.getSeatType());
            seat.setScreen(screen);
            seatRepository.save(seat);
        }
    }
}
