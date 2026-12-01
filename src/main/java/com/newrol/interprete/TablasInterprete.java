package com.newrol.interprete;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("tablasInterprete")
public class TablasInterprete {
	
	@Autowired
	private TablasInterpreteForCommunicate interpreteCom;
	@Autowired
	private TablasInterpreteForView interpreteView;
	
	public TablasInterpreteForCommunicate getInterpreteCom() {
		return interpreteCom;
	}
	public void setInterpreteCom(TablasInterpreteForCommunicate interpreteCom) {
		this.interpreteCom = interpreteCom;
	}
	public TablasInterpreteForView getInterpreteView() {
		return interpreteView;
	}
	public void setInterpreteView(TablasInterpreteForView interpreteView) {
		this.interpreteView = interpreteView;
	}
	
	
	
}