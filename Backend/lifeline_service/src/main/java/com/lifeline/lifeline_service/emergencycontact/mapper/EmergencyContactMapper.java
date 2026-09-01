package com.lifeline.lifeline_service.emergencycontact.mapper;

import com.lifeline.lifeline_service.emergencycontact.dto.EmergencyContactRequest;
import com.lifeline.lifeline_service.emergencycontact.dto.EmergencyContactResponse;
import com.lifeline.lifeline_service.emergencycontact.entity.EmergencyContact;
import org.springframework.stereotype.Component;

@Component
public class EmergencyContactMapper {

    public EmergencyContact toEntity(EmergencyContactRequest request, Long patientId) {
        return EmergencyContact.builder()
                .patientId(patientId)
                .name(request.getName())
                .relationship(request.getRelationship())
                .otherRelationship(request.getOtherRelationship())
                .phone(request.getPhone())
                .priority(request.getPriority() == null ? 1 : request.getPriority())
                .build();
    }

    public void updateEntity(EmergencyContact contact, EmergencyContactRequest request) {
        contact.setName(request.getName());
        contact.setRelationship(request.getRelationship());
        contact.setOtherRelationship(request.getOtherRelationship());
        contact.setPhone(request.getPhone());
        if (request.getPriority() != null) {
            contact.setPriority(request.getPriority());
        }
    }

    public EmergencyContactResponse toResponse(EmergencyContact contact) {
        return EmergencyContactResponse.builder()
                .contactId(contact.getContactId())
                .patientId(contact.getPatientId())
                .name(contact.getName())
                .relationship(contact.getRelationship())
                .otherRelationship(contact.getOtherRelationship())
                .phone(contact.getPhone())
                .priority(contact.getPriority())
                .createdAt(contact.getCreatedAt())
                .build();
    }
}
