package com.gallery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("exhibition_artwork")
public class ExhibitionArtwork {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long exhibitionId;

    private Long artworkId;

    private Integer sortOrder;

    private String hotspotData;

    private Long viewCount;

    private Long totalDuration;

    private LocalDateTime createTime;
}
