package com.groupe7.medica.service.impl;

import com.groupe7.medica.domain.Medecin;
import com.groupe7.medica.repository.MedecinRepository;
import com.groupe7.medica.service.MedecinService;
import com.groupe7.medica.service.dto.MedecinDTO;
import com.groupe7.medica.service.mapper.MedecinMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.groupe7.medica.domain.Medecin}.
 */
@Service
@Transactional
public class MedecinServiceImpl implements MedecinService {

    private static final Logger LOG = LoggerFactory.getLogger(MedecinServiceImpl.class);

    private final MedecinRepository medecinRepository;

    private final MedecinMapper medecinMapper;

    public MedecinServiceImpl(MedecinRepository medecinRepository, MedecinMapper medecinMapper) {
        this.medecinRepository = medecinRepository;
        this.medecinMapper = medecinMapper;
    }

    @Override
    public MedecinDTO save(MedecinDTO medecinDTO) {
        LOG.debug("Request to save Medecin : {}", medecinDTO);
        Medecin medecin = medecinMapper.toEntity(medecinDTO);
        medecin = medecinRepository.save(medecin);
        return medecinMapper.toDto(medecin);
    }

    @Override
    public MedecinDTO update(MedecinDTO medecinDTO) {
        LOG.debug("Request to update Medecin : {}", medecinDTO);
        Medecin medecin = medecinMapper.toEntity(medecinDTO);
        medecin = medecinRepository.save(medecin);
        return medecinMapper.toDto(medecin);
    }

    @Override
    public Optional<MedecinDTO> partialUpdate(MedecinDTO medecinDTO) {
        LOG.debug("Request to partially update Medecin : {}", medecinDTO);

        return medecinRepository
            .findById(medecinDTO.getId())
            .map(existingMedecin -> {
                medecinMapper.partialUpdate(existingMedecin, medecinDTO);

                return existingMedecin;
            })
            .map(medecinRepository::save)
            .map(medecinMapper::toDto);
    }

    public Page<MedecinDTO> findAllWithEagerRelationships(Pageable pageable) {
        return medecinRepository.findAllWithEagerRelationships(pageable).map(medecinMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MedecinDTO> findOne(Long id) {
        LOG.debug("Request to get Medecin : {}", id);
        return medecinRepository.findOneWithEagerRelationships(id).map(medecinMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Medecin : {}", id);
        medecinRepository.deleteById(id);
    }
}
