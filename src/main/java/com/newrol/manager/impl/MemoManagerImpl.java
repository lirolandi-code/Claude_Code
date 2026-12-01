package com.newrol.manager.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.form.MemoForm;
import com.newrol.form.mapper.MemoMapper;
import com.newrol.manager.MemoManager;
import com.newrol.model.Memo;
import com.newrol.services.ServiceMemo;

@Service("memoManager")
public class MemoManagerImpl implements MemoManager {

	@Autowired
	ServiceMemo memoService;
	
	public MemoManagerImpl() {
		
	}
	
	protected ServiceMemo getService(){
		return memoService;
	}

	protected MemoMapper getMapper(){
		return new MemoMapper();
	}

	@Override
	public MemoForm getById(int numero) {
		return getMapper().getForm(memoService.findById(numero));
	}

	@Override
	public int saveOrUpdate(MemoForm memo) {
		Memo entidad = getMapper().getEntidad(memo);
		memoService.saveOrUpdate(entidad);
		return entidad.getId();
	}
	@Override
	public int saveManual(MemoForm memo) {
		Memo entidad = getMapper().getEntidad(memo);
		memoService.saveManual(entidad);
		return entidad.getId();
	}

	@Override
	public List<MemoForm> getAll() {
		List<Memo> lista = memoService.getAll();
		return getMapper().getFormList(lista);
	}

	@Override
	public MemoForm getByTexto(String texto) {
		return getMapper().getForm(memoService.findByTexto(texto));
	}

	public ServiceMemo getMemoService() {
		return memoService;
	}

	public void setMemoService(ServiceMemo memoService) {
		this.memoService = memoService;
	}

	@Override
	public int save(MemoForm memo) {
		Memo entidad = getMapper().getEntidad(memo);
		memoService.save(entidad);
		return entidad.getId();
	}
	
}