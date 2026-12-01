package com.newrol.form;

public enum VariablesEnum {
	DIR_GRABACION_DOCUMENTOS(1,"DIR_GRABACION_DOCUMENTOS"), DIR_GRABACION_DOCUMENTOS_ASISTENCIAS(2,"DIR_GRABACION_DOCUMENTOS_ASISTENCIAS"), DIR_GRABACION_FOTOS_LEGAJOS(3,"DIR_GRABACION_FOTOS_LEGAJOS"), 
	DIR_GRABACION_DOCUMENTOS_PATOLOGIAS(4,"DIR_GRABACION_DOCUMENTOS_PATOLOGIAS"),
	DIR_GRABACION_DOCUMENTOS_AVANCES(4,"DIR_GRABACION_DOCUMENTOS_AVANCES"),
	DIR_GRABACION_CHAT_DOCUMENTOS(4,"DIR_GRABACION_CHAT_DOCUMENTOS"),
	DIR_GRABACION_DOCUMENTOS_TAREAS(
			5,
			"DIR_GRABACION_DOCUMENTOS_TAREAS"
	),;

	private Integer value;
	   private String message;

	   VariablesEnum (Integer value, String message){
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