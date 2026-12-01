package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.PortalPanelesDao;
import com.newrol.model.PortalPaneles;

@Transactional
@Repository("portalPanelesDao")
public class PortalPanelesDaoImpl extends GenericDaoImpl<PortalPaneles> implements PortalPanelesDao{
	@Override
	protected Class<PortalPaneles> getEntityClass() {
		return PortalPaneles.class;
	}

	@Override
	public List<PortalPaneles> getPanelesByPortalId(Integer idPortal) {
		Criteria ct = getSession().createCriteria(getEntityClass()); 
		ct.add(Restrictions.eq("portal.id", idPortal));
		return ct.list();
	}

	@Override
	public Serializable saveManual(PortalPaneles ent) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public void deleteByIdPortal(int idPortal) {
		//Criteria ct = getSession().createCriteria(getEntityClass()); 
		//ct.add(Restrictions.eq("portal.id", idPortal));
		//getSession().delete(ct);
		Query query = getSession().createSQLQuery("delete from portalpaneles where idPortal= :idPortal");
		query.setParameter("idPortal", idPortal);
		query.executeUpdate();
	}
	
}
