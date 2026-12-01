package com.newrol.dao;

import com.newrol.model.LegajoFoto;

public interface LegajoFotoDao extends GenericDao<LegajoFoto> {

	public LegajoFoto findByLegajo(Integer legajo);

}