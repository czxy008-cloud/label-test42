package com.gallery.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ArtworkDTO {

    private Long id;

    @NotBlank(message = "作品名称不能为空")
    private String title;

    private String artist;

    private String creationYear;

    private String material;

    private BigDecimal widthCm;

    private BigDecimal heightCm;

    private String purchaseChannel;

    private LocalDate purchaseDate;

    private BigDecimal purchasePrice;

    private String status;

    private String description;
}
