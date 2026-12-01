package com.newrol.dao.impl;

import java.io.Serializable;
import java.util.List;

import javax.annotation.Resource;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.ReplicationMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.GenericDao;
import com.newrol.model.NovedadPatologia;

public abstract class GenericDaoImpl<E> implements GenericDao<E> {

	@Autowired
	@Resource(name = "sessionFactory")
	private SessionFactory sessionFactory;
	
	protected abstract Class<E> getEntityClass ();
	
	@Transactional
	public void save(E ent){
		getSession().save(ent);
	}

	@Transactional
	public void saveWithId(E ent){
		getSession().save(ent);
		getSession().replicate(ent,ReplicationMode.EXCEPTION);

	}
	@Transactional
	public void saveOrUpdate(E ent){
		getSession().saveOrUpdate(ent);
	}

	@Transactional
	public void delete(E ent){
		getSession().delete(ent);
	}
	@SuppressWarnings("unchecked")
	@Transactional
	public List<E> getAll(){
		Criteria ct = getSession().createCriteria(getEntityClass()); 
		
		return ct.list();
	}

	protected Session getSession(){
		return sessionFactory.getCurrentSession();
	}
	
	@SuppressWarnings("unchecked")
	@Transactional
	@Override
	public E findById(int id){
		Criteria ct = getSession().createCriteria(getEntityClass()); 
		ct.add(Restrictions.eq("id", id));
		
		return (E) ct.uniqueResult();
		

	}
	public void flush(){
		getSession().flush();
	}

}
