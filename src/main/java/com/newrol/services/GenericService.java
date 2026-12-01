package com.newrol.services;

import java.io.Serializable;
import java.util.List;



public interface GenericService<E> {

	String save(E dto);
	
	public List<E> getAll();
	
	public E findById(int id);

	String saveOrUpdate(E dto);
	String delete(E dto);
	Serializable saveManual(E dto);



}
