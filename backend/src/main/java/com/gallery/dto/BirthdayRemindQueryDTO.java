package com.gallery.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BirthdayRemindQueryDTO {

    private Integer days = 7;

    private LocalDate fromDate;

    private LocalDate toDate;
}
