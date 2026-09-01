package com.lifeline.lifeline_service.emergencycontact.service;

import com.lifeline.lifeline_service.common.exception.ResourceNotFoundException;
import com.lifeline.lifeline_service.emergencycontact.dto.EmergencyContactRequest;
import com.lifeline.lifeline_service.emergencycontact.dto.EmergencyContactResponse;
import com.lifeline.lifeline_service.emergencycontact.entity.EmergencyContact;
import com.lifeline.lifeline_service.emergencycontact.mapper.EmergencyContactMapper;
import com.lifeline.lifeline_service.emergencycontact.repository.EmergencyContactRepository;
import com.lifeline.lifeline_service.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmergencyContactService {

    private final EmergencyContactRepository contactRepository;
    private final PatientRepository patientRepository;
    private final EmergencyContactMapper contactMapper;

    @Transactional(readOnly = true)
    public List<EmergencyContactResponse> listForUser(Long userId) {
        Long patientId = resolvePatientId(userId);
        return contactRepository.findByPatientIdOrderByPriorityAsc(patientId)
                .stream()
                .map(contactMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public EmergencyContactResponse add(Long userId, EmergencyContactRequest request) {
        Long patientId = resolvePatientId(userId);
        EmergencyContact contact = contactMapper.toEntity(request, patientId);
        return contactMapper.toResponse(contactRepository.save(contact));
    }

    @Transactional
    public EmergencyContactResponse update(Long userId, Long contactId, EmergencyContactRequest request) {
        Long patientId = resolvePatientId(userId);
        EmergencyContact contact = contactRepository.findByContactIdAndPatientId(contactId, patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency contact not found: " + contactId));

        contactMapper.updateEntity(contact, request);
        return contactMapper.toResponse(contactRepository.save(contact));
    }

    @Transactional
    public void delete(Long userId, Long contactId) {
        Long patientId = resolvePatientId(userId);
        EmergencyContact contact = contactRepository.findByContactIdAndPatientId(contactId, patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency contact not found: " + contactId));
        contactRepository.delete(contact);
    }

    private Long resolvePatientId(Long userId) {
        return patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for current user"))
                .getPatientId();
    }
}
