package com.gallery.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ExhibitionSortDTO {

    @NotEmpty(message = "排序数据不能为空")
    private List<SortItem> items;

    @Data
    public static class SortItem {
        private Long exhibitionArtworkId;
        private Long artworkId;
        private Integer sortOrder;
    }
}
