package com.newrol.interprete;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("liquidacionesCierreInterprete")
public class LiquidacionesCierreInterprete {
	
	@Autowired
	private LiquidacionesCierreInterpreteForCommunicate interpreteCom;
	@Autowired
	private LiquidacionesCierreInterpreteForView interpreteView;
	
	public LiquidacionesCierreInterpreteForCommunicate getInterpreteCom() {
		return interpreteCom;
	}
	public void setInterpreteCom(LiquidacionesCierreInterpreteForCommunicate interpreteCom) {
		this.interpreteCom = interpreteCom;
	}
	public LiquidacionesCierreInterpreteForView getInterpreteView() {
		return interpreteView;
	}
	public void setInterpreteView(LiquidacionesCierreInterpreteForView interpreteView) {
		this.interpreteView = interpreteView;
	}
	
	
	
}