package com.gallery.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ArtworkImageVO {

    private Long id;

    private String fileName;

    private String fileUrl;

    private Long fileSize;

    private Integer widthPx;

    private Integer heightPx;

    private String cameraMake;

    private String cameraModel;

    private String lens;

    private String focalLength;

    private String aperture;

    private String shutterSpeed;

    private String iso;

    private LocalDateTime shootTime;

    private BigDecimal gpsLatitude;

    private BigDecimal gpsLongitude;

    private Boolean isCover;

    private Integer sortOrder;
}
