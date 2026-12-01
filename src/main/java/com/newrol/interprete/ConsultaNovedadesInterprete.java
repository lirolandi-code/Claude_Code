package com.newrol.interprete;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("consultaNovedadesInterprete")
public class ConsultaNovedadesInterprete {
	
	@Autowired
	private ConsultaNovedadesInterpreteForCommunicate interpreteCom;
	@Autowired
	private ConsultaNovedadesInterpreteForView interpreteView;
	
	public ConsultaNovedadesInterpreteForCommunicate getInterpreteCom() {
		return interpreteCom;
	}
	public void setInterpreteCom(ConsultaNovedadesInterpreteForCommunicate interpreteCom) {
		this.interpreteCom = interpreteCom;
	}
	public ConsultaNovedadesInterpreteForView getInterpreteView() {
		return interpreteView;
	}
	public void setInterpreteView(ConsultaNovedadesInterpreteForView interpreteView) {
		this.interpreteView = interpreteView;
	}
	
	
	
}