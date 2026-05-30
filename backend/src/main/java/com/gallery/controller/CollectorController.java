package com.gallery.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gallery.common.Result;
import com.gallery.dto.BirthdayRemindQueryDTO;
import com.gallery.dto.CollectorDTO;
import com.gallery.dto.TransactionDTO;
import com.gallery.service.CollectorService;
import com.gallery.vo.CollectorVO;
import com.gallery.vo.TransactionVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/collectors")
public class CollectorController {

    @Autowired
    private CollectorService collectorService;

    @PostMapping
    public Result<Long> create(@Valid @RequestBody CollectorDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(collectorService.createCollector(dto, userId));
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody CollectorDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        collectorService.updateCollector(dto, userId);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        collectorService.deleteCollector(id, userId);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<CollectorVO> getById(@PathVariable Long id) {
        return Result.success(collectorService.getCollector(id));
    }

    @GetMapping("/page")
    public Result<IPage<CollectorVO>> getPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(collectorService.getCollectorPage(keyword, pageNum, pageSize));
    }

    @PostMapping("/birthday-reminders")
    public Result<List<CollectorVO>> getBirthdayReminders(@RequestBody BirthdayRemindQueryDTO dto) {
        return Result.success(collectorService.getBirthdayReminders(dto));
    }

    @PostMapping("/transactions")
    public Result<Long> createTransaction(@Valid @RequestBody TransactionDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(collectorService.createTransaction(dto, userId));
    }

    @PutMapping("/transactions")
    public Result<Void> updateTransaction(@Valid @RequestBody TransactionDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        collectorService.updateTransaction(dto, userId);
        return Result.success();
    }

    @DeleteMapping("/transactions/{id}")
    public Result<Void> deleteTransaction(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        collectorService.deleteTransaction(id, userId);
        return Result.success();
    }

    @GetMapping("/{collectorId}/transactions/page")
    public Result<IPage<TransactionVO>> getTransactionPage(
            @PathVariable Long collectorId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(collectorService.getTransactionPage(collectorId, pageNum, pageSize));
    }
}
