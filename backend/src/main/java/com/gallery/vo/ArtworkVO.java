package com.gallery.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArtworkVO {

    private Long id;

    private String artworkNo;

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

    private String coverImage;

    private List<ArtworkImageVO> images;

    private LocalDateTime createTime;
}
