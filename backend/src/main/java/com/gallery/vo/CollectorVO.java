package com.gallery.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CollectorVO {

    private Long id;

    private String collectorNo;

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

    private BigDecimal totalTransactionAmount;

    private Integer transactionCount;

    private LocalDateTime lastTransactionTime;

    private LocalDateTime createTime;
}
