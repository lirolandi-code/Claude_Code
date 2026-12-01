package com.newrol.controller;


import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.mysql.jdbc.exceptions.jdbc4.MySQLIntegrityConstraintViolationException;
import com.newrol.form.DataView;
import com.newrol.form.MenuForm;
import com.newrol.form.MenuPortalForm;
import com.newrol.form.PanelForm;
import com.newrol.form.PortalPanelesForm;
import com.newrol.manager.MenuManager;
import com.newrol.manager.MenuPortalManager;
import com.newrol.manager.PortalPanelesManager;

/**
 * Menu Controller
 * 
 * Author:Belasoft
 * 
 * Esta clase manejara las operaciones de Menu en Portales.
 */
@Controller
public class MenuController extends GeneralOperationsController{
	

	@Autowired
	private MenuManager menuManager;
	
	@Autowired
	private MenuPortalManager menuPortalManager;
	
	@Autowired
	private PortalPanelesManager portalpanelesManager;
	
	@RequestMapping(value = "portales/menu", method = RequestMethod.GET)
	public @ResponseBody List<MenuForm> getMenues(HttpServletRequest  request) {

		List<MenuForm> menus = menuManager.getAll();
		return menus;
		
	}

	@RequestMapping(value = "portales/menu/{id}", method = RequestMethod.GET)
	public @ResponseBody MenuForm getMenu(HttpServletRequest request, @PathVariable("id") String id) {

		MenuForm menu = menuManager.getById(Integer.parseInt(id));
		return menu;

	}
	@RequestMapping(value = "portales/menuByPortal/{id}", method = RequestMethod.GET)
	public @ResponseBody DataView getMenuByPortalId(HttpServletRequest request, @PathVariable("id") Integer id) {
		
		DataView respuesta = new DataView();
		List<MenuPortalForm> menues = menuPortalManager.getMenuesByPortalId(id);
		List<PortalPanelesForm> paneles = portalpanelesManager.getPanelesByPortalId(id);
				
		respuesta.addResponse("menues", menues);
		respuesta.addResponse("paneles", paneles);
		return respuesta;

	}

	@RequestMapping(value = "portales/menu", method = RequestMethod.POST)
	public @ResponseBody DataView save(@RequestBody MenuForm menu,HttpServletRequest  request) {
		
		DataView respuesta = new DataView();
		try {
			menuManager.saveOrUpdate(menu);
		}catch (ConstraintViolationException e) {
			respuesta.setError("El nombre del menu está siendo utilizando");
			respuesta.setTypeResponse("errorMenuRepetido");
			
		} catch (Exception e){
			respuesta.setError("Hubo un problema, por favor intente mas tarde.");
		}
		return respuesta;
		
	}
	
//	@RequestMapping(value="portales/menu/archivo", method = RequestMethod.POST)
//    public void UploadFile(MultipartHttpServletRequest request, HttpServletResponse response) {
//
//		String UPLOADED_FOLDER = "C://Proyecto Alexis/generalRolIt/src/main/webapp/uploadedFiles/";
//		
//		Iterator<String> itr=request.getFileNames();
//
//        MultipartFile file=request.getFile(itr.next());
//
//        String fileName=file.getOriginalFilename();
//        System.out.println(fileName);
//        
//        try {
//
//            byte[] bytes = file.getBytes();
//            Path path = Paths.get(UPLOADED_FOLDER + file.getOriginalFilename());
//            Files.write(path, bytes);
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
	
	@RequestMapping(value = "portales/menu", method = RequestMethod.PUT)
	public @ResponseBody DataView update(@RequestBody MenuForm menu, HttpServletRequest  request) {
		DataView respuesta = new DataView();
		try {
			menuManager.update(menu);
		}catch(Exception e){
			if(e.getCause() instanceof ConstraintViolationException){
				respuesta.setError("El nombre del menu está siendo utilizando.");
				
			} else {
				respuesta.setError("Hubo un problema, por favor intente mas tarde.");
			}
		}
		return respuesta;
		
	}
	
	@RequestMapping(value = "portales/create/menu", method = RequestMethod.GET)
	public @ResponseBody MenuForm create(HttpServletRequest request) {

		return menuManager.create();

	}
	
	@RequestMapping(value = "portales/delete/menu/{id}", method = RequestMethod.GET)
	public @ResponseBody String  delete(HttpServletRequest  request, @PathVariable("id") String id) {
		return menuManager.delete(Integer.parseInt(id));
	}

	public MenuManager getMenuManager() {
		return menuManager;
	}

	public void setMenuManager(MenuManager menuManager) {
		this.menuManager = menuManager;
	}

	public MenuPortalManager getMenuPortalManager() {
		return menuPortalManager;
	}

	public void setMenuPortalManager(MenuPortalManager menuPortalManager) {
		this.menuPortalManager = menuPortalManager;
	}

}
