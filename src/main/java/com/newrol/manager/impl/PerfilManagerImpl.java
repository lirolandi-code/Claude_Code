package com.newrol.manager.impl;

import java.util.Iterator;
import java.util.List;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.form.DataView;
import com.newrol.form.PerfilForm;
import com.newrol.form.PerfilMenuPortalForm;
import com.newrol.form.mapper.PerfilMapper;
import com.newrol.manager.MenuManager;
import com.newrol.manager.PerfilManager;
import com.newrol.manager.PerfilMenuPortalManager;
import com.newrol.manager.PortalManager;
import com.newrol.model.Menu;
import com.newrol.model.Perfil;
import com.newrol.model.PerfilMenuPortal;
import com.newrol.model.Portal;
import com.newrol.services.ServiceMenu;
import com.newrol.services.ServicePerfil;
import com.newrol.services.ServicePerfilMenuPortal;

@Service("perfilManager")
public class PerfilManagerImpl implements PerfilManager {

	@Autowired
	ServicePerfil perfilService;
	@Autowired
	MenuManager menuManager;
	@Autowired
	PortalManager portalManager;

	@Autowired
	ServicePerfilMenuPortal servicePerfilMenuPortal;

	protected ServicePerfil getService() {
		return perfilService;
	}

	protected PerfilMapper getMapper() {
		return new PerfilMapper();
	}

	@Override
	@Transactional
	public PerfilForm getById(int numero) {
		PerfilForm perfil = getMapper().getForm(perfilService.findById(numero));
//		perfil.setMenues(menuManager.getAll());
		perfil.setPortales(portalManager.getAll());
		return perfil;

	}

	@Override
	public List<PerfilForm> getAll() {
		List<Perfil> lista = perfilService.getAll();
		return getMapper().getFormList(lista);
	}

	@Override
	public void saveOrUpdate(PerfilForm perfilForm) {
		PerfilMenuPortal perfilMenuPortal;
		Perfil perfilToSave = getMapper().getEntidad(perfilForm);
		perfilService.saveOrUpdate(perfilToSave);

//		for (Integer idMenu : perfilForm.getMenuesSelected()) {
//			perfilMenuPortal = new PerfilMenuPortal();
//			Menu menu = new Menu();
//			menu.setId(idMenu);
//			perfilMenuPortal.setMenu(menu);
//			perfilMenuPortal.setPerfil(perfilToSave);
//			servicePerfilMenuPortal.saveOrUpdate(perfilMenuPortal);
//		}
		for (Integer idPortal : perfilForm.getPortalesSelected()) {
			perfilMenuPortal = new PerfilMenuPortal();
			Portal portal = new Portal();
			portal.setId(idPortal);
			perfilMenuPortal.setPerfil(perfilToSave);
			perfilMenuPortal.setPortal(portal);
			servicePerfilMenuPortal.saveOrUpdate(perfilMenuPortal);
		}

	}
    @Transactional
	public void update(PerfilForm perfilForm) {
		// PerfilMenuPortal perfilMenuPortal;
		// PerfilForm
		// perfil=getMapper().getForm(perfilService.findById(numero));
		//Perfil perfilToSave = getMapper().getEntidad(perfilForm);
		//perfilService.saveOrUpdate(perfilToSave);

		Perfil perfilToSave = perfilService.findById(perfilForm.getId());

		checkAndDeletePortalesAndMenues( perfilToSave, perfilForm);
		addMenuesAndPortales( perfilToSave, perfilForm);
		 getMapper().updateEntidad(perfilToSave, perfilForm);
		//perfilToSave = getMapper().getEntidad(perfilForm);
		perfilService.saveOrUpdate(perfilToSave);
	}

