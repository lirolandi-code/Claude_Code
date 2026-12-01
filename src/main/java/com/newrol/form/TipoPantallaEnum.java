package com.newrol.form;

public enum TipoPantallaEnum {
	NuevaNovedad(1,"nuevaNovedad"), NovedadesSinFirma(7,"novedadesSinFirma"), FirmaNovedades(7,"firmaNovedades");


	   private Integer value;
	   private String message;

	   TipoPantallaEnum (Integer value, String message){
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
