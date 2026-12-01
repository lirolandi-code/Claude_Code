package com.newrol.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.newrol.form.DataView;
import com.newrol.form.Login;
import com.newrol.services.ServiceNovedades;


@Controller
public class InicioController {

	@Autowired
	ServiceNovedades serviceNovedades;
	
	@RequestMapping("/version")
	public ModelAndView getVersion(){
		return new ModelAndView("version");
	}
	
	@RequestMapping(value = "/connectToNovedades", method = RequestMethod.GET)
	public @ResponseBody DataView connectToNovedades() {
		Login credentials = new Login();
		DataView loginResponse=serviceNovedades.getPantallaPrincipal(credentials);
		
		return loginResponse;
	}
	
	
	@RequestMapping("/prueba")
	public @ResponseBody String prueba2()
	{
		return "OK2";
	}

	
	@RequestMapping(value = "/findAll", method = RequestMethod.GET)
	public @ResponseBody	List<String> findAll(){
		List<String> listaPrueba = new ArrayList<String>();
		listaPrueba.add("EStp");
		listaPrueba.add("es");
		listaPrueba.add("una");
		listaPrueba.add("prueba");
		return listaPrueba; 
	}

	@RequestMapping(value = "/llamarServicio", method = RequestMethod.GET)
	public @ResponseBody	List<String> llamarServicioExterno(){

//		RestTemplate restTemplate = new RestTemplate();
		//ObjetoTipo[] array = restTemplate.getForObject("Servicio" , ObjetoTipo[].class);
				
		return null;

	}

	
	
	
	
}
