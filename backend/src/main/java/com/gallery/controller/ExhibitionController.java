package com.gallery.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gallery.common.Result;
import com.gallery.dto.ExhibitionDTO;
import com.gallery.dto.ExhibitionSortDTO;
import com.gallery.dto.HotspotDTO;
import com.gallery.dto.VisitorLogDTO;
import com.gallery.service.ExhibitionService;
import com.gallery.vo.ExhibitionVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exhibitions")
public class ExhibitionController {

    @Autowired
    private ExhibitionService exhibitionService;

    @PostMapping
    public Result<Long> create(@Valid @RequestBody ExhibitionDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(exhibitionService.createExhibition(dto, userId));
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody ExhibitionDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        exhibitionService.updateExhibition(dto, userId);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        exhibitionService.deleteExhibition(id, userId);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<ExhibitionVO> getById(@PathVariable Long id) {
        return Result.success(exhibitionService.getExhibition(id));
    }

    @GetMapping("/page")
    public Result<IPage<ExhibitionVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(exhibitionService.getExhibitionPage(pageNum, pageSize));
    }

    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        exhibitionService.publishExhibition(id);
        return Result.success();
    }

    @PutMapping("/{id}/unpublish")
    public Result<Void> unpublish(@PathVariable Long id) {
        exhibitionService.unpublishExhibition(id);
        return Result.success();
    }

    @GetMapping("/{id}/share-link")
    public Result<String> getShareLink(@PathVariable Long id) {
        return Result.success(exhibitionService.generateShareLink(id));
    }

    @GetMapping("/share/{token}")
    public Result<ExhibitionVO> getByToken(@PathVariable String token) {
        return Result.success(exhibitionService.getExhibitionByToken(token));
    }

    @PutMapping("/{exhibitionId}/sort")
    public Result<Void> updateSort(@PathVariable Long exhibitionId,
                                   @Valid @RequestBody ExhibitionSortDTO dto) {
        exhibitionService.updateArtworkSort(exhibitionId, dto);
        return Result.success();
    }

    @PostMapping("/{exhibitionId}/artworks")
    public Result<Void> addArtworks(@PathVariable Long exhibitionId,
                                    @RequestBody List<Long> artworkIds) {
        exhibitionService.addArtworks(exhibitionId, artworkIds);
        return Result.success();
    }

    @DeleteMapping("/artworks/{exhibitionArtworkId}")
    public Result<Void> removeArtwork(@PathVariable Long exhibitionArtworkId) {
        exhibitionService.removeArtwork(exhibitionArtworkId);
        return Result.success();
    }

    @PostMapping("/hotspot")
    public Result<Void> recordHotspot(@RequestBody HotspotDTO dto) {
        exhibitionService.recordHotspot(dto);
        return Result.success();
    }

    @PostMapping("/visitor-log")
    public Result<Void> recordVisitorLog(@RequestBody VisitorLogDTO dto) {
        exhibitionService.recordVisitorLog(dto);
        return Result.success();
    }
}
