package com.newrol.services.impl;

import java.io.Serializable;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.GenericDao;
import com.newrol.services.GenericService;



public abstract class GenericServiceImpl<E> implements GenericService<E> {

	@SuppressWarnings("rawtypes")
	protected abstract GenericDao getDao() ;

	@Transactional
	@SuppressWarnings("unchecked")
	public String save(E dto) {
		//ErrorRespuestaBean rta = new ErrorRespuestaBean(true);
		getDao().save(dto);
		return "";
		//return rta;
	}
	@Transactional
	@SuppressWarnings("unchecked")
	public Serializable saveManual(E dto) {
		//ErrorRespuestaBean rta = new ErrorRespuestaBean(true);
		return getDao().saveManual(dto);
		//return rta;
	}
	
	@Transactional
	@SuppressWarnings("unchecked")
	public String saveOrUpdate(E dto) {
		//ErrorRespuestaBean rta = new ErrorRespuestaBean(true);
		getDao().saveOrUpdate(dto);
		return "";
		//return rta;
	}
	
	@Transactional
	@SuppressWarnings("unchecked")
	public String delete(E dto) {
		//ErrorRespuestaBean rta = new ErrorRespuestaBean(true);
		getDao().delete(dto);
		return "";
		//return rta;
	}
	
	@SuppressWarnings("unchecked")
	public List<E> getAll() {
		return getDao().getAll();
	}
	
	@SuppressWarnings("unchecked")
	
	public E findById(int id) {
		return (E) getDao().findById(id);
	}
	
	

}
