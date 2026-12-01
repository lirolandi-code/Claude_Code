package com.newrol.interprete;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("liquidacionesMovInterprete")
public class LiquidacionesMovInterprete {
	
	@Autowired
	private LiquidacionesMovInterpreteForCommunicate interpreteCom;
	@Autowired
	private LiquidacionesMovInterpreteForView interpreteView;
	public LiquidacionesMovInterpreteForCommunicate getInterpreteCom() {
		return interpreteCom;
	}
	public void setInterpreteCom(LiquidacionesMovInterpreteForCommunicate interpreteCom) {
		this.interpreteCom = interpreteCom;
	}
	public LiquidacionesMovInterpreteForView getInterpreteView() {
		return interpreteView;
	}
	public void setInterpreteView(LiquidacionesMovInterpreteForView interpreteView) {
		this.interpreteView = interpreteView;
	}
	

	
	
	
}