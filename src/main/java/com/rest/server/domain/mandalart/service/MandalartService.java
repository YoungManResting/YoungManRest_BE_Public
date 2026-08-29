package com.rest.server.domain.mandalart.service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rest.server.domain.mandalart.dto.request.MandalartCellRequest;
import com.rest.server.domain.mandalart.dto.response.MandalartCellResponse;
import com.rest.server.domain.mandalart.dto.response.MandalartResponse;
import com.rest.server.domain.mandalart.entity.MandalartCell;
import com.rest.server.domain.mandalart.exception.MandalartErrorCode;
import com.rest.server.domain.mandalart.repository.MandalartCellRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MandalartService {

    private static final int GRID_SIZE = 9;
    private static final int CELL_COUNT = GRID_SIZE * GRID_SIZE;

    private final UserRepository userRepository;
    private final MandalartCellRepository mandalartCellRepository;

    @Transactional(readOnly = true)
    public MandalartResponse getMandalart(Long userId) {
        Map<Coordinate, MandalartCell> cellsByCoordinate = entityCellsByCoordinate(
                mandalartCellRepository.findByUserIdAndDeletedAtIsNullOrderByGridIndexAscCellIndexAsc(userId));
        return new MandalartResponse(createResponses(cellsByCoordinate));
    }

    @Transactional
    public MandalartResponse saveMandalart(Long userId, List<MandalartCellRequest> requests) {
        validateCells(requests);

        Map<Coordinate, MandalartCell> existingCells = entityCellsByCoordinate(
                mandalartCellRepository.findByUserIdAndDeletedAtIsNullOrderByGridIndexAscCellIndexAsc(userId));
        User user = userRepository.getReferenceById(userId);
        List<MandalartCell> newCells = requests.stream()
                .filter(request -> !existingCells.containsKey(new Coordinate(request.gridIndex(), request.cellIndex())))
                .map(request -> MandalartCell.create(user, request.gridIndex(), request.cellIndex(), request.content()))
                .toList();

        requests.forEach(request -> {
            MandalartCell cell = existingCells.get(new Coordinate(request.gridIndex(), request.cellIndex()));
            if (cell != null && !cell.getContent().equals(request.content())) {
                cell.updateContent(request.content());
            }
        });
        mandalartCellRepository.saveAll(newCells);

        return new MandalartResponse(createRequestResponses(requestCellsByCoordinate(requests)));
    }

    private Map<Coordinate, MandalartCell> entityCellsByCoordinate(List<MandalartCell> cells) {
        Map<Coordinate, MandalartCell> cellsByCoordinate = new HashMap<>();
        cells.forEach(cell -> cellsByCoordinate.put(new Coordinate(cell.getGridIndex(), cell.getCellIndex()), cell));
        return cellsByCoordinate;
    }

    private List<MandalartCellResponse> createResponses(Map<Coordinate, MandalartCell> cellsByCoordinate) {
        return coordinates().map(coordinate -> {
            MandalartCell cell = cellsByCoordinate.get(coordinate);
            return new MandalartCellResponse(
                    coordinate.gridIndex(),
                    coordinate.cellIndex(),
                    cell == null ? "" : cell.getContent());
        }).toList();
    }

    private List<MandalartCellResponse> createRequestResponses(Map<Coordinate, MandalartCellRequest> cellsByCoordinate) {
        return coordinates().map(coordinate -> {
            MandalartCellRequest cell = cellsByCoordinate.get(coordinate);
            return new MandalartCellResponse(coordinate.gridIndex(), coordinate.cellIndex(), cell.content());
        }).toList();
    }

    private Map<Coordinate, MandalartCellRequest> requestCellsByCoordinate(List<MandalartCellRequest> requests) {
        Map<Coordinate, MandalartCellRequest> cellsByCoordinate = new HashMap<>();
        requests.forEach(request -> cellsByCoordinate.put(new Coordinate(request.gridIndex(), request.cellIndex()), request));
        return cellsByCoordinate;
    }

    private void validateCells(List<MandalartCellRequest> requests) {
        if (requests.size() != CELL_COUNT) {
            throw new RestApiException(MandalartErrorCode.INVALID_CELLS);
        }

        Set<Coordinate> coordinates = new HashSet<>();
        for (MandalartCellRequest request : requests) {
            if (!coordinates.add(new Coordinate(request.gridIndex(), request.cellIndex()))) {
                throw new RestApiException(MandalartErrorCode.INVALID_CELLS);
            }
        }
    }

    private java.util.stream.Stream<Coordinate> coordinates() {
        return java.util.stream.IntStream.range(0, GRID_SIZE)
                .boxed()
                .flatMap(gridIndex -> java.util.stream.IntStream.range(0, GRID_SIZE)
                        .mapToObj(cellIndex -> new Coordinate(gridIndex, cellIndex)));
    }

    private record Coordinate(int gridIndex, int cellIndex) {
    }
}
