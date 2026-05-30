package com.gallery.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class ExhibitionDTO {

    private Long id;

    @NotBlank(message = "展览主题不能为空")
    private String title;

    private String subtitle;

    private String description;

    private String coverImage;

    private List<Long> artworkIds;
}
