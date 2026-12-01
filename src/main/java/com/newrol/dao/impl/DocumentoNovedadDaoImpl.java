package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.DocumentoNovedadDao;
import com.newrol.model.DocumentoNovedad;

@Transactional
@Repository("documentoNovedadDao")
public class DocumentoNovedadDaoImpl extends GenericDaoImpl<DocumentoNovedad> implements DocumentoNovedadDao {
	
	protected Class<DocumentoNovedad> getEntityClass() {
		return DocumentoNovedad.class;
	}

	@Override
	public Serializable saveManual(DocumentoNovedad ent) {
		// TODO Auto-generated method stub
		return null;
	}
	public List<DocumentoNovedad> findByNumeroNovedad(Integer numeroNovedad) {
		Criteria ct = getSession().createCriteria(DocumentoNovedad.class);
		ct.add(Restrictions.eq("nroNovedad", numeroNovedad));
		return ct.list();
	}
	public DocumentoNovedad findByNumeroDocumento(Integer numeroDocumento) {
		Criteria ct = getSession().createCriteria(DocumentoNovedad.class);
		ct.add(Restrictions.eq("idDocumento.id", numeroDocumento));
		return (DocumentoNovedad) ct.uniqueResult();
	}

	@Override
	public Boolean tieneDocumentos(int numNovedad) {
		Boolean respuesta = true;
		Criteria ct = getSession().createCriteria(DocumentoNovedad.class).setProjection(Projections.rowCount());
		ct.add(Restrictions.eq("nroNovedad", numNovedad));
		List result = ct.list();
		Long value = (Long) result.get(0);
        if (value==0) {
            respuesta = false;
        }
		return respuesta;
	}

}
