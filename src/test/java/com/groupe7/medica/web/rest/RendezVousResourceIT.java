package com.groupe7.medica.web.rest;

import static com.groupe7.medica.domain.RendezVousAsserts.*;
import static com.groupe7.medica.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.groupe7.medica.IntegrationTest;
import com.groupe7.medica.domain.Medecin;
import com.groupe7.medica.domain.Patient;
import com.groupe7.medica.domain.RendezVous;
import com.groupe7.medica.domain.enumeration.StatutRendezVous;
import com.groupe7.medica.repository.RendezVousRepository;
import com.groupe7.medica.service.RendezVousService;
import com.groupe7.medica.service.dto.RendezVousDTO;
import com.groupe7.medica.service.mapper.RendezVousMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link RendezVousResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class RendezVousResourceIT {

    private static final Instant DEFAULT_DATE_HEURE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DATE_HEURE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_MOTIF = "AAAAAAAAAA";
    private static final String UPDATED_MOTIF = "BBBBBBBBBB";

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final StatutRendezVous DEFAULT_STATUT = StatutRendezVous.PLANIFIE;
    private static final StatutRendezVous UPDATED_STATUT = StatutRendezVous.CONFIRME;

    private static final String ENTITY_API_URL = "/api/rendez-vous";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private RendezVousRepository rendezVousRepository;

    @Mock
    private RendezVousRepository rendezVousRepositoryMock;

    @Autowired
    private RendezVousMapper rendezVousMapper;

    @Mock
    private RendezVousService rendezVousServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restRendezVousMockMvc;

    private RendezVous rendezVous;

    private RendezVous insertedRendezVous;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RendezVous createEntity() {
        return new RendezVous().dateHeure(DEFAULT_DATE_HEURE).motif(DEFAULT_MOTIF).notes(DEFAULT_NOTES).statut(DEFAULT_STATUT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RendezVous createUpdatedEntity() {
        return new RendezVous().dateHeure(UPDATED_DATE_HEURE).motif(UPDATED_MOTIF).notes(UPDATED_NOTES).statut(UPDATED_STATUT);
    }

    @BeforeEach
    void initTest() {
        rendezVous = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedRendezVous != null) {
            rendezVousRepository.delete(insertedRendezVous);
            insertedRendezVous = null;
        }
    }

    @Test
    @Transactional
    void createRendezVous() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the RendezVous
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(rendezVous);
        var returnedRendezVousDTO = om.readValue(
            restRendezVousMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVousDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            RendezVousDTO.class
        );

        // Validate the RendezVous in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedRendezVous = rendezVousMapper.toEntity(returnedRendezVousDTO);
        assertRendezVousUpdatableFieldsEquals(returnedRendezVous, getPersistedRendezVous(returnedRendezVous));

        insertedRendezVous = returnedRendezVous;
    }

    @Test
    @Transactional
    void createRendezVousWithExistingId() throws Exception {
        // Create the RendezVous with an existing ID
        rendezVous.setId(1L);
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(rendezVous);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restRendezVousMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVousDTO)))
            .andExpect(status().isBadRequest());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkDateHeureIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        rendezVous.setDateHeure(null);

        // Create the RendezVous, which fails.
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(rendezVous);

        restRendezVousMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVousDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatutIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        rendezVous.setStatut(null);

        // Create the RendezVous, which fails.
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(rendezVous);

        restRendezVousMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVousDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllRendezVous() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(rendezVous.getId().intValue())))
            .andExpect(jsonPath("$.[*].dateHeure").value(hasItem(DEFAULT_DATE_HEURE.toString())))
            .andExpect(jsonPath("$.[*].motif").value(hasItem(DEFAULT_MOTIF)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllRendezVousWithEagerRelationshipsIsEnabled() throws Exception {
        when(rendezVousServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restRendezVousMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(rendezVousServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllRendezVousWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(rendezVousServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restRendezVousMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(rendezVousRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getRendezVous() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get the rendezVous
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL_ID, rendezVous.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(rendezVous.getId().intValue()))
            .andExpect(jsonPath("$.dateHeure").value(DEFAULT_DATE_HEURE.toString()))
            .andExpect(jsonPath("$.motif").value(DEFAULT_MOTIF))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES))
            .andExpect(jsonPath("$.statut").value(DEFAULT_STATUT.toString()));
    }

    @Test
    @Transactional
    void getRendezVousByIdFiltering() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        Long id = rendezVous.getId();

        defaultRendezVousFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultRendezVousFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultRendezVousFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllRendezVousByDateHeureIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where dateHeure equals to
        defaultRendezVousFiltering("dateHeure.equals=" + DEFAULT_DATE_HEURE, "dateHeure.equals=" + UPDATED_DATE_HEURE);
    }

    @Test
    @Transactional
    void getAllRendezVousByDateHeureIsInShouldWork() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where dateHeure in
        defaultRendezVousFiltering("dateHeure.in=" + DEFAULT_DATE_HEURE + "," + UPDATED_DATE_HEURE, "dateHeure.in=" + UPDATED_DATE_HEURE);
    }

    @Test
    @Transactional
    void getAllRendezVousByDateHeureIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where dateHeure is not null
        defaultRendezVousFiltering("dateHeure.specified=true", "dateHeure.specified=false");
    }

    @Test
    @Transactional
    void getAllRendezVousByMotifIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where motif equals to
        defaultRendezVousFiltering("motif.equals=" + DEFAULT_MOTIF, "motif.equals=" + UPDATED_MOTIF);
    }

    @Test
    @Transactional
    void getAllRendezVousByMotifIsInShouldWork() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where motif in
        defaultRendezVousFiltering("motif.in=" + DEFAULT_MOTIF + "," + UPDATED_MOTIF, "motif.in=" + UPDATED_MOTIF);
    }

    @Test
    @Transactional
    void getAllRendezVousByMotifIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where motif is not null
        defaultRendezVousFiltering("motif.specified=true", "motif.specified=false");
    }

    @Test
    @Transactional
    void getAllRendezVousByMotifContainsSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where motif contains
        defaultRendezVousFiltering("motif.contains=" + DEFAULT_MOTIF, "motif.contains=" + UPDATED_MOTIF);
    }

    @Test
    @Transactional
    void getAllRendezVousByMotifNotContainsSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where motif does not contain
        defaultRendezVousFiltering("motif.doesNotContain=" + UPDATED_MOTIF, "motif.doesNotContain=" + DEFAULT_MOTIF);
    }

    @Test
    @Transactional
    void getAllRendezVousByStatutIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where statut equals to
        defaultRendezVousFiltering("statut.equals=" + DEFAULT_STATUT, "statut.equals=" + UPDATED_STATUT);
    }

    @Test
    @Transactional
    void getAllRendezVousByStatutIsInShouldWork() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where statut in
        defaultRendezVousFiltering("statut.in=" + DEFAULT_STATUT + "," + UPDATED_STATUT, "statut.in=" + UPDATED_STATUT);
    }

    @Test
    @Transactional
    void getAllRendezVousByStatutIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        // Get all the rendezVousList where statut is not null
        defaultRendezVousFiltering("statut.specified=true", "statut.specified=false");
    }

    @Test
    @Transactional
    void getAllRendezVousByMedecinIsEqualToSomething() throws Exception {
        Medecin medecin;
        if (TestUtil.findAll(em, Medecin.class).isEmpty()) {
            rendezVousRepository.saveAndFlush(rendezVous);
            medecin = MedecinResourceIT.createEntity();
        } else {
            medecin = TestUtil.findAll(em, Medecin.class).get(0);
        }
        em.persist(medecin);
        em.flush();
        rendezVous.setMedecin(medecin);
        rendezVousRepository.saveAndFlush(rendezVous);
        Long medecinId = medecin.getId();
        // Get all the rendezVousList where medecin equals to medecinId
        defaultRendezVousShouldBeFound("medecinId.equals=" + medecinId);

        // Get all the rendezVousList where medecin equals to (medecinId + 1)
        defaultRendezVousShouldNotBeFound("medecinId.equals=" + (medecinId + 1));
    }

    @Test
    @Transactional
    void getAllRendezVousByPatientIsEqualToSomething() throws Exception {
        Patient patient;
        if (TestUtil.findAll(em, Patient.class).isEmpty()) {
            rendezVousRepository.saveAndFlush(rendezVous);
            patient = PatientResourceIT.createEntity();
        } else {
            patient = TestUtil.findAll(em, Patient.class).get(0);
        }
        em.persist(patient);
        em.flush();
        rendezVous.setPatient(patient);
        rendezVousRepository.saveAndFlush(rendezVous);
        Long patientId = patient.getId();
        // Get all the rendezVousList where patient equals to patientId
        defaultRendezVousShouldBeFound("patientId.equals=" + patientId);

        // Get all the rendezVousList where patient equals to (patientId + 1)
        defaultRendezVousShouldNotBeFound("patientId.equals=" + (patientId + 1));
    }

    private void defaultRendezVousFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultRendezVousShouldBeFound(shouldBeFound);
        defaultRendezVousShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultRendezVousShouldBeFound(String filter) throws Exception {
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(rendezVous.getId().intValue())))
            .andExpect(jsonPath("$.[*].dateHeure").value(hasItem(DEFAULT_DATE_HEURE.toString())))
            .andExpect(jsonPath("$.[*].motif").value(hasItem(DEFAULT_MOTIF)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())));

        // Check, that the count call also returns 1
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultRendezVousShouldNotBeFound(String filter) throws Exception {
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restRendezVousMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingRendezVous() throws Exception {
        // Get the rendezVous
        restRendezVousMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingRendezVous() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the rendezVous
        RendezVous updatedRendezVous = rendezVousRepository.findById(rendezVous.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedRendezVous are not directly saved in db
        em.detach(updatedRendezVous);
        updatedRendezVous.dateHeure(UPDATED_DATE_HEURE).motif(UPDATED_MOTIF).notes(UPDATED_NOTES).statut(UPDATED_STATUT);
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(updatedRendezVous);

        restRendezVousMockMvc
            .perform(
                put(ENTITY_API_URL_ID, rendezVousDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(rendezVousDTO))
            )
            .andExpect(status().isOk());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedRendezVousToMatchAllProperties(updatedRendezVous);
    }

    @Test
    @Transactional
    void putNonExistingRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // Create the RendezVous
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(rendezVous);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(
                put(ENTITY_API_URL_ID, rendezVousDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(rendezVousDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // Create the RendezVous
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(rendezVous);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(rendezVousDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // Create the RendezVous
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(rendezVous);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(rendezVousDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateRendezVousWithPatch() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the rendezVous using partial update
        RendezVous partialUpdatedRendezVous = new RendezVous();
        partialUpdatedRendezVous.setId(rendezVous.getId());

        partialUpdatedRendezVous.notes(UPDATED_NOTES).statut(UPDATED_STATUT);

        restRendezVousMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRendezVous.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedRendezVous))
            )
            .andExpect(status().isOk());

        // Validate the RendezVous in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertRendezVousUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedRendezVous, rendezVous),
            getPersistedRendezVous(rendezVous)
        );
    }

    @Test
    @Transactional
    void fullUpdateRendezVousWithPatch() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the rendezVous using partial update
        RendezVous partialUpdatedRendezVous = new RendezVous();
        partialUpdatedRendezVous.setId(rendezVous.getId());

        partialUpdatedRendezVous.dateHeure(UPDATED_DATE_HEURE).motif(UPDATED_MOTIF).notes(UPDATED_NOTES).statut(UPDATED_STATUT);

        restRendezVousMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRendezVous.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedRendezVous))
            )
            .andExpect(status().isOk());

        // Validate the RendezVous in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertRendezVousUpdatableFieldsEquals(partialUpdatedRendezVous, getPersistedRendezVous(partialUpdatedRendezVous));
    }

    @Test
    @Transactional
    void patchNonExistingRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // Create the RendezVous
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(rendezVous);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, rendezVousDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(rendezVousDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // Create the RendezVous
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(rendezVous);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(rendezVousDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamRendezVous() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        rendezVous.setId(longCount.incrementAndGet());

        // Create the RendezVous
        RendezVousDTO rendezVousDTO = rendezVousMapper.toDto(rendezVous);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRendezVousMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(rendezVousDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the RendezVous in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteRendezVous() throws Exception {
        // Initialize the database
        insertedRendezVous = rendezVousRepository.saveAndFlush(rendezVous);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the rendezVous
        restRendezVousMockMvc
            .perform(delete(ENTITY_API_URL_ID, rendezVous.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return rendezVousRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected RendezVous getPersistedRendezVous(RendezVous rendezVous) {
        return rendezVousRepository.findById(rendezVous.getId()).orElseThrow();
    }

    protected void assertPersistedRendezVousToMatchAllProperties(RendezVous expectedRendezVous) {
        assertRendezVousAllPropertiesEquals(expectedRendezVous, getPersistedRendezVous(expectedRendezVous));
    }

    protected void assertPersistedRendezVousToMatchUpdatableProperties(RendezVous expectedRendezVous) {
        assertRendezVousAllUpdatablePropertiesEquals(expectedRendezVous, getPersistedRendezVous(expectedRendezVous));
    }
}
