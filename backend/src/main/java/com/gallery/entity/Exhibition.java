package com.gallery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("exhibition")
public class Exhibition {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String exhibitionNo;

    private String title;

    private String subtitle;

    private String description;

    private String coverImage;

    private String shareToken;

    private Long viewCount;

    private Long totalDuration;

    private Boolean published;

    private LocalDateTime publishTime;

    private Long createBy;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Boolean deleted;
}
