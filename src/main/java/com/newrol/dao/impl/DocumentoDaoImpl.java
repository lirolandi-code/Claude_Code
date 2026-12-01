package com.newrol.dao.impl;

import java.io.Serializable;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.DocumentoDao;
import com.newrol.model.Documento;

@Transactional
@Repository("documentoDao")
public class DocumentoDaoImpl extends GenericDaoImpl<Documento> implements DocumentoDao {
	
	protected Class<Documento> getEntityClass() {
		return Documento.class;
	}

	public Documento findByNombre(String texto) {
		Criteria ct = getSession().createCriteria(Documento.class);
		ct.add(Restrictions.eq("nombre", texto));
		return (Documento) ct.uniqueResult();
	}
	

	@Override
	public Serializable saveManual(Documento ent) {
		Query query = getSession().createSQLQuery("INSERT INTO documentos (id, nombre) VALUES (:valor1,:valor2)");
		query.setParameter("valor1", ent.getId());
		query.setParameter("valor2", ent.getNombre());
		query.executeUpdate();
		return null;
	}
}
