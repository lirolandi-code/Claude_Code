package com.newrol.interprete;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("admNovedadesInterprete")
public class AdmNovedadesInterprete {
	
	@Autowired
	private AdmNovedadesInterpreteForCommunicate interpreteCom;
	@Autowired
	private AdmNovedadesInterpreteForView interpreteView;
	
	public String getTypeSeccion(){
		return null;
	}
	public AdmNovedadesInterpreteForCommunicate getInterpreteCom() {
		return interpreteCom;
	}
	public void setInterpreteCom(AdmNovedadesInterpreteForCommunicate interpreteCom) {
		this.interpreteCom = interpreteCom;
	}
	public AdmNovedadesInterpreteForView getInterpreteView() {
		return interpreteView;
	}
	public void setInterpreteView(AdmNovedadesInterpreteForView interpreteView) {
		this.interpreteView = interpreteView;
	}
	
}
