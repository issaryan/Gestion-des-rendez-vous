package com.groupe7.medica.service;

import com.groupe7.medica.service.dto.SpecialiteDTO;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link com.groupe7.medica.domain.Specialite}.
 */
public interface SpecialiteService {
    /**
     * Save a specialite.
     *
     * @param specialiteDTO the entity to save.
     * @return the persisted entity.
     */
    SpecialiteDTO save(SpecialiteDTO specialiteDTO);

    /**
     * Updates a specialite.
     *
     * @param specialiteDTO the entity to update.
     * @return the persisted entity.
     */
    SpecialiteDTO update(SpecialiteDTO specialiteDTO);

    /**
     * Partially updates a specialite.
     *
     * @param specialiteDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<SpecialiteDTO> partialUpdate(SpecialiteDTO specialiteDTO);

    /**
     * Get all the specialites.
     *
     * @return the list of entities.
     */
    List<SpecialiteDTO> findAll();

    /**
     * Get the "id" specialite.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<SpecialiteDTO> findOne(Long id);

    /**
     * Delete the "id" specialite.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
