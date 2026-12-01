package com.newrol.dao;

import java.util.List;

import com.newrol.form.PatologiaForm;
import com.newrol.model.NovedadPatologia;
import com.newrol.model.Patologia;

public interface NovedadPatologiaDao extends GenericDao<NovedadPatologia> {

	NovedadPatologia findByNroNovedad(Integer nronovedad);

	List<NovedadPatologia> findByPatologia(Patologia patologia);


}