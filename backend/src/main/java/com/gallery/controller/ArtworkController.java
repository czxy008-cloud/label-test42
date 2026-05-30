package com.gallery.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gallery.common.Result;
import com.gallery.dto.ArtworkDTO;
import com.gallery.dto.ArtworkQueryDTO;
import com.gallery.service.ArtworkService;
import com.gallery.vo.ArtworkVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/artworks")
public class ArtworkController {

    @Autowired
    private ArtworkService artworkService;

    @PostMapping
    public Result<Long> create(@Valid @RequestBody ArtworkDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(artworkService.createArtwork(dto, userId));
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody ArtworkDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        artworkService.updateArtwork(dto, userId);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        artworkService.deleteArtwork(id, userId);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<ArtworkVO> getById(@PathVariable Long id) {
        return Result.success(artworkService.getArtwork(id));
    }

    @PostMapping("/page")
    public Result<IPage<ArtworkVO>> getPage(@RequestBody ArtworkQueryDTO dto) {
        return Result.success(artworkService.getArtworkPage(dto));
    }

    @PostMapping("/public/page")
    public Result<IPage<ArtworkVO>> getPublicPage(@RequestBody ArtworkQueryDTO dto) {
        return Result.success(artworkService.getPublicArtworkPage(dto));
    }

    @PostMapping("/{id}/images")
    public Result<Void> uploadImages(@PathVariable Long id, @RequestParam("files") List<MultipartFile> files) {
        artworkService.uploadImages(id, files);
        return Result.success();
    }

    @PutMapping("/{artworkId}/images/{imageId}/cover")
    public Result<Void> setCover(@PathVariable Long artworkId, @PathVariable Long imageId) {
        artworkService.setCoverImage(artworkId, imageId);
        return Result.success();
    }

    @DeleteMapping("/images/{imageId}")
    public Result<Void> deleteImage(@PathVariable Long imageId) {
        artworkService.deleteImage(imageId);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        artworkService.updateStatus(id, status);
        return Result.success();
    }
}
