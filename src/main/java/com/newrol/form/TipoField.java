package com.newrol.form;

public enum TipoField {
	Input(1,"input"),
	Porcentaje(2,"porcentaje"),
	InputWithSearch(3,"inputWithSearch"),
	PorcentajeHijo(4,"porcentajeHijo"),
	hasNext(5,"hasNext"),
	fechaIndicator(6,"/"),
	fecha (7,"fecha"),
	Fecha_Completa_Indicador (8,"ddmmaaaa"),
	Memo(9,"Memo"),
	Documento(10,"Documento"),
	Input_Text(10,"inputText");



	   private Integer value;
	   private String message;

	   TipoField (Integer value, String message){
	       setValue(value);
	       setMessage(message);
	   }

	   public void setMessage(String message) {
	       this.message = message;
	   }
	   public String getMessage() {
	       return message;
	   }

	   public void setValue(Integer value) {
	       this.value = value;
	   }
	   public Integer getValue() {
	       return value;
	   }
	}