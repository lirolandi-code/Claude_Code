package com.newrol.form;

public enum TipoData {
	Alfanumerico(1,"Alfanumerico"), NumericoSigno(2,"NumericoSigno"), PorcentajeFirst(2,"PorcentajeFirst"), PorcentajeSecond(3,"PorcentajeSecond"), Label(4,"Label"),Indicador_Pantalla_Principal(5,"PRINC");


	   private Integer value;
	   private String message;

	   TipoData (Integer value, String message){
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