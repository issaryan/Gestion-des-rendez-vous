package com.groupe7.medica.service;

import com.groupe7.medica.domain.*; // for static metamodels
import com.groupe7.medica.domain.Medecin;
import com.groupe7.medica.repository.MedecinRepository;
import com.groupe7.medica.service.criteria.MedecinCriteria;
import com.groupe7.medica.service.dto.MedecinDTO;
import com.groupe7.medica.service.mapper.MedecinMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Medecin} entities in the database.
 * The main input is a {@link MedecinCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link MedecinDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class MedecinQueryService extends QueryService<Medecin> {

    private static final Logger LOG = LoggerFactory.getLogger(MedecinQueryService.class);

    private final MedecinRepository medecinRepository;

    private final MedecinMapper medecinMapper;

    public MedecinQueryService(MedecinRepository medecinRepository, MedecinMapper medecinMapper) {
        this.medecinRepository = medecinRepository;
        this.medecinMapper = medecinMapper;
    }

    /**
     * Return a {@link Page} of {@link MedecinDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<MedecinDTO> findByCriteria(MedecinCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Medecin> specification = createSpecification(criteria);
        return medecinRepository.findAll(specification, page).map(medecinMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(MedecinCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Medecin> specification = createSpecification(criteria);
        return medecinRepository.count(specification);
    }

    /**
     * Function to convert {@link MedecinCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Medecin> createSpecification(MedecinCriteria criteria) {
        Specification<Medecin> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Medecin_.id),
                buildStringSpecification(criteria.getMatricule(), Medecin_.matricule),
                buildStringSpecification(criteria.getNom(), Medecin_.nom),
                buildStringSpecification(criteria.getPrenom(), Medecin_.prenom),
                buildStringSpecification(criteria.getTelephone(), Medecin_.telephone),
                buildStringSpecification(criteria.getEmail(), Medecin_.email),
                buildSpecification(criteria.getInternalUserId(), root -> root.join(Medecin_.internalUser, JoinType.LEFT).get(User_.id)),
                buildSpecification(criteria.getRendezVousId(), root -> root.join(Medecin_.rendezVous, JoinType.LEFT).get(RendezVous_.id)),
                buildSpecification(criteria.getSpecialiteId(), root -> root.join(Medecin_.specialite, JoinType.LEFT).get(Specialite_.id))
            );
        }
        return specification;
    }
}
