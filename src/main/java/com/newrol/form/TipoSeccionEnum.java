package com.newrol.form;

public enum TipoSeccionEnum {
	Principal(1,"principal"), Familiar(7,"familiar"), Periodo(2,"periodo"), Licencia(3,"licencia"), PeriodoJustificado(4,"periodoJustificado"), 
	 PeriodoFull(5,"periodoFull"), ConfirmacionDomicilio(6,"confirmacionConDomicilio"),PeriodoJustificadoConleyenda(8,"periodoJustificadoConLeyenda"),FinSecciones(-1,"noInterpretado");


	   private Integer value;
	   private String message;

	   TipoSeccionEnum (Integer value, String message){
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