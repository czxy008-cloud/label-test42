package com.gallery.util;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import com.drew.metadata.exif.GpsDirectory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gallery.entity.ArtworkImage;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class ExifUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void extractExifInfo(File file, ArtworkImage image) {
        try {
            Metadata metadata = ImageMetadataReader.readMetadata(file);
            Map<String, Object> exifData = new HashMap<>();

            for (Directory directory : metadata.getDirectories()) {
                Map<String, String> dirData = new HashMap<>();
                directory.getTags().forEach(tag -> {
                    dirData.put(tag.getTagName(), tag.getDescription());
                });
                if (!dirData.isEmpty()) {
                    exifData.put(directory.getName(), dirData);
                }
            }

            ExifIFD0Directory ifd0 = metadata.getFirstDirectoryOfType(ExifIFD0Directory.class);
            if (ifd0 != null) {
                image.setCameraMake(ifd0.getString(ExifIFD0Directory.TAG_MAKE));
                image.setCameraModel(ifd0.getString(ExifIFD0Directory.TAG_MODEL));
            }

            ExifSubIFDDirectory subIfd = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
            if (subIfd != null) {
                image.setLens(subIfd.getString(ExifSubIFDDirectory.TAG_LENS_MODEL));
                image.setFocalLength(subIfd.getString(ExifSubIFDDirectory.TAG_FOCAL_LENGTH));
                image.setAperture(subIfd.getString(ExifSubIFDDirectory.TAG_FNUMBER));
                image.setShutterSpeed(subIfd.getString(ExifSubIFDDirectory.TAG_EXPOSURE_TIME));
                image.setIso(subIfd.getString(ExifSubIFDDirectory.TAG_ISO_EQUIVALENT));

                Date date = subIfd.getDateOriginal();
                if (date != null) {
                    image.setShootTime(LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()));
                }
            }

            GpsDirectory gpsDir = metadata.getFirstDirectoryOfType(GpsDirectory.class);
            if (gpsDir != null && gpsDir.getGeoLocation() != null) {
                image.setGpsLatitude(BigDecimal.valueOf(gpsDir.getGeoLocation().getLatitude()));
                image.setGpsLongitude(BigDecimal.valueOf(gpsDir.getGeoLocation().getLongitude()));
            }

            image.setExifRaw(objectMapper.writeValueAsString(exifData));

        } catch (Exception e) {
            log.warn("提取EXIF信息失败: {}", e.getMessage());
        }
    }
}
