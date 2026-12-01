package com.newrol.dao.impl;

import java.io.Serializable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.DependenciaDao;
import com.newrol.form.UsuarioAccesosVistaForm;
import com.newrol.model.Dependencia;
import com.newrol.model.DependenciaCargo;
import com.newrol.model.DependenciaLegajos;
import com.newrol.model.DependenciaVista;

@Transactional
@Repository("dependenciaDao")
public class DependenciaDaoImpl extends GenericDaoImpl<Dependencia> implements DependenciaDao {
	@Override
	protected Class<Dependencia> getEntityClass() {
		return Dependencia.class;
	}

	@Override
	public Serializable saveManual(Dependencia ent) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Dependencia> getDependenciasPrincipales() {
		Criteria ct = getSession().createCriteria(getEntityClass());
		// ct.add(Restrictions.isNull("codigoPadre"));
		ct.add(Restrictions.le("nivel", new Integer(2)));
		ct.addOrder(Order.desc("nivel"));
		List<Dependencia> dependencia = (List<Dependencia>) ct.list();
		return dependencia;
	}

	@Override
	public List<DependenciaVista> getDependenciasPrincipalesNuevo() {
		Criteria ct = getSession().createCriteria(DependenciaVista.class);
		ct.add(Restrictions.le("nivel", new Integer(3)));
		ct.addOrder(Order.desc("nivel"));
		ct.addOrder(Order.desc("codigo"));
	    List<DependenciaVista> dependencia=(List<DependenciaVista>)ct.list();
	    return dependencia;
	}
	@Override
	public DependenciaCargo getDependenciaCargo(String codigoDependencia) {
		Criteria ct = getSession().createCriteria(DependenciaCargo.class);
		ct.add(Restrictions.eq("codigoDependencia", codigoDependencia));
		DependenciaCargo dependenciaCargo = (DependenciaCargo) ct.uniqueResult();
		return dependenciaCargo;
	}

	@Override
	public List<DependenciaVista> getDependenciasHijas(String codigoPadre, int nivel) {
		// Criteria ct = getSession().createCriteria(getEntityClass());
		// ct.add(Restrictions.eq("codigoPadre", codigoPadre));
		// ct.add(Restrictions.eq("nivel", nivel));
		// List<Dependencia> dependencias=(List<Dependencia>)ct.list();
		Query query = getSession().createSQLQuery("SELECT * FROM dependencias_v where codigopadre = '" + codigoPadre
				+ "' and nivel = " + nivel + " union SELECT * FROM dependencias_v where nivel < " + nivel + " order by nivel desc, codigo desc");

		List<Object[]> result = (List<Object[]>) query.list();
		List<DependenciaVista> dependencias = new ArrayList<DependenciaVista>();

		for (int i = 0; i < result.size(); i++) {
			DependenciaVista dependencia = new DependenciaVista();
			dependencia.setIdDependencia((int) result.get(i)[0]);
			dependencia.setCodigo((String) result.get(i)[1]);
			dependencia.setNombre((String) result.get(i)[2]);
			dependencia.setCodigoPadre((String) result.get(i)[3]);
			dependencia.setNivel((Integer) result.get(i)[4]);
			dependencia.setLegajo((Integer) result.get(i)[5]);
			dependencia.setCargo((String) result.get(i)[6]);
			dependencia.setIdFoto((Integer) result.get(i)[7]);
			dependencia.setNombreFoto((String) result.get(i)[8]);
			dependencia.setResponsable((String) result.get(i)[9]);
			dependencia.setCantidadLegajos(((BigInteger) result.get(i)[10]).longValue());
			dependencia.setCantidadHijos(((BigInteger) result.get(i)[11]).longValue());
			dependencias.add(dependencia);
		}
		
		return dependencias;
	}

	@Override
	public List<DependenciaLegajos> getLegajosHijosDeDependencias(String codigoDependencia) {
		Criteria ct = getSession().createCriteria(DependenciaLegajos.class);
		ct.add(Restrictions.eq("codigoDependencia", codigoDependencia));
		List<DependenciaLegajos> dependenciaLegajos = (List<DependenciaLegajos>) ct.list();
		return dependenciaLegajos;
	}

}
