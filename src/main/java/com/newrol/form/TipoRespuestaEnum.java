package com.newrol.form;

public enum TipoRespuestaEnum {
	NovedadGuardada(1,"novedad-suc"), Listado(2,"list"), Error(3,"error"), SECCIONGUARDADA(4,"seccion-suc"), 
	Fields(5,"fields"), GapPrincipal(6,"principal"), Sesion_Invalida(7,"sesion invalida"), Reporte(8,"reporte"),
	Succ(9,"Succ"), SeleccionNovedad(10,"SeleccionNovedad"), CreaOperador(11, "creaOperador"), SesionBloqueada(12, "Registro en uso,intente mas tarde");


	   private Integer value;
	   private String message;

	   TipoRespuestaEnum (Integer value, String message){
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