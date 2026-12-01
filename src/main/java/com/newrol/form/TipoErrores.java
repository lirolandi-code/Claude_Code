package com.newrol.form;

public enum TipoErrores {
	Limite_Lista(1,"Se encuentra en el final de la lista..."),
	CopyRight(2,"(C)COPYRIGHT"),
	CopyRight_2(2,"(C) COPYRIGHT"),
	CopyRight_3(2,"HT ALBERTO H. ROLANDI 2002-2005"),
	INTRO(3,"INTRO"),
	NODISPONIBLES(4,"Datos no disponibles, no se ejecuta la opción."),
	NOHALLADOS(5,"Datos no hallados, no se ejecuta la opción."),
	Principio_Lista(6,"SE ENCUENTRA EN EL PRINCIPIO DE LA LISTA..."),
	No_Liquidaciones(7,"No existen Liq");
																			

	   private Integer value;
	   private String message;

	   TipoErrores (Integer value, String message){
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