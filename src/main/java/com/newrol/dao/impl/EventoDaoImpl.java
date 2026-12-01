package com.newrol.dao.impl;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.EventoDao;
import com.newrol.model.Evento;

@Transactional
@Repository("eventoDao")
public class EventoDaoImpl extends GenericDaoImpl<Evento> implements EventoDao{
	@Override
	protected Class<Evento> getEntityClass() {
		return Evento.class;
	}

	@Override
	public Serializable saveManual(Evento ent) {
		// TODO Auto-generated method stub
		return null;
	}


	@Override
	public List<Evento> getByFilter(int anio, int mes, int userId) {
		Criteria ct = getSession().createCriteria(Evento.class);
		ct.add(Restrictions.sqlRestriction("month(fechaHoraDesde) = ? ", mes, StandardBasicTypes.INTEGER));
		ct.add(Restrictions.sqlRestriction("year(fechaHoraDesde) = ? ", anio, StandardBasicTypes.INTEGER));
		ct.add(Restrictions.eq("usuario.id", userId));
		
		return (List<Evento>) ct.list();
	}

	@Override
	public Long countEventos(int anio, int mes, int dia, int userId) {
		Criteria ct = getSession().createCriteria(Evento.class);
		ct.add(Restrictions.sqlRestriction("month(fechaHoraDesde) = ? ", mes, StandardBasicTypes.INTEGER));
		ct.add(Restrictions.sqlRestriction("year(fechaHoraDesde) = ? ", anio, StandardBasicTypes.INTEGER));
		ct.add(Restrictions.sqlRestriction("day(fechaHoraDesde) = ? ", dia, StandardBasicTypes.INTEGER));
		ct.add(Restrictions.eq("usuario.id", userId));
		Long eventos = (Long) ct.setProjection(Projections.rowCount()).uniqueResult();

		
		return eventos;
	}

	@Override
	public Date getFechaById(Integer id) {
		Date fecha = (Date) getSession().createSQLQuery("SELECT FechaHoraHasta FROM eventos WHERE id="+id).uniqueResult();
		return fecha;
	}


	
}
