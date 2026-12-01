package com.newrol.dao;

import com.newrol.model.Memo;

public interface MemoDao extends GenericDao<Memo> {

	Memo findByTexto(String texto);

}