package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.NovedadPatologiaDao;
import com.newrol.form.PatologiaForm;
import com.newrol.model.Evento;
import com.newrol.model.LegajoFoto;
import com.newrol.model.NovedadPatologia;
import com.newrol.model.Patologia;

@Transactional
@Repository("novedadPatologiaDao")
public class NovedadPatologiaDaoImpl extends GenericDaoImpl<NovedadPatologia> implements NovedadPatologiaDao{
	@Override
	protected Class<NovedadPatologia> getEntityClass() {
		return NovedadPatologia.class;
	}

	@Override
	public Serializable saveManual(NovedadPatologia ent) {
		// TODO Auto-generated method stub
		return null;
	}

	public NovedadPatologia findByNroNovedad(Integer nronovedad) {
		Criteria ct = getSession().createCriteria(NovedadPatologia.class);
		ct.add(Restrictions.eq("nronovedad", nronovedad));
		return (NovedadPatologia) ct.uniqueResult();
	}


	@Override
	public List<NovedadPatologia> findByPatologia(Patologia patologia) {
		Criteria ct = getSession().createCriteria(NovedadPatologia.class);
		ct.add(Restrictions.eq("patologia", patologia));
		return (List<NovedadPatologia>) ct.list();
	}
	
}
