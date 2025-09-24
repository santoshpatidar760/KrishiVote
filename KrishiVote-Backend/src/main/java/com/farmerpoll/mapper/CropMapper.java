package com.farmerpoll.mapper;

import com.farmerpoll.dto.request.crop.CreateCropRequest;
import com.farmerpoll.dto.request.crop.UpdateCropRequest;
import com.farmerpoll.dto.response.crop.CropResponse;
import com.farmerpoll.dto.response.crop.CropListResponse;
import com.farmerpoll.entity.Crop;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CropMapper {

    /**
     * Convert Crop entity to CropResponse DTO
     */
    public CropResponse toCropResponse(Crop crop) {
        if (crop == null) {
            return null;
        }

        CropResponse response = new CropResponse();
        response.setId(crop.getId());
        response.setName(crop.getName());
        response.setScientificName(crop.getScientificName());
        response.setDescription(crop.getDescription());
        response.setCategory(crop.getCategory());
        response.setSeason(crop.getSeason());
        response.setWaterRequirement(crop.getWaterRequirement());
        response.setGrowthPeriodDays(crop.getGrowthPeriodDays());
        response.setSuitableRegions(crop.getSuitableRegions());
        response.setImageUrl(crop.getImageUrl());
        response.setIsActive(crop.getIsActive());
        response.setIsFeatured(crop.getIsFeatured());
        response.setPopularityScore(crop.getPopularityScore());
        response.setCreatedAt(crop.getCreatedAt());
        response.setUpdatedAt(crop.getUpdatedAt());

        return response;
    }

    /**
     * Convert Crop entity to CropListResponse DTO
     */
    public CropListResponse toCropListResponse(Crop crop) {
        if (crop == null) {
            return null;
        }

        CropListResponse response = new CropListResponse();
        response.setId(crop.getId());
        response.setName(crop.getName());
        response.setDescription(crop.getDescription());
        response.setCategory(crop.getCategory());
        response.setSeason(crop.getSeason());
        response.setWaterRequirement(crop.getWaterRequirement());
        response.setGrowthPeriodDays(crop.getGrowthPeriodDays());
        response.setImageUrl(crop.getImageUrl());
        response.setIsActive(crop.getIsActive());
        response.setIsFeatured(crop.getIsFeatured());
        response.setPopularityScore(crop.getPopularityScore());

        return response;
    }

    /**
     * Convert CreateCropRequest to Crop entity
     */
    public Crop toCrop(CreateCropRequest request) {
        if (request == null) {
            return null;
        }

        Crop crop = new Crop();
        crop.setName(request.getName());
        crop.setScientificName(request.getScientificName());
        crop.setDescription(request.getDescription());
        crop.setCategory(request.getCategory());
        crop.setSeason(request.getSeason());
        crop.setWaterRequirement(request.getWaterRequirement());
        crop.setGrowthPeriodDays(request.getGrowthPeriodDays());
        crop.setSuitableRegions(request.getSuitableRegions());
        crop.setIsActive(true);
        crop.setIsFeatured(false);
        crop.setPopularityScore(0);

        return crop;
    }

    /**
     * Update Crop entity from UpdateCropRequest
     */
    public void updateCropFromRequest(Crop crop, UpdateCropRequest request) {
        if (crop == null || request == null) {
            return;
        }

        if (request.getName() != null) {
            crop.setName(request.getName());
        }
        if (request.getScientificName() != null) {
            crop.setScientificName(request.getScientificName());
        }
        if (request.getDescription() != null) {
            crop.setDescription(request.getDescription());
        }
        if (request.getCategory() != null) {
            crop.setCategory(request.getCategory());
        }
        if (request.getSeason() != null) {
            crop.setSeason(request.getSeason());
        }
        if (request.getWaterRequirement() != null) {
            crop.setWaterRequirement(request.getWaterRequirement());
        }
        if (request.getGrowthPeriodDays() != null) {
            crop.setGrowthPeriodDays(request.getGrowthPeriodDays());
        }
        if (request.getSuitableRegions() != null) {
            crop.setSuitableRegions(request.getSuitableRegions());
        }
    }

    /**
     * Convert list of Crop entities to list of CropResponse DTOs
     */
    public List<CropResponse> toCropResponseList(List<Crop> crops) {
        if (crops == null) {
            return null;
        }

        return crops.stream()
                .map(this::toCropResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert list of Crop entities to list of CropListResponse DTOs
     */
    public List<CropListResponse> toCropListResponseList(List<Crop> crops) {
        if (crops == null) {
            return null;
        }

        return crops.stream()
                .map(this::toCropListResponse)
                .collect(Collectors.toList());
    }
}
