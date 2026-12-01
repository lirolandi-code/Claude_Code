package com.newrol.dao.impl;

import java.math.BigInteger;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Disjunction;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.LiquidacionWorkflowDao;
import com.newrol.model.LiquidacionEstados;
import com.newrol.model.LiquidacionTareas;
import com.newrol.model.LiquidacionTipos;
import com.newrol.model.LiquidacionWorkflow;


@Transactional
@Repository("liquidacionWorkflowDao")
public class LiquidacionWorkflowDaoImpl implements LiquidacionWorkflowDao{
	
	private SessionFactory sessionFactory;
	
	@Autowired
	public LiquidacionWorkflowDaoImpl(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}
	
	@Override
	public LiquidacionWorkflow getById(Integer id) {
		final Session session =  sessionFactory.getCurrentSession();
		return (LiquidacionWorkflow) session.get(LiquidacionWorkflow.class, id);
	}

	@Override
	public List<LiquidacionWorkflow> getAll(String codLiquidacion) {
		final Session session =  sessionFactory.getCurrentSession();
		Criteria ct = session.createCriteria(LiquidacionWorkflow.class);
		ct.add(Restrictions.eq("codigo", codLiquidacion));
		List<LiquidacionWorkflow> result = ct.list();
		
		return result;
	}

	@Override
	public List<LiquidacionTipos> getTipos(String tipo) {
		final Session session =  sessionFactory.getCurrentSession();
		Criteria ct = session.createCriteria(LiquidacionTipos.class);
		ct.add(Restrictions.eq("tipo", tipo));
		List<LiquidacionTipos> result = ct.list();
		
		return result;
	}

	@Override
	public List<LiquidacionTareas> getTareasPorTipo(Integer tipo) {
		final Session session =  sessionFactory.getCurrentSession();
		Criteria ct = session.createCriteria(LiquidacionTareas.class);
		
		ct.createAlias("liquidacionTipo", "tipo")
        .add(Restrictions.eq("tipo.id", tipo));        

		List<LiquidacionTareas> result = ct.list();
		
		return result;
	}

	@Override
	public void insert(LiquidacionWorkflow workNew) {
		final Session session =  sessionFactory.getCurrentSession();
		session.save(workNew);
	}

	@Override
	public void updateTarea(LiquidacionWorkflow work) {
		final Session session =  sessionFactory.getCurrentSession();
		session.update(work);
	}

	@Override
	public void delete(String codLiquidacion) {
		final Session session =  sessionFactory.getCurrentSession();
		//Query query = session.createSQLQuery("DELETE FROM liquidaciontareasestados w WHERE codigo='"+codLiquidacion+"' AND EXISTS (SELECT 1 FROM liquidaciontareas ta JOIN liquidaciontipos ti ON ta.idLiquidacionTipo = ti.id WHERE w.idLiquidacionTarea = ta.id AND ti.id ="+tipo+")");
		Query query = session.createSQLQuery("DELETE FROM liquidaciontareasestados WHERE codigo='"+codLiquidacion+"'");
		
		query.executeUpdate();
	}

	@Override
	public Integer getLastId() {
		final Session session =  sessionFactory.getCurrentSession();
		Integer lastId = (int) ((BigInteger) session.createSQLQuery("SELECT LAST_INSERT_ID()").uniqueResult()).longValue();
		return lastId;
	}

	@Override
	public LiquidacionWorkflow getByIdEvento(int idEvento) {
		final Session session = sessionFactory.getCurrentSession();
		Criteria ct = session.createCriteria(LiquidacionWorkflow.class);
		
		ct.add(Restrictions.eq("idEvento", idEvento));       

		LiquidacionWorkflow result = (LiquidacionWorkflow) ct.uniqueResult();
		return result;
	}
}