	public void checkAndDeletePortalesAndMenues(Perfil perfilToSave,PerfilForm perfilForm){
		boolean stillExists = false;
		Iterator<PerfilMenuPortal> i = perfilToSave.getPerfilMenuPortal().iterator();
		while (i.hasNext()) {
			PerfilMenuPortal perfilMenuPortal = i.next(); // must be called before you can call i.remove()
			stillExists = false;
			for (Integer idPortal : perfilForm.getPortalesSelected()) {
				if (perfilMenuPortal.getPortal() != null) {
					if (idPortal.equals(perfilMenuPortal.getPortal().getId())) {

						stillExists = true;
						break;
					}
				}

			}
//			for (Integer idMenu : perfilForm.getMenuesSelected()) {
//				if (perfilMenuPortal.getMenu() != null) {
//					if (idMenu.equals(perfilMenuPortal.getMenu().getId())) {
//
//						stillExists = true;
//						break;
//					}
//				}
//
//			}
			if (stillExists == false) {
				  i.remove();
			}
	
		 
		}
		
		
//		
//		
//		
//		
//		
//		
//		
//		for (PerfilMenuPortal perfilMenuPortal : perfilToSave.getPerfilMenuPortal()) {
//			stillExists = false;
//			for (Integer idPortal : perfilForm.getPortalesSelected()) {
//				if (perfilMenuPortal.getPortal() != null) {
//					if (idPortal.equals(perfilMenuPortal.getPortal().getId())) {
//
//						stillExists = true;
//						break;
//					}
//				}
//
//			}
//			for (Integer idMenu : perfilForm.getMenuesSelected()) {
//				if (perfilMenuPortal.getMenu() != null) {
//					if (idMenu.equals(perfilMenuPortal.getMenu().getId())) {
//
//						stillExists = true;
//						break;
//					}
//				}
//
//			}
//			if (stillExists == false) {
//				servicePerfilMenuPortal.delete(perfilMenuPortal);
//			}
//		}
	}
	public void addMenuesAndPortales(Perfil perfilToSave,PerfilForm perfilForm){
		boolean needToAdd = false;

		
//		for (Integer idMenu : perfilForm.getMenuesSelected()) {
//			needToAdd = true;
//			for (PerfilMenuPortal perfilMenuPortal : perfilToSave.getPerfilMenuPortal()) {
//				if (perfilMenuPortal.getMenu()!=null && idMenu.equals(perfilMenuPortal.getMenu().getId())) {
//					needToAdd = false;
//					break;
//				}
//			}
//			
//			if (needToAdd == true) {
//				PerfilMenuPortal newperfilMenuPortal = new PerfilMenuPortal();
//				Menu menu = new Menu();
//				menu.setId(idMenu);
//				newperfilMenuPortal.setMenu(menu);
//				newperfilMenuPortal.setPerfil(perfilToSave);
//				servicePerfilMenuPortal.saveOrUpdate(newperfilMenuPortal);
//			}
//		}
		
		for (Integer idPortal : perfilForm.getPortalesSelected()) {
			needToAdd = true;
			for (PerfilMenuPortal perfilMenuPortal : perfilToSave.getPerfilMenuPortal()) {
				if (perfilMenuPortal.getPortal()!=null && idPortal.equals(perfilMenuPortal.getPortal().getId())) {
					needToAdd = false;
					break;
				}
			}
			
			if (needToAdd == true) {
				PerfilMenuPortal newperfilMenuPortal = new PerfilMenuPortal();
				Portal portal = new Portal();
				portal.setId(idPortal);
				newperfilMenuPortal.setPerfil(perfilToSave);
				newperfilMenuPortal.setPortal(portal);
				servicePerfilMenuPortal.saveOrUpdate(newperfilMenuPortal);
			}
		}
	}
	@Override
	public PerfilForm create() {
		PerfilForm perfil = new PerfilForm();
//		perfil.setMenues(menuManager.getAll());
		perfil.setPortales(portalManager.getAll());
		return perfil;
	}

	@Override
	public void getPortales() {
		servicePerfilMenuPortal.getPerfilMenuPortalById(1);
		
	}

	@Override
	public DataView delete(int id) {
		DataView respuesta = new DataView();
		try{
			Perfil perfil = new Perfil();
			perfil.setId(id);
			perfilService.delete(perfil);
			
		} catch (Exception e) {
			if(e.getCause() instanceof ConstraintViolationException){
				respuesta.setError("No se pudo eliminar. El perfil está asignado a algún Usuario.");
				
			} else {
				respuesta.setError("Hubo un problema, por favor intente mas tarde.");
			}
			
		}
		return respuesta;
	}

}