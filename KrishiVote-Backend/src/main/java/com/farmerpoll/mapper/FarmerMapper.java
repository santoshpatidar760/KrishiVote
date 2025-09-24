package com.farmerpoll.mapper;

import com.farmerpoll.dto.request.auth.FarmerRegisterRequest;
import com.farmerpoll.dto.request.farmer.UpdateFarmerRequest;
import com.farmerpoll.dto.response.farmer.FarmerResponse;
import com.farmerpoll.dto.response.farmer.FarmerListResponse;
import com.farmerpoll.entity.Farmer;
import com.farmerpoll.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class FarmerMapper {

    /**
     * Convert Farmer entity to FarmerResponse DTO
     */
    public FarmerResponse toFarmerResponse(Farmer farmer) {
        if (farmer == null) {
            return null;
        }

        FarmerResponse response = new FarmerResponse();
        response.setFarmerId(farmer.getId());
        response.setUserId(farmer.getUser().getId());
        response.setUsername(farmer.getUser().getUsername());
        response.setEmail(farmer.getUser().getEmail());
        response.setFullName(farmer.getUser().getFullName());
        response.setPhoneNumber(farmer.getUser().getPhoneNumber());
        response.setAvatar(farmer.getUser().getAvatar());

        response.setFarmName(farmer.getFarmName());
        response.setLocation(farmer.getLocation());
        response.setState(farmer.getState());
        response.setDistrict(farmer.getDistrict());
        response.setPincode(farmer.getPincode());
        response.setFarmSize(farmer.getFarmSize());
        response.setFarmSizeUnit(farmer.getFarmSizeUnit());
        response.setYearsOfExperience(farmer.getYearsOfExperience());
        response.setPrimaryCrops(farmer.getPrimaryCrops());
        response.setFarmingType(farmer.getFarmingType());
        response.setIrrigationType(farmer.getIrrigationType());
        response.setAadharNumber(farmer.getAadharNumber());
        response.setRegistrationNumber(farmer.getRegistrationNumber());
        response.setVerificationDocument(farmer.getVerificationDocument());
        response.setStatus(farmer.getStatus());
        response.setVerifiedBy(farmer.getVerifiedBy());
        response.setVerifiedAt(farmer.getVerifiedAt());
        response.setRejectionReason(farmer.getRejectionReason());
        response.setCreatedAt(farmer.getCreatedAt());
        response.setUpdatedAt(farmer.getUpdatedAt());

        return response;
    }

    /**
     * Convert Farmer entity to FarmerListResponse DTO
     */
    public FarmerListResponse toFarmerListResponse(Farmer farmer) {
        if (farmer == null) {
            return null;
        }

        FarmerListResponse response = new FarmerListResponse();
        response.setFarmerId(farmer.getId());
        response.setFullName(farmer.getUser().getFullName());
        response.setEmail(farmer.getUser().getEmail());
        response.setFarmName(farmer.getFarmName());
        response.setLocation(farmer.getLocation());
        response.setState(farmer.getState());
        response.setDistrict(farmer.getDistrict());
        response.setFarmSize(farmer.getFarmSize());
        response.setFarmSizeUnit(farmer.getFarmSizeUnit());
        response.setYearsOfExperience(farmer.getYearsOfExperience());
        response.setStatus(farmer.getStatus());
        response.setCreatedAt(farmer.getCreatedAt());

        return response;
    }

    /**
     * Convert FarmerRegisterRequest to Farmer entity
     */
    public Farmer toFarmer(FarmerRegisterRequest request, User user) {
        if (request == null || user == null) {
            return null;
        }

        Farmer farmer = new Farmer();
        farmer.setUser(user);
        farmer.setFarmName(request.getFarmName());
        farmer.setLocation(request.getLocation());
        farmer.setState(request.getState());
        farmer.setDistrict(request.getDistrict());
        farmer.setPincode(request.getPincode());
        farmer.setFarmSize(request.getFarmSize());
        farmer.setFarmSizeUnit(request.getFarmSizeUnit());
        farmer.setYearsOfExperience(request.getYearsOfExperience());
        farmer.setPrimaryCrops(request.getPrimaryCrops());
        farmer.setFarmingType(request.getFarmingType());
        farmer.setIrrigationType(request.getIrrigationType());
        farmer.setAadharNumber(request.getAadharNumber());
        farmer.setRegistrationNumber(request.getRegistrationNumber());
        farmer.setStatus(com.farmerpoll.enums.FarmerStatus.PENDING);

        return farmer;
    }

    /**
     * Update Farmer entity from UpdateFarmerRequest
     */
    public void updateFarmerFromRequest(Farmer farmer, UpdateFarmerRequest request) {
        if (farmer == null || request == null) {
            return;
        }

        if (request.getFarmName() != null) {
            farmer.setFarmName(request.getFarmName());
        }
        if (request.getLocation() != null) {
            farmer.setLocation(request.getLocation());
        }
        if (request.getState() != null) {
            farmer.setState(request.getState());
        }
        if (request.getDistrict() != null) {
            farmer.setDistrict(request.getDistrict());
        }
        if (request.getPincode() != null) {
            farmer.setPincode(request.getPincode());
        }
        if (request.getFarmSize() != null) {
            farmer.setFarmSize(request.getFarmSize());
        }
        if (request.getFarmSizeUnit() != null) {
            farmer.setFarmSizeUnit(request.getFarmSizeUnit());
        }
        if (request.getYearsOfExperience() != null) {
            farmer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getPrimaryCrops() != null) {
            farmer.setPrimaryCrops(request.getPrimaryCrops());
        }
        if (request.getFarmingType() != null) {
            farmer.setFarmingType(request.getFarmingType());
        }
        if (request.getIrrigationType() != null) {
            farmer.setIrrigationType(request.getIrrigationType());
        }
    }

    /**
     * Convert list of Farmer entities to list of FarmerResponse DTOs
     */
    public List<FarmerResponse> toFarmerResponseList(List<Farmer> farmers) {
        if (farmers == null) {
            return null;
        }

        return farmers.stream()
                .map(this::toFarmerResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert list of Farmer entities to list of FarmerListResponse DTOs
     */
    public List<FarmerListResponse> toFarmerListResponseList(List<Farmer> farmers) {
        if (farmers == null) {
            return null;
        }

        return farmers.stream()
                .map(this::toFarmerListResponse)
                .collect(Collectors.toList());
    }
}
