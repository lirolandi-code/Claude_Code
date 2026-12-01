package com.newrol.dao.impl;

import java.io.Serializable;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.LookupDao;
import com.newrol.model.Lookup;

@Transactional
@Repository("lookupDao")
public class LookupDaoImpl extends GenericDaoImpl<Lookup> implements LookupDao{
	@Override
	protected Class<Lookup> getEntityClass() {
		return Lookup.class;
	}

	@Override
	public Serializable saveManual(Lookup ent) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Lookup findByCode(String codigoLookup,String codigo) {
		Criteria ct = getSession().createCriteria(Lookup.class);
		ct.add(Restrictions.eq("codigoLookup", codigoLookup));
		ct.add(Restrictions.eq("codigo", codigo));

		return (Lookup) ct.uniqueResult();
	}


	
}
