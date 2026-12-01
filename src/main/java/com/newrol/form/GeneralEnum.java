package com.newrol.form;

public enum GeneralEnum {
	Pagination_Bottom(1,"BOTTOM.."), Pagination_More(2,"MORE..."), Pagination_More_Sign(3,"+")
	, Pagination_Mas(4,"MAS.."), Pagination_Final(5,"FINAL"),Pagination_Final_Sign(6,"-"),Pagination_Mas_SPA_ACENTO(7,"MÁS.."),Login_Error(8,"CPF1121"),Login_Error_Friendly(9,"Usuario o Password incorrecto"),
	Pagination_More_char(10,"m"),F12(11,"F12=Anterior"),F15(12,"F15=Ignora"),F13(13,"F13=Salir"),F3(14,"F3=Salir"),Login_Error2(15,"CPF1296"),Incorrect_Password(15,"CPF1107"),Omitir(16,"F15=Ignora"),Historia(16,"F8=Historia");

	   private Integer value;
	   private String message;

	   GeneralEnum (Integer value, String message){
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
