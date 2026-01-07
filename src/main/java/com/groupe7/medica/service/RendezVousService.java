package com.groupe7.medica.service;

import com.groupe7.medica.service.dto.RendezVousDTO;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service Interface for managing {@link com.groupe7.medica.domain.RendezVous}.
 */
public interface RendezVousService {
    /**
     * Save a rendezVous.
     *
     * @param rendezVousDTO the entity to save.
     * @return the persisted entity.
     */
    RendezVousDTO save(RendezVousDTO rendezVousDTO);

    /**
     * Updates a rendezVous.
     *
     * @param rendezVousDTO the entity to update.
     * @return the persisted entity.
     */
    RendezVousDTO update(RendezVousDTO rendezVousDTO);

    /**
     * Partially updates a rendezVous.
     *
     * @param rendezVousDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<RendezVousDTO> partialUpdate(RendezVousDTO rendezVousDTO);

    /**
     * Get all the rendezVous with eager load of many-to-many relationships.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Page<RendezVousDTO> findAllWithEagerRelationships(Pageable pageable);

    /**
     * Get the "id" rendezVous.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<RendezVousDTO> findOne(Long id);

    /**
     * Delete the "id" rendezVous.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
