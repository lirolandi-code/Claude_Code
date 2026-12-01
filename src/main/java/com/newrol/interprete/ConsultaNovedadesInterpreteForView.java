package com.newrol.interprete;

import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.springframework.stereotype.Service;

import com.newrol.form.DataView;
import com.newrol.form.ErrorEnum;
import com.newrol.form.GeneralEnum;
import com.newrol.form.RowSelected;
import com.newrol.form.TipoControlEnum;
import com.newrol.form.TipoData;
import com.newrol.form.TipoField;
import com.newrol.form.TipoRespuestaEnum;

@Service("consultaNovedadesInterpreteForView")
public class ConsultaNovedadesInterpreteForView extends InterpreteForView {

	public DataView getListado(String screen) {
		DataView dataForView = new DataView();
		if (!haveError(screen)) {
			JSONArray fields = getFields(screen);
			dataForView.addResponse(getListado(fields, false));
			dataForView.setTypeResponse(TipoRespuestaEnum.Listado.getMessage());
			dataForView.setOpcionesDisponibles(getOpcionesDisponibles(fields));

		} else {
			dataForView.setTypeResponse(TipoRespuestaEnum.Error.getMessage());
			dataForView.setError(getErrorMessage(screen));

		}
		return dataForView;
	}
}