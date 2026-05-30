package com.gallery.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class VisitorLogDTO {

    private Long exhibitionId;

    private String visitorId;

    private String ipAddress;

    private String userAgent;

    private LocalDateTime enterTime;

    private LocalDateTime leaveTime;

    private Long duration;

    private Map<Long, Long> artworkViews;
}
