package com.newrol.interprete;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("gapInterprete")
public class GapInterprete {
	
	@Autowired
	private GapInterpreteForCommunicate interpreteCom;
	@Autowired
	private GapInterpreteForView interpreteView;
	
	public String getTypeSeccion(){
		return null;
	}
	public GapInterpreteForCommunicate getInterpreteCom() {
		return interpreteCom;
	}
	public void setInterpreteCom(GapInterpreteForCommunicate interpreteCom) {
		this.interpreteCom = interpreteCom;
	}
	public GapInterpreteForView getInterpreteView() {
		return interpreteView;
	}
	public void setInterpreteView(GapInterpreteForView interpreteView) {
		this.interpreteView = interpreteView;
	}
	
}
