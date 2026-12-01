package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.DependenciaDao;
import com.newrol.dao.GenericDao;
import com.newrol.model.Dependencia;
import com.newrol.model.DependenciaCargo;
import com.newrol.model.DependenciaLegajos;
import com.newrol.model.DependenciaVista;
import com.newrol.services.ServiceDependencia;
	
@Service("serviceDependencia")
public class ServiceDependenciaImpl extends GenericServiceImpl<Dependencia> implements ServiceDependencia{

	
	@Autowired
	private DependenciaDao dependenciaDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return dependenciaDao;
	}
	@Override
	public List<Dependencia> getDependenciasPrincipales() {
		// TODO Auto-generated method stub
		return dependenciaDao.getDependenciasPrincipales();
	}
	@Override
	public List<DependenciaVista> getDependenciasPrincipalesNuevo() {
		// TODO Auto-generated method stub
		return dependenciaDao.getDependenciasPrincipalesNuevo();
	}
	@Override
	public DependenciaCargo getDependenciaCargo(String codigoDependencia) {
		// TODO Auto-generated method stub
		return dependenciaDao.getDependenciaCargo(codigoDependencia);
	}
	public List<DependenciaVista> getDependenciasHijas(String codigoPadre, int nivel) {
		return dependenciaDao.getDependenciasHijas(codigoPadre, nivel);
	}
	@Override
	public List<DependenciaLegajos> getLegajosHijosDeDependencias(String codigoDependencia) {
		// TODO Auto-generated method stub
		return dependenciaDao.getLegajosHijosDeDependencias(codigoDependencia);
	}

}
