package com.gallery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("collector")
public class Collector {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String collectorNo;

    private String name;

    private String gender;

    private LocalDate birthday;

    private String phone;

    private String email;

    private String address;

    private String preferredStyle;

    @TableField(typeHandler = com.gallery.config.StringArrayTypeHandler.class)
    private List<String> preferredArtists;

    private String budgetRange;

    private Boolean birthdayRemind;

    @TableField(typeHandler = com.gallery.config.StringArrayTypeHandler.class)
    private List<String> pushTags;

    private String remark;

    private Long createBy;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Boolean deleted;
}
