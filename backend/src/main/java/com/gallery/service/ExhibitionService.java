package com.gallery.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gallery.dto.ExhibitionDTO;
import com.gallery.dto.ExhibitionSortDTO;
import com.gallery.dto.HotspotDTO;
import com.gallery.dto.VisitorLogDTO;
import com.gallery.vo.ExhibitionVO;

import java.util.List;

public interface ExhibitionService {

    Long createExhibition(ExhibitionDTO dto, Long userId);

    void updateExhibition(ExhibitionDTO dto, Long userId);

    void deleteExhibition(Long id, Long userId);

    ExhibitionVO getExhibition(Long id);

    IPage<ExhibitionVO> getExhibitionPage(Integer pageNum, Integer pageSize);

    void publishExhibition(Long id);

    void unpublishExhibition(Long id);

    String generateShareLink(Long id);

    ExhibitionVO getExhibitionByToken(String token);

    void updateArtworkSort(Long exhibitionId, ExhibitionSortDTO dto);

    void addArtworks(Long exhibitionId, List<Long> artworkIds);

    void removeArtwork(Long exhibitionArtworkId);

    void recordHotspot(HotspotDTO dto);

    void recordVisitorLog(VisitorLogDTO dto);
}
