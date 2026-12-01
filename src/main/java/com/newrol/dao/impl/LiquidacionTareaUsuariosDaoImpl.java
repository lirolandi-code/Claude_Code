package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.newrol.dao.LiquidacionTareaUsuariosDao;
import com.newrol.model.LiquidacionTareaUsuarios;

@Transactional
@Repository("liquidacionTareaUsuariosDao")
public class LiquidacionTareaUsuariosDaoImpl extends GenericDaoImpl<LiquidacionTareaUsuarios> implements LiquidacionTareaUsuariosDao{
	@Override
	protected Class<LiquidacionTareaUsuarios> getEntityClass() {
		return LiquidacionTareaUsuarios.class;
	}

	@Override
	public Serializable saveManual(LiquidacionTareaUsuarios ent) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<LiquidacionTareaUsuarios> getByIdLiquidacionTarea(Integer idLiquidacionTarea) {
		Criteria ct = getSession().createCriteria(getEntityClass()); 
		ct.add(Restrictions.eq("idLiquidacionWorkflow", idLiquidacionTarea));
		return (List<LiquidacionTareaUsuarios>) ct.list();
	}
}
