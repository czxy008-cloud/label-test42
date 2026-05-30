package com.gallery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("visitor_log")
public class VisitorLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long exhibitionId;

    private String visitorId;

    private String ipAddress;

    private String userAgent;

    private LocalDateTime enterTime;

    private LocalDateTime leaveTime;

    private Long duration;

    private String artworkViews;

    private LocalDateTime createTime;
}
