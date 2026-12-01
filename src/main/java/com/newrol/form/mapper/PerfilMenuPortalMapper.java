package com.newrol.form.mapper;

import com.newrol.form.PerfilMenuPortalForm;
import com.newrol.form.PortalForm;
import com.newrol.model.PerfilMenuPortal;


public class PerfilMenuPortalMapper extends MapperImpl<PerfilMenuPortal,PerfilMenuPortalForm>{


	public PerfilMenuPortal getEntidad(PerfilMenuPortalForm form) {
		return null;
	}

	public PerfilMenuPortalForm getForm(PerfilMenuPortal ent) {
		PerfilMenuPortalForm perfilPortal=new PerfilMenuPortalForm();
		if (ent != null){
			PortalForm portalForm=new PortalForm();
			if (ent.getPortal()!=null){
				portalForm.setDescripcion(ent.getPortal().getDescripcion());
				portalForm.setNombre(ent.getPortal().getNombre());
				portalForm.setId(ent.getPortal().getId());
				portalForm.setFileImagen(ent.getPortal().getFileImagen());
				perfilPortal.setPortal(portalForm);
			}
		

		}
		return perfilPortal;
	}


}