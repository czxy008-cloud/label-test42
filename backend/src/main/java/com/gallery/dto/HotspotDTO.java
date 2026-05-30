package com.gallery.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotspotDTO {

    private Long exhibitionArtworkId;

    private BigDecimal x;

    private BigDecimal y;

    private BigDecimal width;

    private BigDecimal height;

    private Integer clickCount;
}
