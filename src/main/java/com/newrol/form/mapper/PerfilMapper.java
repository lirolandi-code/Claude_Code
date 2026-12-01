package com.newrol.form.mapper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.newrol.form.PerfilForm;
import com.newrol.model.Perfil;
import com.newrol.model.PerfilMenuPortal;


public class PerfilMapper extends MapperImpl<Perfil,PerfilForm>{


	public Perfil getEntidad(PerfilForm form) {
		Perfil ent = new Perfil();
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());			
			}
			ent.setDescripcion(form.getDescripcion());	
			ent.setNombre(form.getNombre());
			ent.setActivo(form.getActivo());
			
		}
		return ent;
	}
	public Perfil updateEntidad(Perfil ent,PerfilForm form) {
		if (form != null){		
			if (form.getId()!=0){
				ent.setId(form.getId());			
			}
			ent.setDescripcion(form.getDescripcion());	
			ent.setNombre(form.getNombre());
			ent.setActivo(form.getActivo());
		}
		return ent;
	}

	public PerfilForm getForm(Perfil ent) {
		PerfilForm perfil=new PerfilForm();
		if (ent != null){
			perfil.setId(ent.getId());
			perfil.setNombre(ent.getNombre());
			perfil.setDescripcion(ent.getDescripcion());
			if(ent.getActivo() != null){
				perfil.setActivo(ent.getActivo());
			}else{
				perfil.setActivo("A");
			}
		}
		List menuesSelected=new ArrayList();
		List portalesSelected=new ArrayList();
		for (PerfilMenuPortal perfilMenuPortal : ent.getPerfilMenuPortal()) {
			 if (perfilMenuPortal.getMenu()==null){
				 portalesSelected.add(perfilMenuPortal.getPortal().getId());
			 }else{
				 menuesSelected.add(perfilMenuPortal.getMenu().getId());

			 }
		}
		 int[] listaEnteros = new int[portalesSelected.size()];
		    Iterator<Integer> iterator = portalesSelected.iterator();
		    for (int i = 0; i < listaEnteros.length; i++)
		    {
		    	listaEnteros[i] = iterator.next().intValue();
		    }
		perfil.setPortalesLista(listaEnteros);
		perfil.setMenuesSelected(menuesSelected);
		perfil.setPortalesSelected(portalesSelected);
		
		return perfil;
	}


}