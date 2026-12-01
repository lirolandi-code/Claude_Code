package com.newrol.form;

import java.util.List;

public class OpcionesCalculoWithFields {
	String opcion;
	List<LiquidacionFormField> selected;
	List<LiquidacionFormField> fields;
	
	public String getOpcion() {
		return opcion;
	}

	public void setOpcion(String opcion) {
		this.opcion = opcion;
	}
	
	public List<LiquidacionFormField> getSelected() {
		return selected;
	}

	public void setSelected(List<LiquidacionFormField> selected) {
		this.selected = selected;
	}

	public List<LiquidacionFormField> getFields() {
		return fields;
	}

	public void setFields(List<LiquidacionFormField> fields) {
		this.fields = fields;
	}

}
