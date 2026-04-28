package com.examplanner.service;

import com.examplanner.dto.CreateHallRequest;
import com.examplanner.dto.HallResponse;
import com.examplanner.entity.ExamHall;
import com.examplanner.exception.BadRequestException;
import com.examplanner.exception.NotFoundException;
import com.examplanner.repository.ExamHallRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class HallService {

    private final ExamHallRepository examHallRepository;

    @Transactional
    public HallResponse createHall(CreateHallRequest request) {
        if (examHallRepository.existsByCode(request.code())) {
            throw new BadRequestException("Hall code already exists");
        }
        if ((long) request.rowsCount() * request.columnsCount() < request.capacity()) {
            throw new BadRequestException("Hall rows x columns must be at least equal to capacity");
        }
        ExamHall hall = examHallRepository.save(ExamHall.builder()
                .code(request.code())
                .name(request.name())
                .capacity(request.capacity())
                .rowsCount(request.rowsCount())
                .columnsCount(request.columnsCount())
                .active(true)
                .build());
        log.info("Created hall {}", hall.getCode());
        return DtoMapper.toHallResponse(hall);
    }

    public List<HallResponse> getHalls() {
        return examHallRepository.findAll().stream().map(DtoMapper::toHallResponse).toList();
    }

    @Transactional
    public void deleteHall(Long hallId) {
        ExamHall hall = examHallRepository.findById(hallId).orElseThrow(() -> new NotFoundException("Hall not found"));
        examHallRepository.delete(hall);
        log.info("Deleted hall {}", hall.getCode());
    }
}
