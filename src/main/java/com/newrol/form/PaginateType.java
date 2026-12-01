package com.newrol.form;

public enum PaginateType {
	Next(1,"next"), Previous(2,"prev");


	   private Integer value;
	   private String message;

	   PaginateType (Integer value, String message){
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