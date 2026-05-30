package com.gallery.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gallery.dto.CollectorDTO;
import com.gallery.dto.BirthdayRemindQueryDTO;
import com.gallery.dto.TransactionDTO;
import com.gallery.vo.CollectorVO;
import com.gallery.vo.TransactionVO;

import java.util.List;

public interface CollectorService {

    Long createCollector(CollectorDTO dto, Long userId);

    void updateCollector(CollectorDTO dto, Long userId);

    void deleteCollector(Long id, Long userId);

    CollectorVO getCollector(Long id);

    IPage<CollectorVO> getCollectorPage(String keyword, Integer pageNum, Integer pageSize);

    List<CollectorVO> getBirthdayReminders(BirthdayRemindQueryDTO dto);

    Long createTransaction(TransactionDTO dto, Long userId);

    void updateTransaction(TransactionDTO dto, Long userId);

    void deleteTransaction(Long id, Long userId);

    IPage<TransactionVO> getTransactionPage(Long collectorId, Integer pageNum, Integer pageSize);
}
