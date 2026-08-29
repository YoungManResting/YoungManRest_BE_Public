package com.rest.server.domain.mandalart.dto.response;

import com.rest.server.domain.mandalart.entity.MandalartCell;

public record MandalartCellResponse(int gridIndex, int cellIndex, String content) {

    public static MandalartCellResponse from(MandalartCell cell) {
        return new MandalartCellResponse(cell.getGridIndex(), cell.getCellIndex(), cell.getContent());
    }
}
