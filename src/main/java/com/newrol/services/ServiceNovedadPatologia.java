package com.newrol.services;


import java.util.List;

import com.newrol.form.PatologiaForm;
import com.newrol.model.NovedadPatologia;
import com.newrol.model.Patologia;


public interface ServiceNovedadPatologia extends GenericService<NovedadPatologia> {

	NovedadPatologia findByNroNovedad(Integer nronovedad);

	List<NovedadPatologia> findByPatologia(Patologia patologia);

}
