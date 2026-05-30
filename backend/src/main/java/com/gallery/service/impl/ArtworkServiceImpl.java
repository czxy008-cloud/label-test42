package com.gallery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gallery.dto.ArtworkDTO;
import com.gallery.dto.ArtworkQueryDTO;
import com.gallery.entity.Artwork;
import com.gallery.entity.ArtworkImage;
import com.gallery.mapper.ArtworkImageMapper;
import com.gallery.mapper.ArtworkMapper;
import com.gallery.service.ArtworkService;
import com.gallery.util.ExifUtil;
import com.gallery.vo.ArtworkImageVO;
import com.gallery.vo.ArtworkVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ArtworkServiceImpl implements ArtworkService {

    @Autowired
    private ArtworkMapper artworkMapper;

    @Autowired
    private ArtworkImageMapper artworkImageMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    @Value("${file.access-url}")
    private String accessUrl;

    @Override
    @Transactional
    public Long createArtwork(ArtworkDTO dto, Long userId) {
        Artwork artwork = new Artwork();
        BeanUtils.copyProperties(dto, artwork);
        artwork.setArtworkNo("AW" + System.currentTimeMillis());
        artwork.setCreateBy(userId);
        artwork.setStatus(dto.getStatus() != null ? dto.getStatus() : "IN_STOCK");
        artworkMapper.insert(artwork);
        return artwork.getId();
    }

    @Override
    @Transactional
    public void updateArtwork(ArtworkDTO dto, Long userId) {
        Artwork artwork = artworkMapper.selectById(dto.getId());
        if (artwork == null) {
            throw new RuntimeException("藏品不存在");
        }
        BeanUtils.copyProperties(dto, artwork, "id", "artworkNo", "createBy", "createTime");
        artworkMapper.updateById(artwork);
    }

    @Override
    @Transactional
    public void deleteArtwork(Long id, Long userId) {
        artworkMapper.deleteById(id);
    }

    @Override
    public ArtworkVO getArtwork(Long id) {
        Artwork artwork = artworkMapper.selectById(id);
        if (artwork == null) {
            throw new RuntimeException("藏品不存在");
        }
        return convertToVO(artwork);
    }

    @Override
    public IPage<ArtworkVO> getArtworkPage(ArtworkQueryDTO dto) {
        Page<Artwork> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        QueryWrapper<Artwork> wrapper = buildQueryWrapper(dto);
        IPage<Artwork> artworkPage = artworkMapper.selectPage(page, wrapper);
        return artworkPage.convert(this::convertToVO);
    }

    @Override
    public IPage<ArtworkVO> getPublicArtworkPage(ArtworkQueryDTO dto) {
        Page<Artwork> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        QueryWrapper<Artwork> wrapper = buildQueryWrapper(dto);
        wrapper.eq("status", "IN_STOCK");
        IPage<Artwork> artworkPage = artworkMapper.selectPage(page, wrapper);
        return artworkPage.convert(this::convertToSimpleVO);
    }

    @Override
    @Transactional
    public void uploadImages(Long artworkId, List<MultipartFile> files) {
        Artwork artwork = artworkMapper.selectById(artworkId);
        if (artwork == null) {
            throw new RuntimeException("藏品不存在");
        }

        String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Path dirPath = Paths.get(uploadPath, dateDir);
        try {
            Files.createDirectories(dirPath);
        } catch (IOException e) {
            throw new RuntimeException("创建上传目录失败", e);
        }

        boolean hasCover = artworkImageMapper.selectCount(
                new QueryWrapper<ArtworkImage>().eq("artwork_id", artworkId).eq("is_cover", true)
        ) > 0;

        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);
            String originalName = file.getOriginalFilename();
            String extension = originalName != null && originalName.contains(".")
                    ? originalName.substring(originalName.lastIndexOf("."))
                    : ".jpg";
            String newFileName = UUID.randomUUID().toString().replace("-", "") + extension;
            Path filePath = dirPath.resolve(newFileName);

            try {
                file.transferTo(filePath.toFile());

                ArtworkImage image = new ArtworkImage();
                image.setArtworkId(artworkId);
                image.setFileName(originalName);
                image.setFilePath(dateDir + "/" + newFileName);
                image.setFileSize(file.getSize());
                image.setFileType(file.getContentType());
                image.setSortOrder(i);
                image.setIsCover(!hasCover && i == 0);
                image.setCreateTime(LocalDateTime.now());

                try {
                    BufferedImage bufferedImage = ImageIO.read(filePath.toFile());
                    if (bufferedImage != null) {
                        image.setWidthPx(bufferedImage.getWidth());
                        image.setHeightPx(bufferedImage.getHeight());
                    }
                } catch (Exception e) {
                    // ignore
                }

                ExifUtil.extractExifInfo(filePath.toFile(), image);

                artworkImageMapper.insert(image);
            } catch (IOException e) {
                throw new RuntimeException("文件上传失败", e);
            }
        }
    }

    @Override
    @Transactional
    public void setCoverImage(Long artworkId, Long imageId) {
        artworkImageMapper.update(null,
                new QueryWrapper<ArtworkImage>()
                        .eq("artwork_id", artworkId)
                        .set("is_cover", false)
        );
        ArtworkImage image = new ArtworkImage();
        image.setId(imageId);
        image.setIsCover(true);
        artworkImageMapper.updateById(image);
    }

    @Override
    @Transactional
    public void deleteImage(Long imageId) {
        ArtworkImage image = artworkImageMapper.selectById(imageId);
        if (image != null) {
            Path filePath = Paths.get(uploadPath, image.getFilePath());
            try {
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                // ignore
            }
            artworkImageMapper.deleteById(imageId);
        }
    }

    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        Artwork artwork = new Artwork();
        artwork.setId(id);
        artwork.setStatus(status);
        artworkMapper.updateById(artwork);
    }

    private QueryWrapper<Artwork> buildQueryWrapper(ArtworkQueryDTO dto) {
        QueryWrapper<Artwork> wrapper = new QueryWrapper<>();
        if (dto.getKeyword() != null && !dto.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like("title", dto.getKeyword())
                    .or().like("artist", dto.getKeyword())
                    .or().like("artwork_no", dto.getKeyword()));
        }
        if (dto.getArtist() != null && !dto.getArtist().isEmpty()) {
            wrapper.eq("artist", dto.getArtist());
        }
        if (dto.getCreationYear() != null && !dto.getCreationYear().isEmpty()) {
            wrapper.eq("creation_year", dto.getCreationYear());
        }
        if (dto.getMaterial() != null && !dto.getMaterial().isEmpty()) {
            wrapper.eq("material", dto.getMaterial());
        }
        if (dto.getStatus() != null && !dto.getStatus().isEmpty()) {
            wrapper.eq("status", dto.getStatus());
        }
        wrapper.orderByDesc("create_time");
        return wrapper;
    }

    private ArtworkVO convertToVO(Artwork artwork) {
        ArtworkVO vo = new ArtworkVO();
        BeanUtils.copyProperties(artwork, vo);

        List<ArtworkImage> images = artworkImageMapper.selectList(
                new QueryWrapper<ArtworkImage>()
                        .eq("artwork_id", artwork.getId())
                        .orderByAsc("sort_order")
        );

        List<ArtworkImageVO> imageVOs = images.stream().map(this::convertImageToVO).collect(Collectors.toList());
        vo.setImages(imageVOs);
        vo.setCoverImage(imageVOs.stream()
                .filter(ArtworkImageVO::getIsCover)
                .findFirst()
                .map(ArtworkImageVO::getFileUrl)
                .orElse(imageVOs.isEmpty() ? null : imageVOs.get(0).getFileUrl()));

        return vo;
    }

    private ArtworkVO convertToSimpleVO(Artwork artwork) {
        ArtworkVO vo = new ArtworkVO();
        BeanUtils.copyProperties(artwork, vo);

        ArtworkImage cover = artworkImageMapper.selectOne(
                new QueryWrapper<ArtworkImage>()
                        .eq("artwork_id", artwork.getId())
                        .eq("is_cover", true)
                        .orderByAsc("sort_order")
                        .last("LIMIT 1")
        );

        if (cover == null) {
            cover = artworkImageMapper.selectOne(
                    new QueryWrapper<ArtworkImage>()
                            .eq("artwork_id", artwork.getId())
                            .orderByAsc("sort_order")
                            .last("LIMIT 1")
            );
        }

        if (cover != null) {
            vo.setCoverImage(accessUrl + cover.getFilePath());
        }

        return vo;
    }

    private ArtworkImageVO convertImageToVO(ArtworkImage image) {
        ArtworkImageVO vo = new ArtworkImageVO();
        BeanUtils.copyProperties(image, vo);
        vo.setFileUrl(accessUrl + image.getFilePath());
        return vo;
    }
}
