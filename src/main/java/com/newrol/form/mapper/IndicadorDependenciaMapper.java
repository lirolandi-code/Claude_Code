package com.newrol.form.mapper;

import com.newrol.form.IndicadorDependenciasForm;
import com.newrol.form.IndicadorForm;
import com.newrol.model.Indicador;
import com.newrol.model.IndicadorDependencias;

public class IndicadorDependenciaMapper extends MapperImpl<IndicadorDependencias,IndicadorDependenciasForm>{


	public IndicadorDependencias getEntidad(IndicadorDependenciasForm form) {
		IndicadorDependencias ent = new IndicadorDependencias();
		if (form != null){		
			if (form != null){		
				if (form.getId()!=0){
					ent.setId(form.getId());
				}
				ent.setId(form.getId());
				ent.setInicioBanda(form.getInicioBanda());
				ent.setFinalBanda(form.getFinalBanda());
				ent.setColor(form.getColor());
				
				if (form.getIdIndicador()!=null && form.getIdIndicador()!=0){
					Indicador indicador =new Indicador();
					indicador.setId(form.getIdIndicador());
					ent.setIndicador(indicador);	
				}
			}
		}
		return ent;
	}
	

	public IndicadorDependenciasForm getForm(IndicadorDependencias ent) {
		IndicadorDependenciasForm form=new IndicadorDependenciasForm();
		if (ent != null){
			form.setId(ent.getId());
			form.setInicioBanda(ent.getInicioBanda());
			form.setFinalBanda(ent.getFinalBanda());
			form.setColor(ent.getColor());
			form.setIdIndicador(ent.getIndicador().getId());
			
//			IndicadorForm indicador =new IndicadorForm();
//			indicador.setId(ent.getIndicador().getId());
//			form.setIndicador(indicador);
		}
		return form;
	}


}