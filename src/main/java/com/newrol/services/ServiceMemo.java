package com.newrol.services;


import com.newrol.model.Memo;


public interface ServiceMemo extends GenericService<Memo> {

	Memo findByTexto(String texto);
}
