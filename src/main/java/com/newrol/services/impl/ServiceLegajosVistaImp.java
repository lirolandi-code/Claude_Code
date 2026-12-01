package com.newrol.services.impl;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.LegajosVistaDao;
import com.newrol.form.LegajosVistaForm;
import com.newrol.model.LegajosVista;
import com.newrol.services.ServiceLegajosVista;
	
@Service("serviceLegajosVista")
public class ServiceLegajosVistaImp extends GenericServiceImpl<LegajosVista> implements ServiceLegajosVista{
	
	@Autowired
	private LegajosVistaDao legajosVistaDao;
	@Override
	protected GenericDao getDao() {
		// TODO Auto-generated method stub
		return legajosVistaDao;
	}
	
	@Override
	public List<LegajosVista> getAll() {
		return legajosVistaDao.getAll();
	}

	@Override
	public LegajosVista getDetalleByLegajo(Integer legajo) {
		return legajosVistaDao.getDetalleByLegajo(legajo);
	}

}
