package com.gallery.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gallery.dto.ArtworkDTO;
import com.gallery.dto.ArtworkQueryDTO;
import com.gallery.vo.ArtworkVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ArtworkService {

    Long createArtwork(ArtworkDTO dto, Long userId);

    void updateArtwork(ArtworkDTO dto, Long userId);

    void deleteArtwork(Long id, Long userId);

    ArtworkVO getArtwork(Long id);

    IPage<ArtworkVO> getArtworkPage(ArtworkQueryDTO dto);

    IPage<ArtworkVO> getPublicArtworkPage(ArtworkQueryDTO dto);

    void uploadImages(Long artworkId, List<MultipartFile> files);

    void setCoverImage(Long artworkId, Long imageId);

    void deleteImage(Long imageId);

    void updateStatus(Long id, String status);
}
