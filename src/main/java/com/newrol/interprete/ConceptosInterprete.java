package com.newrol.interprete;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("conceptosInterprete")
public class ConceptosInterprete {
	
	@Autowired
	private ConceptosInterpreteForCommunicate interpreteCom;
	@Autowired
	private ConceptosInterpreteForView interpreteView;
	
	public ConceptosInterpreteForCommunicate getInterpreteCom() {
		return interpreteCom;
	}
	public void setInterpreteCom(ConceptosInterpreteForCommunicate interpreteCom) {
		this.interpreteCom = interpreteCom;
	}
	public ConceptosInterpreteForView getInterpreteView() {
		return interpreteView;
	}
	public void setInterpreteView(ConceptosInterpreteForView interpreteView) {
		this.interpreteView = interpreteView;
	}
	
	
	
}