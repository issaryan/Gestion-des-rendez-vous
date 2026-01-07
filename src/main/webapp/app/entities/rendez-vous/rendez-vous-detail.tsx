import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './rendez-vous.reducer';

export const RendezVousDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const rendezVousEntity = useAppSelector(state => state.rendezVous.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="rendezVousDetailsHeading">
          <Translate contentKey="medicaApp.rendezVous.detail.title">RendezVous</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{rendezVousEntity.id}</dd>
          <dt>
            <span id="dateHeure">
              <Translate contentKey="medicaApp.rendezVous.dateHeure">Date Heure</Translate>
            </span>
          </dt>
          <dd>
            {rendezVousEntity.dateHeure ? <TextFormat value={rendezVousEntity.dateHeure} type="date" format={APP_DATE_FORMAT} /> : null}
          </dd>
          <dt>
            <span id="motif">
              <Translate contentKey="medicaApp.rendezVous.motif">Motif</Translate>
            </span>
          </dt>
          <dd>{rendezVousEntity.motif}</dd>
          <dt>
            <span id="notes">
              <Translate contentKey="medicaApp.rendezVous.notes">Notes</Translate>
            </span>
          </dt>
          <dd>{rendezVousEntity.notes}</dd>
          <dt>
            <span id="statut">
              <Translate contentKey="medicaApp.rendezVous.statut">Statut</Translate>
            </span>
          </dt>
          <dd>{rendezVousEntity.statut}</dd>
          <dt>
            <Translate contentKey="medicaApp.rendezVous.medecin">Medecin</Translate>
          </dt>
          <dd>{rendezVousEntity.medecin ? rendezVousEntity.medecin.nom : ''}</dd>
          <dt>
            <Translate contentKey="medicaApp.rendezVous.patient">Patient</Translate>
          </dt>
          <dd>{rendezVousEntity.patient ? rendezVousEntity.patient.nom : ''}</dd>
        </dl>
        <Button tag={Link} to="/rendez-vous" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/rendez-vous/${rendezVousEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default RendezVousDetail;
