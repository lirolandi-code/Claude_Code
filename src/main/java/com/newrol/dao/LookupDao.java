package com.newrol.dao;

import com.newrol.model.Lookup;

public interface LookupDao extends GenericDao<Lookup> {

	Lookup findByCode(String codigoLookup,String codigo);

}