package com.newrol.dao.impl;

import java.io.Serializable;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.MemoDao;
import com.newrol.model.Memo;

@Transactional
@Repository("memoDao")
public class MemoDaoImpl extends GenericDaoImpl<Memo> implements MemoDao {
	
	protected Class<Memo> getEntityClass() {
		return Memo.class;
	}

	public Memo findByTexto(String texto) {
		Criteria ct = getSession().createCriteria(Memo.class);
		ct.add(Restrictions.eq("texto", texto));
		return (Memo) ct.uniqueResult();
	}

	@Override
	public Serializable saveManual(Memo ent) {
		Query query = getSession().createSQLQuery("INSERT INTO memos (id, texto) VALUES (:valor1,:valor2)");
		query.setParameter("valor1", ent.getId());
		query.setParameter("valor2", ent.getTexto());
		query.executeUpdate();
		return null;
	}
	
}
