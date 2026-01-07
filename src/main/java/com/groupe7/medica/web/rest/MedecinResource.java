package com.groupe7.medica.web.rest;

import com.groupe7.medica.repository.MedecinRepository;
import com.groupe7.medica.service.MedecinQueryService;
import com.groupe7.medica.service.MedecinService;
import com.groupe7.medica.service.criteria.MedecinCriteria;
import com.groupe7.medica.service.dto.MedecinDTO;
import com.groupe7.medica.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.groupe7.medica.domain.Medecin}.
 */
@RestController
@RequestMapping("/api/medecins")
public class MedecinResource {

    private static final Logger LOG = LoggerFactory.getLogger(MedecinResource.class);

    private static final String ENTITY_NAME = "medecin";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final MedecinService medecinService;

    private final MedecinRepository medecinRepository;

    private final MedecinQueryService medecinQueryService;

    public MedecinResource(MedecinService medecinService, MedecinRepository medecinRepository, MedecinQueryService medecinQueryService) {
        this.medecinService = medecinService;
        this.medecinRepository = medecinRepository;
        this.medecinQueryService = medecinQueryService;
    }

    /**
     * {@code POST  /medecins} : Create a new medecin.
     *
     * @param medecinDTO the medecinDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new medecinDTO, or with status {@code 400 (Bad Request)} if the medecin has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<MedecinDTO> createMedecin(@Valid @RequestBody MedecinDTO medecinDTO) throws URISyntaxException {
        LOG.debug("REST request to save Medecin : {}", medecinDTO);
        if (medecinDTO.getId() != null) {
            throw new BadRequestAlertException("A new medecin cannot already have an ID", ENTITY_NAME, "idexists");
        }
        medecinDTO = medecinService.save(medecinDTO);
        return ResponseEntity.created(new URI("/api/medecins/" + medecinDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, medecinDTO.getId().toString()))
            .body(medecinDTO);
    }

    /**
     * {@code PUT  /medecins/:id} : Updates an existing medecin.
     *
     * @param id the id of the medecinDTO to save.
     * @param medecinDTO the medecinDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated medecinDTO,
     * or with status {@code 400 (Bad Request)} if the medecinDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the medecinDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<MedecinDTO> updateMedecin(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody MedecinDTO medecinDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Medecin : {}, {}", id, medecinDTO);
        if (medecinDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, medecinDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!medecinRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        medecinDTO = medecinService.update(medecinDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, medecinDTO.getId().toString()))
            .body(medecinDTO);
    }

    /**
     * {@code PATCH  /medecins/:id} : Partial updates given fields of an existing medecin, field will ignore if it is null
     *
     * @param id the id of the medecinDTO to save.
     * @param medecinDTO the medecinDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated medecinDTO,
     * or with status {@code 400 (Bad Request)} if the medecinDTO is not valid,
     * or with status {@code 404 (Not Found)} if the medecinDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the medecinDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<MedecinDTO> partialUpdateMedecin(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody MedecinDTO medecinDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Medecin partially : {}, {}", id, medecinDTO);
        if (medecinDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, medecinDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!medecinRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<MedecinDTO> result = medecinService.partialUpdate(medecinDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, medecinDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /medecins} : get all the medecins.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of medecins in body.
     */
    @GetMapping("")
    public ResponseEntity<List<MedecinDTO>> getAllMedecins(
        MedecinCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Medecins by criteria: {}", criteria);

        Page<MedecinDTO> page = medecinQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /medecins/count} : count all the medecins.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countMedecins(MedecinCriteria criteria) {
        LOG.debug("REST request to count Medecins by criteria: {}", criteria);
        return ResponseEntity.ok().body(medecinQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /medecins/:id} : get the "id" medecin.
     *
     * @param id the id of the medecinDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the medecinDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<MedecinDTO> getMedecin(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Medecin : {}", id);
        Optional<MedecinDTO> medecinDTO = medecinService.findOne(id);
        return ResponseUtil.wrapOrNotFound(medecinDTO);
    }

    /**
     * {@code DELETE  /medecins/:id} : delete the "id" medecin.
     *
     * @param id the id of the medecinDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedecin(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Medecin : {}", id);
        medecinService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
