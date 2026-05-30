package com.gallery.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionDTO {

    private Long id;

    @NotNull(message = "收藏家ID不能为空")
    private Long collectorId;

    private Long artworkId;

    @NotBlank(message = "交易类型不能为空")
    private String type;

    @NotNull(message = "交易金额不能为空")
    private BigDecimal amount;

    @NotNull(message = "交易日期不能为空")
    private LocalDate transactionDate;

    private String status;

    private String description;
}
