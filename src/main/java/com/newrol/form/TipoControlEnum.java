package com.newrol.form;

public enum TipoControlEnum {
	Input(1,"InputText"),
	F4Lista(2,"F4=Lista"),
	F4ListaV2(3,"F4: Lista"),
	SignoPorcentaje(4,"Signo (+ -)"),
	Label(5,"label"),
	Unlock(5,"UNLOCKKEYBOARD"),
	Signo(6,"Signo (+ -)"),
	Informativo(7,"_I"),
	Memo(9,"M_"),
	Documento(10,"D_"),
	F1_Confirma(11,"F1=Confirma"),
	UnlockShort(12,"UNLOCK"),
	F4(13,"F4"),
	F4Equals(2,"F4=");




	   private Integer value;
	   private String message;

	   TipoControlEnum (Integer value, String message){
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