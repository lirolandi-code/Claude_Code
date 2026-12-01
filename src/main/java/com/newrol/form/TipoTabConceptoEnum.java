package com.newrol.form;

public enum TipoTabConceptoEnum {
	TabDefinicion(1,"DEF"),
	TabCalculo(2,"CAL"),
	TabAutomatica(3,"AUT");
	


	   private Integer value;
	   private String message;

	   TipoTabConceptoEnum (Integer value, String message){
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