package com.newrol.dao.impl;

import java.io.Serializable;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.VariablesDao;
import com.newrol.model.Variable;

@Transactional
@Repository("variablesDao")
public class VariablesDaoImpl extends GenericDaoImpl<Variable> implements VariablesDao{
	@Override
	protected Class<Variable> getEntityClass() {
		return Variable.class;
	}
	public Variable findByCodigo(String codigo) {
		Criteria ct = getSession().createCriteria(Variable.class);
		ct.add(Restrictions.eq("nombre", codigo));
		return (Variable) ct.uniqueResult();
	}
	@Override
	public Serializable saveManual(Variable ent) {
		// TODO Auto-generated method stub
		return null;
	}


	
}
