package com.lifeline.lifeline_service.patientaddress.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import com.lifeline.lifeline_service.patientaddress.dto.PatientAddressRequest;
import com.lifeline.lifeline_service.patientaddress.dto.PatientAddressResponse;
import com.lifeline.lifeline_service.patientaddress.entity.PatientAddress;
import com.lifeline.lifeline_service.patientaddress.mapper.PatientAddressMapper;
import com.lifeline.lifeline_service.patientaddress.repository.PatientAddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientAddressService {

    private final PatientAddressRepository addressRepository;
    private final PatientRepository patientRepository;
    private final PatientAddressMapper addressMapper;

    @Transactional(readOnly = true)
    public List<PatientAddressResponse> listForUser(Long userId) {

        Long patientId = resolvePatientId(userId);

        return addressRepository
                .findByPatientIdOrderByIsDefaultDescAddressIdDesc(patientId)
                .stream()
                .map(addressMapper::toResponse)
                .toList();
    }

    @Transactional
    public PatientAddressResponse add(
            Long userId,
            PatientAddressRequest request
    ) {

        Long patientId = resolvePatientId(userId);

        PatientAddress address =
                addressMapper.toEntity(request, patientId);

        if (Boolean.TRUE.equals(address.getIsDefault())) {
            clearExistingDefault(patientId);
        }

        PatientAddress saved =
                addressRepository.save(address);

        return addressMapper.toResponse(saved);
    }

    @Transactional
    public PatientAddressResponse update(
            Long userId,
            Long addressId,
            PatientAddressRequest request
    ) {

        Long patientId = resolvePatientId(userId);

        PatientAddress address =
                addressRepository
                        .findByAddressIdAndPatientId(addressId, patientId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Address not found: " + addressId
                                )
                        );

        addressMapper.updateEntity(address, request);

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            clearExistingDefaultExcept(patientId, addressId);
            address.setIsDefault(true);
        }

        PatientAddress saved =
                addressRepository.save(address);

        return addressMapper.toResponse(saved);
    }

    @Transactional
    public void delete(
            Long userId,
            Long addressId
    ) {

        Long patientId = resolvePatientId(userId);

        PatientAddress address =
                addressRepository
                        .findByAddressIdAndPatientId(addressId, patientId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Address not found: " + addressId
                                )
                        );

        addressRepository.delete(address);
    }

    private void clearExistingDefault(Long patientId) {

        addressRepository
                .findByPatientIdAndIsDefaultTrue(patientId)
                .ifPresent(existing -> {
                    existing.setIsDefault(false);
                    addressRepository.save(existing);
                });
    }

    private void clearExistingDefaultExcept(
            Long patientId,
            Long addressId
    ) {

        addressRepository
                .findByPatientIdAndIsDefaultTrue(patientId)
                .ifPresent(existing -> {

                    if (!existing.getAddressId().equals(addressId)) {
                        existing.setIsDefault(false);
                        addressRepository.save(existing);
                    }
                });
    }

    private Long resolvePatientId(Long userId) {

        return patientRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Patient profile not found for current user"
                        )
                )
                .getPatientId();
    }
}