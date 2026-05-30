package com.gallery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("artwork")
public class Artwork {

    @TableId(type = IdType.AUTO)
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

    private Long createBy;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Boolean deleted;
}
