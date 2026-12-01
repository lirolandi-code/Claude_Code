package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.DocumentoForm;
import com.newrol.form.LookupForm;
import com.newrol.form.mapper.LookupMapper;
import com.newrol.manager.LookupManager;
import com.newrol.model.Lookup;
import com.newrol.services.ServiceLookup;

@Service("lookupManager")
public class LookupManagerImpl implements LookupManager{

	@Autowired
	ServiceLookup lookupService;
	


	protected LookupMapper getMapper(){
		return new LookupMapper();
	}

	@Override
	public LookupForm getById(int numero) {
		return getMapper().getForm(lookupService.findById(numero));
	}

	@Override
	public List<LookupForm> getAll() {
		List<Lookup> lista = lookupService.getAll();
		return getMapper().getFormList(lista);
	}
	@Override
	public void saveOrUpdate(LookupForm lookup) {

		lookupService.saveOrUpdate(getMapper().getEntidad(lookup));
		
	}
	@Override
	public LookupForm getByCodigo(String codigoLookup,String codigo) {
		return getMapper().getForm(lookupService.findByCodigo(codigoLookup,codigo));
	}
	public ServiceLookup getLookupService() {
		return lookupService;
	}

	public void setLookupService(ServiceLookup lookupService) {
		this.lookupService = lookupService;
	}
	

	
}