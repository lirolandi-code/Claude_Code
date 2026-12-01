package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.DocumentoNovedadDao;
import com.newrol.dao.LegajoFotoDao;
import com.newrol.model.DocumentoNovedad;
import com.newrol.model.Foto;
import com.newrol.model.LegajoFoto;

@Transactional
@Repository("legajoFotoDao")
public class LegajoFotoDaoImpl extends GenericDaoImpl<LegajoFoto> implements LegajoFotoDao {
	
	protected Class<LegajoFoto> getEntityClass() {
		return LegajoFoto.class;
	}


	public LegajoFoto findByLegajo(Integer legajo) {
		Criteria ct = getSession().createCriteria(LegajoFoto.class);
		ct.add(Restrictions.eq("legajo", legajo));
		return (LegajoFoto) ct.uniqueResult();
	}


	@Override
	public Serializable saveManual(LegajoFoto ent) {
		// TODO Auto-generated method stub
		return null;
	}


}
