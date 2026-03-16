package com.tixora.service;

import com.tixora.dto.TheatreRequestDTO;
import com.tixora.dto.TheatreResponseDTO;
import com.tixora.exception.TheatreNotFoundException;
import com.tixora.model.Theatre;
import com.tixora.repository.TheatreRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TheatreService {

    private final TheatreRepository theatreRepository;

    public TheatreService(TheatreRepository theatreRepository) {
        this.theatreRepository = theatreRepository;
    }

    public List<TheatreResponseDTO> findAll() {
        return theatreRepository.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    public TheatreResponseDTO findById(Long id) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new TheatreNotFoundException("Theatre not found with id: " + id));
        return convertToResponseDTO(theatre);
    }

    public TheatreResponseDTO save(TheatreRequestDTO theatreRequestDTO) {
        Theatre theatre = new Theatre(theatreRequestDTO.getName(), theatreRequestDTO.getCity());
        theatre = theatreRepository.save(theatre);
        return convertToResponseDTO(theatre);
    }

    public TheatreResponseDTO update(Long id, TheatreRequestDTO theatreRequestDTO) {
        Theatre theatre = theatreRepository.findById(id)
                .orElseThrow(() -> new TheatreNotFoundException("Theatre not found with id: " + id));
        theatre.setName(theatreRequestDTO.getName());
        theatre.setCity(theatreRequestDTO.getCity());
        theatre = theatreRepository.save(theatre);
        return convertToResponseDTO(theatre);
    }

    public void deleteById(Long id) {
        if (!theatreRepository.existsById(id)) {
            throw new TheatreNotFoundException("Theatre not found with id: " + id);
        }
        theatreRepository.deleteById(id);
    }

    private TheatreResponseDTO convertToResponseDTO(Theatre theatre) {
        return new TheatreResponseDTO(theatre.getId(), theatre.getName(), theatre.getCity());
    }
}
