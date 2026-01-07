package com.groupe7.medica.service.mapper;

import com.groupe7.medica.domain.Medecin;
import com.groupe7.medica.domain.Patient;
import com.groupe7.medica.domain.RendezVous;
import com.groupe7.medica.service.dto.MedecinDTO;
import com.groupe7.medica.service.dto.PatientDTO;
import com.groupe7.medica.service.dto.RendezVousDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link RendezVous} and its DTO {@link RendezVousDTO}.
 */
@Mapper(componentModel = "spring")
public interface RendezVousMapper extends EntityMapper<RendezVousDTO, RendezVous> {
    @Mapping(target = "medecin", source = "medecin", qualifiedByName = "medecinNom")
    @Mapping(target = "patient", source = "patient", qualifiedByName = "patientNom")
    RendezVousDTO toDto(RendezVous s);

    @Named("medecinNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    MedecinDTO toDtoMedecinNom(Medecin medecin);

    @Named("patientNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    PatientDTO toDtoPatientNom(Patient patient);
}
