package com.rest.server.domain.mandalart.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rest.server.domain.mandalart.dto.request.MandalartCellRequest;
import com.rest.server.domain.mandalart.entity.MandalartCell;
import com.rest.server.domain.mandalart.exception.MandalartErrorCode;
import com.rest.server.domain.mandalart.repository.MandalartCellRepository;
import com.rest.server.domain.user.entity.User;
import com.rest.server.domain.user.repository.UserRepository;
import com.rest.server.global.exception.RestApiException;

@ExtendWith(MockitoExtension.class)
class MandalartServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private MandalartCellRepository mandalartCellRepository;

    @InjectMocks
    private MandalartService mandalartService;

    @Test
    void returnsAllCellsWhenNoMandalartHasBeenSaved() {
        when(mandalartCellRepository.findByUserIdAndDeletedAtIsNullOrderByGridIndexAscCellIndexAsc(1L))
                .thenReturn(List.of());

        var response = mandalartService.getMandalart(1L);

        assertThat(response.cells()).hasSize(81);
        assertThat(response.cells()).allMatch(cell -> cell.content().isEmpty());
    }

    @Test
    void savesAllCellsForTheUser() {
        List<MandalartCellRequest> requests = requests();
        requests.set(0, new MandalartCellRequest(0, 0, "핵심 목표"));
        User user = User.create("사용자");
        when(mandalartCellRepository.findByUserIdAndDeletedAtIsNullOrderByGridIndexAscCellIndexAsc(1L))
                .thenReturn(List.of());
        when(userRepository.getReferenceById(1L)).thenReturn(user);

        var response = mandalartService.saveMandalart(1L, requests);

        verify(mandalartCellRepository).saveAll(argThat(cells -> {
            int count = 0;
            for (MandalartCell ignored : cells) {
                count += 1;
            }
            return count == 81;
        }));
        assertThat(response.cells().get(0).content()).isEqualTo("핵심 목표");
    }

    @Test
    void rejectsDuplicateCoordinates() {
        List<MandalartCellRequest> requests = requests();
        requests.set(80, new MandalartCellRequest(0, 0, "중복"));

        assertThatThrownBy(() -> mandalartService.saveMandalart(1L, requests))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(MandalartErrorCode.INVALID_CELLS);
    }

    private List<MandalartCellRequest> requests() {
        List<MandalartCellRequest> requests = new ArrayList<>();
        for (int gridIndex = 0; gridIndex < 9; gridIndex++) {
            for (int cellIndex = 0; cellIndex < 9; cellIndex++) {
                requests.add(new MandalartCellRequest(gridIndex, cellIndex, ""));
            }
        }
        return requests;
    }
}
