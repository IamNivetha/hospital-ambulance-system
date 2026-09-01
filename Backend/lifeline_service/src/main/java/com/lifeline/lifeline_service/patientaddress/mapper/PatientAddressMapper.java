package com.lifeline.lifeline_service.patientaddress.mapper;

import com.lifeline.lifeline_service.patientaddress.dto.PatientAddressRequest;
import com.lifeline.lifeline_service.patientaddress.dto.PatientAddressResponse;
import com.lifeline.lifeline_service.patientaddress.entity.PatientAddress;
import org.springframework.stereotype.Component;

@Component
public class PatientAddressMapper {

    public PatientAddress toEntity(
            PatientAddressRequest request,
            Long patientId
    ) {
        return PatientAddress.builder()
                .patientId(patientId)
                .label(request.getLabel())
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .door(request.getDoor())
                .street(request.getStreet())
                .area(request.getArea())
                .city(request.getCity())
                .state(request.getState())
                .pinCode(request.getPinCode())
                .landmark(request.getLandmark())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .isDefault(Boolean.TRUE.equals(request.getIsDefault()))
                .build();
    }

    public void updateEntity(
            PatientAddress address,
            PatientAddressRequest request
    ) {
        address.setLabel(request.getLabel());
        address.setFullName(request.getFullName());
        address.setPhone(request.getPhone());
        address.setDoor(request.getDoor());
        address.setStreet(request.getStreet());
        address.setArea(request.getArea());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPinCode(request.getPinCode());
        address.setLandmark(request.getLandmark());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());

        if (request.getIsDefault() != null) {
            address.setIsDefault(request.getIsDefault());
        }
    }

    public PatientAddressResponse toResponse(PatientAddress address) {
        return PatientAddressResponse.builder()
                .addressId(address.getAddressId())
                .patientId(address.getPatientId())
                .label(address.getLabel())
                .fullName(address.getFullName())
                .phone(address.getPhone())
                .door(address.getDoor())
                .street(address.getStreet())
                .area(address.getArea())
                .city(address.getCity())
                .state(address.getState())
                .pinCode(address.getPinCode())
                .landmark(address.getLandmark())
                .latitude(address.getLatitude())
                .longitude(address.getLongitude())
                .isDefault(address.getIsDefault())
                .build();
    }
}