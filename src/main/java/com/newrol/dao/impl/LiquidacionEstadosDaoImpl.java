package com.newrol.dao.impl;


import java.io.Serializable;
import java.util.List;

import com.newrol.model.LiquidacionProcesosActivos;
import com.newrol.model.MenuBotoneraLiquidaciones;
import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.hibernate.type.StandardBasicTypes;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.dao.LiquidacionEstadosDao;
import com.newrol.model.LiquidacionEstados;

@Transactional
@Repository("liquidacionEstadosDao")
public class LiquidacionEstadosDaoImpl extends GenericDaoImpl<LiquidacionEstados> implements LiquidacionEstadosDao{

	@Override
	public LiquidacionProcesosActivos chequearValorizar() {
		Criteria ct = getSession().createCriteria(LiquidacionProcesosActivos.class);
		ct.add(Restrictions.eq("proceso", "VALORIZACION"));
		LiquidacionProcesosActivos result = (LiquidacionProcesosActivos) ct.uniqueResult();
		return result;
	}

	@Override
	public List<MenuBotoneraLiquidaciones> getBotoneraLiquidaciones() {
		Criteria ct = getSession().createCriteria(MenuBotoneraLiquidaciones.class);
		List<MenuBotoneraLiquidaciones> result = (List<MenuBotoneraLiquidaciones>) ct.list();
		return result;
	}


	public LiquidacionEstados getPorcentajeByCodigo(String codLiquidacion) {
		Criteria ct = getSession().createCriteria(LiquidacionEstados.class);
		ct.add(Restrictions.eq("codigo", codLiquidacion));
		LiquidacionEstados result = (LiquidacionEstados) ct.uniqueResult();
		
		return result;
	}

	@Override
	public Serializable saveManual(LiquidacionEstados ent) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected Class<LiquidacionEstados> getEntityClass() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public LiquidacionEstados getByCodigo(String codLiquidacion) {
		Criteria ct = getSession().createCriteria(LiquidacionEstados.class);
		ct.add(Restrictions.eq("codigo", codLiquidacion));
		LiquidacionEstados result = (LiquidacionEstados) ct.uniqueResult();
		
		return result;
	}
}
