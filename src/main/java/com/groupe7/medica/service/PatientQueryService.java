package com.groupe7.medica.service;

import com.groupe7.medica.domain.*; // for static metamodels
import com.groupe7.medica.domain.Patient;
import com.groupe7.medica.repository.PatientRepository;
import com.groupe7.medica.service.criteria.PatientCriteria;
import com.groupe7.medica.service.dto.PatientDTO;
import com.groupe7.medica.service.mapper.PatientMapper;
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
 * Service for executing complex queries for {@link Patient} entities in the database.
 * The main input is a {@link PatientCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link PatientDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class PatientQueryService extends QueryService<Patient> {

    private static final Logger LOG = LoggerFactory.getLogger(PatientQueryService.class);

    private final PatientRepository patientRepository;

    private final PatientMapper patientMapper;

    public PatientQueryService(PatientRepository patientRepository, PatientMapper patientMapper) {
        this.patientRepository = patientRepository;
        this.patientMapper = patientMapper;
    }

    /**
     * Return a {@link Page} of {@link PatientDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<PatientDTO> findByCriteria(PatientCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Patient> specification = createSpecification(criteria);
        return patientRepository.findAll(specification, page).map(patientMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(PatientCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Patient> specification = createSpecification(criteria);
        return patientRepository.count(specification);
    }

    /**
     * Function to convert {@link PatientCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Patient> createSpecification(PatientCriteria criteria) {
        Specification<Patient> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Patient_.id),
                buildStringSpecification(criteria.getIdentifiant(), Patient_.identifiant),
                buildStringSpecification(criteria.getNom(), Patient_.nom),
                buildStringSpecification(criteria.getPrenom(), Patient_.prenom),
                buildRangeSpecification(criteria.getDateNaissance(), Patient_.dateNaissance),
                buildStringSpecification(criteria.getEmail(), Patient_.email),
                buildStringSpecification(criteria.getTelephone(), Patient_.telephone),
                buildStringSpecification(criteria.getAdresse(), Patient_.adresse),
                buildSpecification(criteria.getInternalUserId(), root -> root.join(Patient_.internalUser, JoinType.LEFT).get(User_.id)),
                buildSpecification(criteria.getRendezVousId(), root -> root.join(Patient_.rendezVous, JoinType.LEFT).get(RendezVous_.id)),
                buildSpecification(criteria.getNotificationId(), root ->
                    root.join(Patient_.notifications, JoinType.LEFT).get(Notification_.id)
                )
            );
        }
        return specification;
    }
}
