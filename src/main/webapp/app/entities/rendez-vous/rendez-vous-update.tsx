import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getMedecins } from 'app/entities/medecin/medecin.reducer';
import { getEntities as getPatients } from 'app/entities/patient/patient.reducer';
import { StatutRendezVous } from 'app/shared/model/enumerations/statut-rendez-vous.model';
import { createEntity, getEntity, reset, updateEntity } from './rendez-vous.reducer';

export const RendezVousUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const medecins = useAppSelector(state => state.medecin.entities);
  const patients = useAppSelector(state => state.patient.entities);
  const rendezVousEntity = useAppSelector(state => state.rendezVous.entity);
  const loading = useAppSelector(state => state.rendezVous.loading);
  const updating = useAppSelector(state => state.rendezVous.updating);
  const updateSuccess = useAppSelector(state => state.rendezVous.updateSuccess);
  const statutRendezVousValues = Object.keys(StatutRendezVous);

  const handleClose = () => {
    navigate(`/rendez-vous${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getMedecins({}));
    dispatch(getPatients({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }
    values.dateHeure = convertDateTimeToServer(values.dateHeure);

    const entity = {
      ...rendezVousEntity,
      ...values,
      medecin: medecins.find(it => it.id.toString() === values.medecin?.toString()),
      patient: patients.find(it => it.id.toString() === values.patient?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {
          dateHeure: displayDefaultDateTime(),
        }
      : {
          statut: 'PLANIFIE',
          ...rendezVousEntity,
          dateHeure: convertDateTimeFromServer(rendezVousEntity.dateHeure),
          medecin: rendezVousEntity?.medecin?.id,
          patient: rendezVousEntity?.patient?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="medicaApp.rendezVous.home.createOrEditLabel" data-cy="RendezVousCreateUpdateHeading">
            <Translate contentKey="medicaApp.rendezVous.home.createOrEditLabel">Create or edit a RendezVous</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew ? (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="rendez-vous-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('medicaApp.rendezVous.dateHeure')}
                id="rendez-vous-dateHeure"
                name="dateHeure"
                data-cy="dateHeure"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <ValidatedField
                label={translate('medicaApp.rendezVous.motif')}
                id="rendez-vous-motif"
                name="motif"
                data-cy="motif"
                type="text"
              />
              <ValidatedField
                label={translate('medicaApp.rendezVous.notes')}
                id="rendez-vous-notes"
                name="notes"
                data-cy="notes"
                type="textarea"
              />
              <ValidatedField
                label={translate('medicaApp.rendezVous.statut')}
                id="rendez-vous-statut"
                name="statut"
                data-cy="statut"
                type="select"
              >
                {statutRendezVousValues.map(statutRendezVous => (
                  <option value={statutRendezVous} key={statutRendezVous}>
                    {translate(`medicaApp.StatutRendezVous.${statutRendezVous}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                id="rendez-vous-medecin"
                name="medecin"
                data-cy="medecin"
                label={translate('medicaApp.rendezVous.medecin')}
                type="select"
              >
                <option value="" key="0" />
                {medecins
                  ? medecins.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.nom}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <ValidatedField
                id="rendez-vous-patient"
                name="patient"
                data-cy="patient"
                label={translate('medicaApp.rendezVous.patient')}
                type="select"
              >
                <option value="" key="0" />
                {patients
                  ? patients.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.nom}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/rendez-vous" replace color="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button color="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default RendezVousUpdate;
