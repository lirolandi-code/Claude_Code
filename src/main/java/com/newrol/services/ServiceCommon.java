package com.newrol.services;

import org.springframework.stereotype.Service;

import com.newrol.exceptions.ConnectorException;
import com.newrol.form.DataView;
import com.newrol.form.TipoRespuestaEnum;

@Service("serviceCommon")

public class ServiceCommon extends ServicesBase {
	public DataView ejecutarEnter(String sessionId) {
		try {
			doEnter(sessionId);
		} catch (ConnectorException ex) {
			return getError(ex.getMessage());

		}
		return null;
	}
	
	public DataView getError(String ex) {
		DataView modelView = new DataView();
		modelView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
		modelView.setError(ex);

		return modelView;
	}
}
