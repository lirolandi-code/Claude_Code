package com.newrol.dao.impl;

import java.io.Serializable;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.DocumentoDao;
import com.newrol.dao.FotoDao;
import com.newrol.model.Documento;
import com.newrol.model.Foto;

@Transactional
@Repository("fotoDao")
public class FotoDaoImpl extends GenericDaoImpl<Foto> implements FotoDao {
	
	protected Class<Foto> getEntityClass() {
		return Foto.class;
	}

	@Override
	public Serializable saveManual(Foto ent) {
		// TODO Auto-generated method stub
		return null;
	}


}
