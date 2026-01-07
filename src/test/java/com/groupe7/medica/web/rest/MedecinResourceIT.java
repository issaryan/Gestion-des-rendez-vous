package com.groupe7.medica.web.rest;

import static com.groupe7.medica.domain.MedecinAsserts.*;
import static com.groupe7.medica.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.groupe7.medica.IntegrationTest;
import com.groupe7.medica.domain.Medecin;
import com.groupe7.medica.domain.Specialite;
import com.groupe7.medica.domain.User;
import com.groupe7.medica.repository.MedecinRepository;
import com.groupe7.medica.repository.UserRepository;
import com.groupe7.medica.service.MedecinService;
import com.groupe7.medica.service.dto.MedecinDTO;
import com.groupe7.medica.service.mapper.MedecinMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link MedecinResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class MedecinResourceIT {

    private static final String DEFAULT_MATRICULE = "AAAAAAAAAA";
    private static final String UPDATED_MATRICULE = "BBBBBBBBBB";

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_PRENOM = "AAAAAAAAAA";
    private static final String UPDATED_PRENOM = "BBBBBBBBBB";

    private static final String DEFAULT_TELEPHONE = "AAAAAAAAAA";
    private static final String UPDATED_TELEPHONE = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "A9@j9y.'yL";
    private static final String UPDATED_EMAIL = "U1gses@'Xa.~m#";

    private static final String ENTITY_API_URL = "/api/medecins";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private MedecinRepository medecinRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private MedecinRepository medecinRepositoryMock;

    @Autowired
    private MedecinMapper medecinMapper;

    @Mock
    private MedecinService medecinServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restMedecinMockMvc;

    private Medecin medecin;

    private Medecin insertedMedecin;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Medecin createEntity() {
        return new Medecin()
            .matricule(DEFAULT_MATRICULE)
            .nom(DEFAULT_NOM)
            .prenom(DEFAULT_PRENOM)
            .telephone(DEFAULT_TELEPHONE)
            .email(DEFAULT_EMAIL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Medecin createUpdatedEntity() {
        return new Medecin()
            .matricule(UPDATED_MATRICULE)
            .nom(UPDATED_NOM)
            .prenom(UPDATED_PRENOM)
            .telephone(UPDATED_TELEPHONE)
            .email(UPDATED_EMAIL);
    }

    @BeforeEach
    void initTest() {
        medecin = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedMedecin != null) {
            medecinRepository.delete(insertedMedecin);
            insertedMedecin = null;
        }
    }

    @Test
    @Transactional
    void createMedecin() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Medecin
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);
        var returnedMedecinDTO = om.readValue(
            restMedecinMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecinDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            MedecinDTO.class
        );

        // Validate the Medecin in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedMedecin = medecinMapper.toEntity(returnedMedecinDTO);
        assertMedecinUpdatableFieldsEquals(returnedMedecin, getPersistedMedecin(returnedMedecin));

        insertedMedecin = returnedMedecin;
    }

    @Test
    @Transactional
    void createMedecinWithExistingId() throws Exception {
        // Create the Medecin with an existing ID
        medecin.setId(1L);
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecinDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkMatriculeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        medecin.setMatricule(null);

        // Create the Medecin, which fails.
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecinDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        medecin.setNom(null);

        // Create the Medecin, which fails.
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecinDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPrenomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        medecin.setPrenom(null);

        // Create the Medecin, which fails.
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecinDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTelephoneIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        medecin.setTelephone(null);

        // Create the Medecin, which fails.
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecinDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        medecin.setEmail(null);

        // Create the Medecin, which fails.
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        restMedecinMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecinDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllMedecins() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(medecin.getId().intValue())))
            .andExpect(jsonPath("$.[*].matricule").value(hasItem(DEFAULT_MATRICULE)))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].prenom").value(hasItem(DEFAULT_PRENOM)))
            .andExpect(jsonPath("$.[*].telephone").value(hasItem(DEFAULT_TELEPHONE)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMedecinsWithEagerRelationshipsIsEnabled() throws Exception {
        when(medecinServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restMedecinMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(medecinServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMedecinsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(medecinServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restMedecinMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(medecinRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getMedecin() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get the medecin
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL_ID, medecin.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(medecin.getId().intValue()))
            .andExpect(jsonPath("$.matricule").value(DEFAULT_MATRICULE))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.prenom").value(DEFAULT_PRENOM))
            .andExpect(jsonPath("$.telephone").value(DEFAULT_TELEPHONE))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL));
    }

    @Test
    @Transactional
    void getMedecinsByIdFiltering() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        Long id = medecin.getId();

        defaultMedecinFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultMedecinFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultMedecinFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllMedecinsByMatriculeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where matricule equals to
        defaultMedecinFiltering("matricule.equals=" + DEFAULT_MATRICULE, "matricule.equals=" + UPDATED_MATRICULE);
    }

    @Test
    @Transactional
    void getAllMedecinsByMatriculeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where matricule in
        defaultMedecinFiltering("matricule.in=" + DEFAULT_MATRICULE + "," + UPDATED_MATRICULE, "matricule.in=" + UPDATED_MATRICULE);
    }

    @Test
    @Transactional
    void getAllMedecinsByMatriculeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where matricule is not null
        defaultMedecinFiltering("matricule.specified=true", "matricule.specified=false");
    }

    @Test
    @Transactional
    void getAllMedecinsByMatriculeContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where matricule contains
        defaultMedecinFiltering("matricule.contains=" + DEFAULT_MATRICULE, "matricule.contains=" + UPDATED_MATRICULE);
    }

    @Test
    @Transactional
    void getAllMedecinsByMatriculeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where matricule does not contain
        defaultMedecinFiltering("matricule.doesNotContain=" + UPDATED_MATRICULE, "matricule.doesNotContain=" + DEFAULT_MATRICULE);
    }

    @Test
    @Transactional
    void getAllMedecinsByNomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where nom equals to
        defaultMedecinFiltering("nom.equals=" + DEFAULT_NOM, "nom.equals=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByNomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where nom in
        defaultMedecinFiltering("nom.in=" + DEFAULT_NOM + "," + UPDATED_NOM, "nom.in=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByNomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where nom is not null
        defaultMedecinFiltering("nom.specified=true", "nom.specified=false");
    }

    @Test
    @Transactional
    void getAllMedecinsByNomContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where nom contains
        defaultMedecinFiltering("nom.contains=" + DEFAULT_NOM, "nom.contains=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByNomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where nom does not contain
        defaultMedecinFiltering("nom.doesNotContain=" + UPDATED_NOM, "nom.doesNotContain=" + DEFAULT_NOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByPrenomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where prenom equals to
        defaultMedecinFiltering("prenom.equals=" + DEFAULT_PRENOM, "prenom.equals=" + UPDATED_PRENOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByPrenomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where prenom in
        defaultMedecinFiltering("prenom.in=" + DEFAULT_PRENOM + "," + UPDATED_PRENOM, "prenom.in=" + UPDATED_PRENOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByPrenomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where prenom is not null
        defaultMedecinFiltering("prenom.specified=true", "prenom.specified=false");
    }

    @Test
    @Transactional
    void getAllMedecinsByPrenomContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where prenom contains
        defaultMedecinFiltering("prenom.contains=" + DEFAULT_PRENOM, "prenom.contains=" + UPDATED_PRENOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByPrenomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where prenom does not contain
        defaultMedecinFiltering("prenom.doesNotContain=" + UPDATED_PRENOM, "prenom.doesNotContain=" + DEFAULT_PRENOM);
    }

    @Test
    @Transactional
    void getAllMedecinsByTelephoneIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where telephone equals to
        defaultMedecinFiltering("telephone.equals=" + DEFAULT_TELEPHONE, "telephone.equals=" + UPDATED_TELEPHONE);
    }

    @Test
    @Transactional
    void getAllMedecinsByTelephoneIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where telephone in
        defaultMedecinFiltering("telephone.in=" + DEFAULT_TELEPHONE + "," + UPDATED_TELEPHONE, "telephone.in=" + UPDATED_TELEPHONE);
    }

    @Test
    @Transactional
    void getAllMedecinsByTelephoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where telephone is not null
        defaultMedecinFiltering("telephone.specified=true", "telephone.specified=false");
    }

    @Test
    @Transactional
    void getAllMedecinsByTelephoneContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where telephone contains
        defaultMedecinFiltering("telephone.contains=" + DEFAULT_TELEPHONE, "telephone.contains=" + UPDATED_TELEPHONE);
    }

    @Test
    @Transactional
    void getAllMedecinsByTelephoneNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where telephone does not contain
        defaultMedecinFiltering("telephone.doesNotContain=" + UPDATED_TELEPHONE, "telephone.doesNotContain=" + DEFAULT_TELEPHONE);
    }

    @Test
    @Transactional
    void getAllMedecinsByEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where email equals to
        defaultMedecinFiltering("email.equals=" + DEFAULT_EMAIL, "email.equals=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllMedecinsByEmailIsInShouldWork() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where email in
        defaultMedecinFiltering("email.in=" + DEFAULT_EMAIL + "," + UPDATED_EMAIL, "email.in=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllMedecinsByEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where email is not null
        defaultMedecinFiltering("email.specified=true", "email.specified=false");
    }

    @Test
    @Transactional
    void getAllMedecinsByEmailContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where email contains
        defaultMedecinFiltering("email.contains=" + DEFAULT_EMAIL, "email.contains=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllMedecinsByEmailNotContainsSomething() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        // Get all the medecinList where email does not contain
        defaultMedecinFiltering("email.doesNotContain=" + UPDATED_EMAIL, "email.doesNotContain=" + DEFAULT_EMAIL);
    }

    @Test
    @Transactional
    void getAllMedecinsByInternalUserIsEqualToSomething() throws Exception {
        User internalUser;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            medecinRepository.saveAndFlush(medecin);
            internalUser = UserResourceIT.createEntity();
        } else {
            internalUser = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(internalUser);
        em.flush();
        medecin.setInternalUser(internalUser);
        medecinRepository.saveAndFlush(medecin);
        Long internalUserId = internalUser.getId();
        // Get all the medecinList where internalUser equals to internalUserId
        defaultMedecinShouldBeFound("internalUserId.equals=" + internalUserId);

        // Get all the medecinList where internalUser equals to (internalUserId + 1)
        defaultMedecinShouldNotBeFound("internalUserId.equals=" + (internalUserId + 1));
    }

    @Test
    @Transactional
    void getAllMedecinsBySpecialiteIsEqualToSomething() throws Exception {
        Specialite specialite;
        if (TestUtil.findAll(em, Specialite.class).isEmpty()) {
            medecinRepository.saveAndFlush(medecin);
            specialite = SpecialiteResourceIT.createEntity();
        } else {
            specialite = TestUtil.findAll(em, Specialite.class).get(0);
        }
        em.persist(specialite);
        em.flush();
        medecin.setSpecialite(specialite);
        medecinRepository.saveAndFlush(medecin);
        Long specialiteId = specialite.getId();
        // Get all the medecinList where specialite equals to specialiteId
        defaultMedecinShouldBeFound("specialiteId.equals=" + specialiteId);

        // Get all the medecinList where specialite equals to (specialiteId + 1)
        defaultMedecinShouldNotBeFound("specialiteId.equals=" + (specialiteId + 1));
    }

    private void defaultMedecinFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultMedecinShouldBeFound(shouldBeFound);
        defaultMedecinShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultMedecinShouldBeFound(String filter) throws Exception {
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(medecin.getId().intValue())))
            .andExpect(jsonPath("$.[*].matricule").value(hasItem(DEFAULT_MATRICULE)))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].prenom").value(hasItem(DEFAULT_PRENOM)))
            .andExpect(jsonPath("$.[*].telephone").value(hasItem(DEFAULT_TELEPHONE)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));

        // Check, that the count call also returns 1
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultMedecinShouldNotBeFound(String filter) throws Exception {
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restMedecinMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingMedecin() throws Exception {
        // Get the medecin
        restMedecinMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingMedecin() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the medecin
        Medecin updatedMedecin = medecinRepository.findById(medecin.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedMedecin are not directly saved in db
        em.detach(updatedMedecin);
        updatedMedecin
            .matricule(UPDATED_MATRICULE)
            .nom(UPDATED_NOM)
            .prenom(UPDATED_PRENOM)
            .telephone(UPDATED_TELEPHONE)
            .email(UPDATED_EMAIL);
        MedecinDTO medecinDTO = medecinMapper.toDto(updatedMedecin);

        restMedecinMockMvc
            .perform(
                put(ENTITY_API_URL_ID, medecinDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecinDTO))
            )
            .andExpect(status().isOk());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedMedecinToMatchAllProperties(updatedMedecin);
    }

    @Test
    @Transactional
    void putNonExistingMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // Create the Medecin
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(
                put(ENTITY_API_URL_ID, medecinDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecinDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // Create the Medecin
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(medecinDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // Create the Medecin
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(medecinDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateMedecinWithPatch() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the medecin using partial update
        Medecin partialUpdatedMedecin = new Medecin();
        partialUpdatedMedecin.setId(medecin.getId());

        partialUpdatedMedecin.nom(UPDATED_NOM).email(UPDATED_EMAIL);

        restMedecinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMedecin.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMedecin))
            )
            .andExpect(status().isOk());

        // Validate the Medecin in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMedecinUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedMedecin, medecin), getPersistedMedecin(medecin));
    }

    @Test
    @Transactional
    void fullUpdateMedecinWithPatch() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the medecin using partial update
        Medecin partialUpdatedMedecin = new Medecin();
        partialUpdatedMedecin.setId(medecin.getId());

        partialUpdatedMedecin
            .matricule(UPDATED_MATRICULE)
            .nom(UPDATED_NOM)
            .prenom(UPDATED_PRENOM)
            .telephone(UPDATED_TELEPHONE)
            .email(UPDATED_EMAIL);

        restMedecinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMedecin.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMedecin))
            )
            .andExpect(status().isOk());

        // Validate the Medecin in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMedecinUpdatableFieldsEquals(partialUpdatedMedecin, getPersistedMedecin(partialUpdatedMedecin));
    }

    @Test
    @Transactional
    void patchNonExistingMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // Create the Medecin
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, medecinDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(medecinDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // Create the Medecin
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(medecinDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamMedecin() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        medecin.setId(longCount.incrementAndGet());

        // Create the Medecin
        MedecinDTO medecinDTO = medecinMapper.toDto(medecin);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMedecinMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(medecinDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Medecin in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteMedecin() throws Exception {
        // Initialize the database
        insertedMedecin = medecinRepository.saveAndFlush(medecin);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the medecin
        restMedecinMockMvc
            .perform(delete(ENTITY_API_URL_ID, medecin.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return medecinRepository.count();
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

    protected Medecin getPersistedMedecin(Medecin medecin) {
        return medecinRepository.findById(medecin.getId()).orElseThrow();
    }

    protected void assertPersistedMedecinToMatchAllProperties(Medecin expectedMedecin) {
        assertMedecinAllPropertiesEquals(expectedMedecin, getPersistedMedecin(expectedMedecin));
    }

    protected void assertPersistedMedecinToMatchUpdatableProperties(Medecin expectedMedecin) {
        assertMedecinAllUpdatablePropertiesEquals(expectedMedecin, getPersistedMedecin(expectedMedecin));
    }
}
