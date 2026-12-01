package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.PatologiaForm;
import com.newrol.form.mapper.PatologiaMapper;
import com.newrol.manager.PatologiaManager;
import com.newrol.model.NovedadPatologia;
import com.newrol.model.Patologia;
import com.newrol.services.ServiceNovedadPatologia;
import com.newrol.services.ServicePatologia;

@Service("patologiaManager")
public class PatologiaManagerImpl implements PatologiaManager{

	@Autowired
	ServicePatologia patologiaService;
	
	@Autowired
	ServiceNovedadPatologia novedadPatologiaService;
	
	protected ServicePatologia getService(){
		return patologiaService;
	}

	protected PatologiaMapper getMapper(){
		return new PatologiaMapper();
	}

	@Override
	public PatologiaForm getById(int numero) {
		return getMapper().getForm(patologiaService.findById(numero));
	}

	@Override
	public List<PatologiaForm> getAll() {
		List<Patologia> lista = patologiaService.getAll();
		return getMapper().getFormList(lista);
	}
	
	@Override
	public void saveOrUpdate(PatologiaForm patologia) {

		patologiaService.saveOrUpdate(getMapper().getEntidad(patologia));
		
	}
	
	@Override
	public DataView delete(PatologiaForm patologia) {
		DataView respuesta = new DataView();
		
		List<NovedadPatologia> novedadPatologia = novedadPatologiaService.findByPatologia(getMapper().getEntidad(patologia));
		if(novedadPatologia.size() == 0){
			patologiaService.delete(getMapper().getEntidad(patologia));
		}else {
			respuesta.setError("No se pudo eliminar. La patología está asignada a alguna novedad.");
		}
		
		return respuesta;
	}

	
}