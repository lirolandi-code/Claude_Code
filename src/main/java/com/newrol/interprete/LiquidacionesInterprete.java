package com.newrol.interprete;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("liquidacionesInterprete")
public class LiquidacionesInterprete {
	
	@Autowired
	private LiquidacionesInterpreteForCommunicate interpreteCom;
	@Autowired
	private LiquidacionesInterpreteForView interpreteView;
	
	public LiquidacionesInterpreteForCommunicate getInterpreteCom() {
		return interpreteCom;
	}
	public void setInterpreteCom(LiquidacionesInterpreteForCommunicate interpreteCom) {
		this.interpreteCom = interpreteCom;
	}
	public LiquidacionesInterpreteForView getInterpreteView() {
		return interpreteView;
	}
	public void setInterpreteView(LiquidacionesInterpreteForView interpreteView) {
		this.interpreteView = interpreteView;
	}
	
	
	
}