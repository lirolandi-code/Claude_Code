package com.newrol.services;


import java.util.List;

import com.newrol.model.LiquidacionTareaUsuarios;


public interface ServiceLiquidacionTareaUsuarios extends GenericService<LiquidacionTareaUsuarios> {
	
	List<LiquidacionTareaUsuarios> getByIdLiquidacionTarea(Integer idLiquidacionTarea);
}
