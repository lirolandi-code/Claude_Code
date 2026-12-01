package com.newrol.interprete;

public class NovedadInterprete {

	private NovedadInterpreteForCommunicate interpreteCom=new NovedadInterpreteForCommunicate();
	private NovedadInterpreteForView interpreteView=new NovedadInterpreteForView();
	public String getTypeSeccion(){
		return null;
	}
	public NovedadInterpreteForCommunicate getInterpreteCom() {
		return interpreteCom;
	}
	public void setInterpreteCom(NovedadInterpreteForCommunicate interpreteCom) {
		this.interpreteCom = interpreteCom;
	}
	public NovedadInterpreteForView getInterpreteView() {
		return interpreteView;
	}
	public void setInterpreteView(NovedadInterpreteForView interpreteView) {
		this.interpreteView = interpreteView;
	}
	
	
}
