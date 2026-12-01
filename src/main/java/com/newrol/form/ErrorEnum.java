package com.newrol.form;

public enum ErrorEnum {
		Fin_Lista(1,"Roll up or down past the first or last record in ");

	   private Integer value;
	   private String message;

	   ErrorEnum (Integer value, String message){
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
