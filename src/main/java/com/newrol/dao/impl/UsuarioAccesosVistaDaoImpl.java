package com.newrol.dao.impl;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.criterion.Restrictions;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.UsuarioAccesosVistaDao;
import com.newrol.form.UsuarioAccesosVistaForm;
import com.newrol.model.UsuarioAccesosVista;

@Transactional
@Repository("usuarioAccesosVistaDao")
public class UsuarioAccesosVistaDaoImpl extends GenericDaoImpl<UsuarioAccesosVista> implements UsuarioAccesosVistaDao{
	@Override
	protected Class<UsuarioAccesosVista> getEntityClass() {
		return UsuarioAccesosVista.class;
	}

	@Override
	public Serializable saveManual(UsuarioAccesosVista ent) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Object> getByFilter(int portalId, int userId) {
		//Criteria ct = getSession().createCriteria(UsuarioAccesosVista.class);
		//ct.add(Restrictions.eq("idUsuario", userId));
		//ct.add(Restrictions.eq("idPortal", portalId));
		//return (List<UsuarioAccesosVista>) ct.list();
		Query query = getSession().createSQLQuery("SELECT * FROM usuarioaccesos_v WHERE idPortal = "+portalId+" AND idUsuario = "+userId+ " ORDER BY cantidadAccesos DESC LIMIT 4");
		List<Object[]> list = query.list();
		List<Object> result = new ArrayList<Object>();
		
		for(int i=0; i<list.size(); i++) {
			UsuarioAccesosVistaForm usuarioAccesos_v=new UsuarioAccesosVistaForm();
			usuarioAccesos_v.setIdMenuItem((int) list.get(i)[2]);
			usuarioAccesos_v.setIdPortal((int) list.get(i)[1]);
			usuarioAccesos_v.setIdUsuario((int) list.get(i)[0]);
			usuarioAccesos_v.setCantidadAccesos((BigInteger) list.get(i)[4]);
			usuarioAccesos_v.setMenuItemNombre((String) list.get(i)[3]);
			result.add(usuarioAccesos_v);
		}
		
		return result;
	}
	
}
