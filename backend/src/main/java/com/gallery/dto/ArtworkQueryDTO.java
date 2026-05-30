package com.gallery.dto;

import lombok.Data;

@Data
public class ArtworkQueryDTO {

    private String keyword;

    private String artist;

    private String creationYear;

    private String material;

    private String status;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
