package com.newrol.dao;

import java.io.Serializable;
import java.util.List;

public interface GenericDao<E> {

	public void save(E ent);

	
	public void saveOrUpdate(E ent);
	
	public List<E> getAll();
	
	public E findById(int id);

	public void delete(E dto);
	Serializable saveManual(E ent);
	public void flush();

}