package com.newrol.form.mapper;

import com.newrol.form.NovedadPatologiaForm;
import com.newrol.model.Documento;
import com.newrol.model.NovedadPatologia;
import com.newrol.model.Patologia;

public class NovedadPatologiaMapper extends MapperImpl<NovedadPatologia,NovedadPatologiaForm>{
	

	public NovedadPatologia getEntidad(NovedadPatologiaForm form) {
		NovedadPatologia ent = new NovedadPatologia();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());
			}
			ent.setNronovedad(form.getNronovedad());
			ent.setObservacion(form.getObservacion());
		
			if (form.getIdPatologia()!=null && form.getIdPatologia()!=0){
				Patologia patologia = new Patologia();
				patologia.setId(form.getIdPatologia());
				ent.setPatologia(patologia);	
			}
			
			if(form.getIdDocumento()!=null && form.getIdDocumento()!=0){
				Documento documento = new Documento();
				documento.setId(form.getIdDocumento());
				ent.setDocumento(documento);
			}
			
		}
		return ent;
	}

	public NovedadPatologiaForm getForm(NovedadPatologia ent) {
		NovedadPatologiaForm novedadPatologia=new NovedadPatologiaForm();
		if (ent != null){
			novedadPatologia.setId(ent.getId());	
			novedadPatologia.setNronovedad(ent.getNronovedad());
			novedadPatologia.setObservacion(ent.getObservacion());
			novedadPatologia.setIdPatologia(ent.getPatologia().getId());
			if(ent.getDocumento() != null){
				novedadPatologia.setIdDocumento(ent.getDocumento().getId());
				novedadPatologia.setNombreDocumento(ent.getDocumento().getNombre());
				novedadPatologia.setDescripcionDocumento(ent.getDocumento().getDescripcion());
			} else {
				novedadPatologia.setIdDocumento(null);
			}
			
		}
		return novedadPatologia;
	}


}