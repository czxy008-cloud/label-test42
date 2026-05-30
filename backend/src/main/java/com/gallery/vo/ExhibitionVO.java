package com.gallery.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ExhibitionVO {

    private Long id;

    private String exhibitionNo;

    private String title;

    private String subtitle;

    private String description;

    private String coverImage;

    private String shareToken;

    private String shareUrl;

    private Long viewCount;

    private Long totalDuration;

    private Boolean published;

    private LocalDateTime publishTime;

    private List<ExhibitionArtworkVO> artworks;

    private LocalDateTime createTime;
}
