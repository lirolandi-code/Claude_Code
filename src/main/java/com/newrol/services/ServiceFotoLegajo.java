package com.newrol.services;

import java.util.List;

import com.newrol.model.Foto;
import com.newrol.model.LegajoFoto;

public interface ServiceFotoLegajo extends GenericService<LegajoFoto> {

	public LegajoFoto findByLegajo(Integer legajo);
	public void saveFoto(Foto ent);

}
