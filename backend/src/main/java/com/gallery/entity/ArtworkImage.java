package com.gallery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("artwork_image")
public class ArtworkImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long artworkId;

    private String fileName;

    private String filePath;

    private Long fileSize;

    private String fileType;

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

    private String exifRaw;

    private Boolean isCover;

    private Integer sortOrder;

    private LocalDateTime createTime;
}
