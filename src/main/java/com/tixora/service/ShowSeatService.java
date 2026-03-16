package com.tixora.service;

import com.tixora.dto.SeatDTO;
import com.tixora.model.ShowSeat;
import com.tixora.repository.ShowSeatRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ShowSeatService {
    private final ShowSeatRepository showSeatRepository;

    public ShowSeatService(ShowSeatRepository showSeatRepository) {
        this.showSeatRepository = showSeatRepository;
    }

    public List<SeatDTO> getSeatsByShowId(Long showId) {
        List<ShowSeat> showSeats = showSeatRepository.findByShowId(showId);
        return showSeats.stream()
                .map(this::toSeatDTO)
                .collect(Collectors.toList());
    }

    private SeatDTO toSeatDTO(ShowSeat showSeat) {
        SeatDTO seatDTO = new SeatDTO();
        seatDTO.setId(showSeat.getSeat().getId());
        seatDTO.setSeatNumber(showSeat.getSeat().getSeatNumber());
        seatDTO.setSeatType(showSeat.getSeat().getSeatType());
        seatDTO.setPrice(BigDecimal.valueOf(showSeat.getPrice()));
        seatDTO.setStatus(showSeat.getStatus());
        return seatDTO;
    }
}
