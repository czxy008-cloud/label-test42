package com.gallery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gallery.dto.ExhibitionDTO;
import com.gallery.dto.ExhibitionSortDTO;
import com.gallery.dto.HotspotDTO;
import com.gallery.dto.VisitorLogDTO;
import com.gallery.entity.*;
import com.gallery.mapper.*;
import com.gallery.service.ExhibitionService;
import com.gallery.vo.ExhibitionArtworkVO;
import com.gallery.vo.ExhibitionVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExhibitionServiceImpl implements ExhibitionService {

    @Autowired
    private ExhibitionMapper exhibitionMapper;

    @Autowired
    private ExhibitionArtworkMapper exhibitionArtworkMapper;

    @Autowired
    private ArtworkMapper artworkMapper;

    @Autowired
    private ArtworkImageMapper artworkImageMapper;

    @Autowired
    private VisitorLogMapper visitorLogMapper;

    @Value("${file.access-url}")
    private String accessUrl;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public Long createExhibition(ExhibitionDTO dto, Long userId) {
        Exhibition exhibition = new Exhibition();
        BeanUtils.copyProperties(dto, exhibition);
        exhibition.setExhibitionNo("EX" + System.currentTimeMillis());
        exhibition.setShareToken(generateShareToken());
        exhibition.setViewCount(0L);
        exhibition.setTotalDuration(0L);
        exhibition.setPublished(false);
        exhibition.setCreateBy(userId);
        exhibitionMapper.insert(exhibition);

        if (dto.getArtworkIds() != null && !dto.getArtworkIds().isEmpty()) {
            addArtworksInternal(exhibition.getId(), dto.getArtworkIds());
        }

        return exhibition.getId();
    }

    @Override
    @Transactional
    public void updateExhibition(ExhibitionDTO dto, Long userId) {
        Exhibition exhibition = exhibitionMapper.selectById(dto.getId());
        if (exhibition == null) {
            throw new RuntimeException("展览不存在");
        }
        BeanUtils.copyProperties(dto, exhibition, "id", "exhibitionNo", "shareToken",
                "viewCount", "totalDuration", "createBy", "createTime");
        exhibitionMapper.updateById(exhibition);
    }

    @Override
    @Transactional
    public void deleteExhibition(Long id, Long userId) {
        exhibitionMapper.deleteById(id);
    }

    @Override
    public ExhibitionVO getExhibition(Long id) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new RuntimeException("展览不存在");
        }
        return convertToVO(exhibition);
    }

    @Override
    public IPage<ExhibitionVO> getExhibitionPage(Integer pageNum, Integer pageSize) {
        Page<Exhibition> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Exhibition> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        IPage<Exhibition> exhibitionPage = exhibitionMapper.selectPage(page, wrapper);
        return exhibitionPage.convert(this::convertToSimpleVO);
    }

    @Override
    @Transactional
    public void publishExhibition(Long id) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new RuntimeException("展览不存在");
        }
        exhibition.setPublished(true);
        exhibition.setPublishTime(LocalDateTime.now());
        exhibitionMapper.updateById(exhibition);
    }

    @Override
    @Transactional
    public void unpublishExhibition(Long id) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new RuntimeException("展览不存在");
        }
        exhibition.setPublished(false);
        exhibitionMapper.updateById(exhibition);
    }

    @Override
    public String generateShareLink(Long id) {
        Exhibition exhibition = exhibitionMapper.selectById(id);
        if (exhibition == null) {
            throw new RuntimeException("展览不存在");
        }
        return "http://localhost:5173/exhibition/" + exhibition.getShareToken();
    }

    @Override
    public ExhibitionVO getExhibitionByToken(String token) {
        Exhibition exhibition = exhibitionMapper.selectOne(
                new QueryWrapper<Exhibition>().eq("share_token", token).eq("published", true)
        );
        if (exhibition == null) {
            throw new RuntimeException("展览不存在或未发布");
        }

        exhibition.setViewCount(exhibition.getViewCount() + 1);
        exhibitionMapper.updateById(exhibition);

        return convertToVO(exhibition);
    }

    @Override
    @Transactional
    public void updateArtworkSort(Long exhibitionId, ExhibitionSortDTO dto) {
        for (ExhibitionSortDTO.SortItem item : dto.getItems()) {
            if (item.getExhibitionArtworkId() != null) {
                ExhibitionArtwork ea = new ExhibitionArtwork();
                ea.setId(item.getExhibitionArtworkId());
                ea.setSortOrder(item.getSortOrder());
                exhibitionArtworkMapper.updateById(ea);
            }
        }
    }

    @Override
    @Transactional
    public void addArtworks(Long exhibitionId, List<Long> artworkIds) {
        addArtworksInternal(exhibitionId, artworkIds);
    }

    @Override
    @Transactional
    public void removeArtwork(Long exhibitionArtworkId) {
        exhibitionArtworkMapper.deleteById(exhibitionArtworkId);
    }

    @Override
    @Transactional
    public void recordHotspot(HotspotDTO dto) {
        ExhibitionArtwork ea = exhibitionArtworkMapper.selectById(dto.getExhibitionArtworkId());
        if (ea == null) {
            throw new RuntimeException("关联不存在");
        }

        List<HotspotDTO> hotspots = new ArrayList<>();
        if (ea.getHotspotData() != null) {
            try {
                hotspots = objectMapper.readValue(ea.getHotspotData(), new TypeReference<List<HotspotDTO>>() {});
            } catch (Exception e) {
                // ignore
            }
        }

        boolean exists = false;
        for (HotspotDTO h : hotspots) {
            if (h.getX().compareTo(dto.getX()) == 0 && h.getY().compareTo(dto.getY()) == 0) {
                h.setClickCount(h.getClickCount() + 1);
                exists = true;
                break;
            }
        }
        if (!exists) {
            dto.setClickCount(1);
            hotspots.add(dto);
        }

        try {
            ea.setHotspotData(objectMapper.writeValueAsString(hotspots));
        } catch (Exception e) {
            // ignore
        }
        exhibitionArtworkMapper.updateById(ea);
    }

    @Override
    @Transactional
    public void recordVisitorLog(VisitorLogDTO dto) {
        VisitorLog log = new VisitorLog();
        BeanUtils.copyProperties(dto, log);
        log.setCreateTime(LocalDateTime.now());

        if (dto.getArtworkViews() != null) {
            try {
                log.setArtworkViews(objectMapper.writeValueAsString(dto.getArtworkViews()));
            } catch (Exception e) {
                // ignore
            }
        }

        visitorLogMapper.insert(log);

        if (dto.getDuration() != null && dto.getDuration() > 0) {
            Exhibition exhibition = exhibitionMapper.selectById(dto.getExhibitionId());
            if (exhibition != null) {
                exhibition.setTotalDuration(exhibition.getTotalDuration() + dto.getDuration());
                exhibitionMapper.updateById(exhibition);
            }
        }

        if (dto.getArtworkViews() != null) {
            for (Map.Entry<Long, Long> entry : dto.getArtworkViews().entrySet()) {
                Long artworkId = entry.getKey();
                Long duration = entry.getValue();

                ExhibitionArtwork ea = exhibitionArtworkMapper.selectOne(
                        new QueryWrapper<ExhibitionArtwork>()
                                .eq("exhibition_id", dto.getExhibitionId())
                                .eq("artwork_id", artworkId)
                );
                if (ea != null) {
                    ea.setViewCount(ea.getViewCount() + 1);
                    ea.setTotalDuration(ea.getTotalDuration() + duration);
                    exhibitionArtworkMapper.updateById(ea);
                }
            }
        }
    }

    private void addArtworksInternal(Long exhibitionId, List<Long> artworkIds) {
        Integer maxSort = exhibitionArtworkMapper.selectCount(
                new QueryWrapper<ExhibitionArtwork>().eq("exhibition_id", exhibitionId)
        ).intValue();

        for (int i = 0; i < artworkIds.size(); i++) {
            Long artworkId = artworkIds.get(i);
            Long count = exhibitionArtworkMapper.selectCount(
                    new QueryWrapper<ExhibitionArtwork>()
                            .eq("exhibition_id", exhibitionId)
                            .eq("artwork_id", artworkId)
            );
            if (count > 0) {
                continue;
            }

            ExhibitionArtwork ea = new ExhibitionArtwork();
            ea.setExhibitionId(exhibitionId);
            ea.setArtworkId(artworkId);
            ea.setSortOrder(maxSort + i);
            ea.setViewCount(0L);
            ea.setTotalDuration(0L);
            ea.setCreateTime(LocalDateTime.now());
            exhibitionArtworkMapper.insert(ea);
        }
    }

    private String generateShareToken() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    private ExhibitionVO convertToVO(Exhibition exhibition) {
        ExhibitionVO vo = convertToSimpleVO(exhibition);

        List<ExhibitionArtwork> eaList = exhibitionArtworkMapper.selectList(
                new QueryWrapper<ExhibitionArtwork>()
                        .eq("exhibition_id", exhibition.getId())
                        .orderByAsc("sort_order")
        );

        List<Long> artworkIds = eaList.stream().map(ExhibitionArtwork::getArtworkId).collect(Collectors.toList());
        Map<Long, Artwork> artworkMap = new HashMap<>();
        Map<Long, String> coverMap = new HashMap<>();

        if (!artworkIds.isEmpty()) {
            List<Artwork> artworks = artworkMapper.selectBatchIds(artworkIds);
            artworkMap = artworks.stream().collect(Collectors.toMap(Artwork::getId, a -> a));

            for (Artwork artwork : artworks) {
                ArtworkImage cover = artworkImageMapper.selectOne(
                        new QueryWrapper<ArtworkImage>()
                                .eq("artwork_id", artwork.getId())
                                .eq("is_cover", true)
                                .orderByAsc("sort_order")
                                .last("LIMIT 1")
                );
                if (cover != null) {
                    coverMap.put(artwork.getId(), accessUrl + cover.getFilePath());
                } else {
                    cover = artworkImageMapper.selectOne(
                            new QueryWrapper<ArtworkImage>()
                                    .eq("artwork_id", artwork.getId())
                                    .orderByAsc("sort_order")
                                    .last("LIMIT 1")
                    );
                    if (cover != null) {
                        coverMap.put(artwork.getId(), accessUrl + cover.getFilePath());
                    }
                }
            }
        }

        List<ExhibitionArtworkVO> artworkVOs = eaList.stream().map(ea -> {
            ExhibitionArtworkVO avo = new ExhibitionArtworkVO();
            avo.setExhibitionArtworkId(ea.getId());
            avo.setArtworkId(ea.getArtworkId());
            avo.setSortOrder(ea.getSortOrder());
            avo.setHotspotData(ea.getHotspotData());
            avo.setViewCount(ea.getViewCount());
            avo.setTotalDuration(ea.getTotalDuration());

            Artwork artwork = artworkMap.get(ea.getArtworkId());
            if (artwork != null) {
                avo.setTitle(artwork.getTitle());
                avo.setArtist(artwork.getArtist());
                avo.setWidthCm(artwork.getWidthCm());
                avo.setHeightCm(artwork.getHeightCm());
                avo.setCoverImage(coverMap.get(artwork.getId()));
            }
            return avo;
        }).collect(Collectors.toList());

        vo.setArtworks(artworkVOs);
        return vo;
    }

    private ExhibitionVO convertToSimpleVO(Exhibition exhibition) {
        ExhibitionVO vo = new ExhibitionVO();
        BeanUtils.copyProperties(exhibition, vo);
        vo.setShareUrl("http://localhost:5173/exhibition/" + exhibition.getShareToken());
        return vo;
    }
}
