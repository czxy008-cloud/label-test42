package com.gallery.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExhibitionArtworkVO {

    private Long id;

    private Long exhibitionArtworkId;

    private Long artworkId;

    private String title;

    private String artist;

    private String coverImage;

    private BigDecimal widthCm;

    private BigDecimal heightCm;

    private Integer sortOrder;

    private String hotspotData;

    private Long viewCount;

    private Long totalDuration;
}
