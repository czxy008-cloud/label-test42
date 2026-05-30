package com.gallery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gallery.dto.BirthdayRemindQueryDTO;
import com.gallery.dto.CollectorDTO;
import com.gallery.dto.TransactionDTO;
import com.gallery.entity.Artwork;
import com.gallery.entity.Collector;
import com.gallery.entity.Transaction;
import com.gallery.mapper.ArtworkMapper;
import com.gallery.mapper.CollectorMapper;
import com.gallery.mapper.TransactionMapper;
import com.gallery.service.CollectorService;
import com.gallery.vo.CollectorVO;
import com.gallery.vo.TransactionVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CollectorServiceImpl implements CollectorService {

    @Autowired
    private CollectorMapper collectorMapper;

    @Autowired
    private TransactionMapper transactionMapper;

    @Autowired
    private ArtworkMapper artworkMapper;

    @Override
    @Transactional
    public Long createCollector(CollectorDTO dto, Long userId) {
        Collector collector = new Collector();
        BeanUtils.copyProperties(dto, collector);
        collector.setCollectorNo("CL" + System.currentTimeMillis());
        collector.setCreateBy(userId);
        collector.setBirthdayRemind(dto.getBirthdayRemind() != null ? dto.getBirthdayRemind() : true);
        collectorMapper.insert(collector);
        return collector.getId();
    }

    @Override
    @Transactional
    public void updateCollector(CollectorDTO dto, Long userId) {
        Collector collector = collectorMapper.selectById(dto.getId());
        if (collector == null) {
            throw new RuntimeException("收藏家不存在");
        }
        BeanUtils.copyProperties(dto, collector, "id", "collectorNo", "createBy", "createTime");
        collectorMapper.updateById(collector);
    }

    @Override
    @Transactional
    public void deleteCollector(Long id, Long userId) {
        collectorMapper.deleteById(id);
    }

    @Override
    public CollectorVO getCollector(Long id) {
        Collector collector = collectorMapper.selectById(id);
        if (collector == null) {
            throw new RuntimeException("收藏家不存在");
        }
        return convertToCollectorVO(collector);
    }

    @Override
    public IPage<CollectorVO> getCollectorPage(String keyword, Integer pageNum, Integer pageSize) {
        Page<Collector> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Collector> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("name", keyword)
                    .or().like("phone", keyword)
                    .or().like("email", keyword));
        }
        wrapper.orderByDesc("create_time");
        IPage<Collector> collectorPage = collectorMapper.selectPage(page, wrapper);
        return collectorPage.convert(this::convertToCollectorVO);
    }

    @Override
    public List<CollectorVO> getBirthdayReminders(BirthdayRemindQueryDTO dto) {
        LocalDate fromDate = dto.getFromDate() != null ? dto.getFromDate() : LocalDate.now();
        LocalDate toDate = dto.getToDate() != null ? dto.getToDate() : fromDate.plusDays(dto.getDays() != null ? dto.getDays() : 7);

        int fromMonth = fromDate.getMonthValue();
        int fromDay = fromDate.getDayOfMonth();
        int toMonth = toDate.getMonthValue();
        int toDay = toDate.getDayOfMonth();

        QueryWrapper<Collector> wrapper = new QueryWrapper<>();
        wrapper.eq("birthday_remind", true);
        wrapper.isNotNull("birthday");

        if (fromMonth == toMonth) {
            wrapper.apply("EXTRACT(MONTH FROM birthday) = {0} AND EXTRACT(DAY FROM birthday) BETWEEN {1} AND {2}",
                    fromMonth, fromDay, toDay);
        } else if (fromMonth < toMonth) {
            wrapper.and(w -> w
                    .apply("(EXTRACT(MONTH FROM birthday) = {0} AND EXTRACT(DAY FROM birthday) >= {1})", fromMonth, fromDay)
                    .or().apply("(EXTRACT(MONTH FROM birthday) BETWEEN {0} AND {1})", fromMonth + 1, toMonth - 1)
                    .or().apply("(EXTRACT(MONTH FROM birthday) = {0} AND EXTRACT(DAY FROM birthday) <= {1})", toMonth, toDay)
            );
        } else {
            wrapper.and(w -> w
                    .apply("(EXTRACT(MONTH FROM birthday) = {0} AND EXTRACT(DAY FROM birthday) >= {1})", fromMonth, fromDay)
                    .or().apply("EXTRACT(MONTH FROM birthday) > {0}", fromMonth)
                    .or().apply("EXTRACT(MONTH FROM birthday) < {0}", toMonth)
                    .or().apply("(EXTRACT(MONTH FROM birthday) = {0} AND EXTRACT(DAY FROM birthday) <= {1})", toMonth, toDay)
            );
        }

        List<Collector> collectors = collectorMapper.selectList(wrapper);
        return collectors.stream().map(this::convertToCollectorVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Long createTransaction(TransactionDTO dto, Long userId) {
        Transaction transaction = new Transaction();
        BeanUtils.copyProperties(dto, transaction);
        transaction.setTransactionNo("TX" + System.currentTimeMillis());
        transaction.setCreateBy(userId);
        transaction.setStatus(dto.getStatus() != null ? dto.getStatus() : "COMPLETED");
        transactionMapper.insert(transaction);
        return transaction.getId();
    }

    @Override
    @Transactional
    public void updateTransaction(TransactionDTO dto, Long userId) {
        Transaction transaction = transactionMapper.selectById(dto.getId());
        if (transaction == null) {
            throw new RuntimeException("交易记录不存在");
        }
        BeanUtils.copyProperties(dto, transaction, "id", "transactionNo", "createBy", "createTime");
        transactionMapper.updateById(transaction);
    }

    @Override
    @Transactional
    public void deleteTransaction(Long id, Long userId) {
        transactionMapper.deleteById(id);
    }

    @Override
    public IPage<TransactionVO> getTransactionPage(Long collectorId, Integer pageNum, Integer pageSize) {
        Page<Transaction> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Transaction> wrapper = new QueryWrapper<>();
        if (collectorId != null) {
            wrapper.eq("collector_id", collectorId);
        }
        wrapper.orderByDesc("transaction_date", "create_time");
        IPage<Transaction> transactionPage = transactionMapper.selectPage(page, wrapper);
        return transactionPage.convert(this::convertToTransactionVO);
    }

    private CollectorVO convertToCollectorVO(Collector collector) {
        CollectorVO vo = new CollectorVO();
        BeanUtils.copyProperties(collector, vo);

        QueryWrapper<Transaction> txWrapper = new QueryWrapper<>();
        txWrapper.eq("collector_id", collector.getId());
        List<Transaction> transactions = transactionMapper.selectList(txWrapper);

        vo.setTransactionCount(transactions.size());
        vo.setTotalTransactionAmount(transactions.stream()
                .map(Transaction::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        vo.setLastTransactionTime(transactions.stream()
                .map(Transaction::getCreateTime)
                .max(LocalDateTime::compareTo)
                .orElse(null));

        return vo;
    }

    private TransactionVO convertToTransactionVO(Transaction transaction) {
        TransactionVO vo = new TransactionVO();
        BeanUtils.copyProperties(transaction, vo);

        Collector collector = collectorMapper.selectById(transaction.getCollectorId());
        if (collector != null) {
            vo.setCollectorName(collector.getName());
        }

        if (transaction.getArtworkId() != null) {
            Artwork artwork = artworkMapper.selectById(transaction.getArtworkId());
            if (artwork != null) {
                vo.setArtworkTitle(artwork.getTitle());
            }
        }

        return vo;
    }
}
