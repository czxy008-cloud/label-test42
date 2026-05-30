package com.gallery.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gallery.entity.Artwork;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArtworkMapper extends BaseMapper<Artwork> {
}
