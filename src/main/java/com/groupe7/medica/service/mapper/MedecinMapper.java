package com.groupe7.medica.service.mapper;

import com.groupe7.medica.domain.Medecin;
import com.groupe7.medica.domain.Specialite;
import com.groupe7.medica.domain.User;
import com.groupe7.medica.service.dto.MedecinDTO;
import com.groupe7.medica.service.dto.SpecialiteDTO;
import com.groupe7.medica.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Medecin} and its DTO {@link MedecinDTO}.
 */
@Mapper(componentModel = "spring")
public interface MedecinMapper extends EntityMapper<MedecinDTO, Medecin> {
    @Mapping(target = "internalUser", source = "internalUser", qualifiedByName = "userLogin")
    @Mapping(target = "specialite", source = "specialite", qualifiedByName = "specialiteNom")
    MedecinDTO toDto(Medecin s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("specialiteNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    SpecialiteDTO toDtoSpecialiteNom(Specialite specialite);
}
