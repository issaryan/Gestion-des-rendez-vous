package com.groupe7.medica.service.mapper;

import com.groupe7.medica.domain.Specialite;
import com.groupe7.medica.service.dto.SpecialiteDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Specialite} and its DTO {@link SpecialiteDTO}.
 */
@Mapper(componentModel = "spring")
public interface SpecialiteMapper extends EntityMapper<SpecialiteDTO, Specialite> {}
