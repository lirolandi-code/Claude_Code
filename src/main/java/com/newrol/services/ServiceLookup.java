package com.newrol.services;

import com.newrol.model.Lookup;

public interface ServiceLookup extends GenericService<Lookup> {

	Lookup findByCodigo(String codigoLookup,String codigo);

}
