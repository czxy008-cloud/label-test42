package com.gallery.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CollectorDTO {

    private Long id;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String gender;

    private LocalDate birthday;

    private String phone;

    private String email;

    private String address;

    private String preferredStyle;

    private List<String> preferredArtists;

    private String budgetRange;

    private Boolean birthdayRemind;

    private List<String> pushTags;

    private String remark;
}
