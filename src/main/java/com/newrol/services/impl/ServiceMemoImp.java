package com.newrol.services.impl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.newrol.dao.GenericDao;
import com.newrol.dao.MemoDao;
import com.newrol.model.Memo;
import com.newrol.services.ServiceMemo;
	
@Service("serviceMemo")
public class ServiceMemoImp extends GenericServiceImpl<Memo> implements ServiceMemo {

	
	@Autowired
	private MemoDao MemoDao;
	
	@Override
	protected GenericDao getDao() {
		return MemoDao;
	}

	@Override
	public Memo findByTexto(String texto) {
		return MemoDao.findByTexto(texto);
	}

	public MemoDao getMemoDao() {
		return MemoDao;
	}

	public void setMemoDao(MemoDao memoDao) {
		MemoDao = memoDao;
	}
	
}
