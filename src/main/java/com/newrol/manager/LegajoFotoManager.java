package com.newrol.manager;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.newrol.form.LegajoFotoForm;

public interface LegajoFotoManager {

	LegajoFotoForm getById(int numero);
	
	int saveOrUpdate (LegajoFotoForm form);
	void delete (LegajoFotoForm form);


	List<LegajoFotoForm> getAll();

	public LegajoFotoForm saveFile(MultipartFile file, int legajo) throws IOException;
	public LegajoFotoForm getByLegajo(Integer legajo);
   // public void deleteFotoLegajo (List<Integer> ids);



		
}
