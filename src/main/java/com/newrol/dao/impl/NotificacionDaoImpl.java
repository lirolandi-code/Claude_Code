package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.LogicalExpression;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.NotificacionDao;
import com.newrol.form.NotificacionForm;
import com.newrol.model.Notificacion;
import com.newrol.model.NovedadPatologia;

@Transactional
@Repository("notificacionDao")
public class NotificacionDaoImpl extends GenericDaoImpl<Notificacion> implements NotificacionDao{
	@Override
	protected Class<Notificacion> getEntityClass() {
		return Notificacion.class;
	}

	@Override
	public Serializable saveManual(Notificacion ent) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Notificacion> getByUser(String user) {
		Criteria ct = getSession().createCriteria(Notificacion.class);
		Criterion userCondition = Restrictions.eq("usuario", user);
		Criterion nullCondition = Restrictions.isNull("usuario");
		LogicalExpression orExp = Restrictions.or(userCondition,nullCondition);
        ct.add(orExp);
		return ct.list();
	}
	
}
