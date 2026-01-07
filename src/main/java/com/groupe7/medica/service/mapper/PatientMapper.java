package com.groupe7.medica.service.mapper;

import com.groupe7.medica.domain.Patient;
import com.groupe7.medica.domain.User;
import com.groupe7.medica.service.dto.PatientDTO;
import com.groupe7.medica.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Patient} and its DTO {@link PatientDTO}.
 */
@Mapper(componentModel = "spring")
public interface PatientMapper extends EntityMapper<PatientDTO, Patient> {
    @Mapping(target = "internalUser", source = "internalUser", qualifiedByName = "userLogin")
    PatientDTO toDto(Patient s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
