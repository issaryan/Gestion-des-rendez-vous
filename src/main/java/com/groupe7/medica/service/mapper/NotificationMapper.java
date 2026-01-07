package com.groupe7.medica.service.mapper;

import com.groupe7.medica.domain.Notification;
import com.groupe7.medica.domain.Patient;
import com.groupe7.medica.service.dto.NotificationDTO;
import com.groupe7.medica.service.dto.PatientDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Notification} and its DTO {@link NotificationDTO}.
 */
@Mapper(componentModel = "spring")
public interface NotificationMapper extends EntityMapper<NotificationDTO, Notification> {
    @Mapping(target = "patient", source = "patient", qualifiedByName = "patientNom")
    NotificationDTO toDto(Notification s);

    @Named("patientNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    PatientDTO toDtoPatientNom(Patient patient);
}
