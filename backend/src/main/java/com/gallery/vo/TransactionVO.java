package com.gallery.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TransactionVO {

    private Long id;

    private String transactionNo;

    private Long collectorId;

    private String collectorName;

    private Long artworkId;

    private String artworkTitle;

    private String type;

    private BigDecimal amount;

    private LocalDate transactionDate;

    private String status;

    private String description;

    private LocalDateTime createTime;
}
