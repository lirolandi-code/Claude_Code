package com.newrol.manager.impl;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mysql.jdbc.exceptions.MySQLIntegrityConstraintViolationException;
import com.newrol.form.DataView;
import com.newrol.form.IndicadorDependenciasForm;
import com.newrol.form.IndicadorForm;
import com.newrol.form.MenuForm;
import com.newrol.form.MenuItemForm;
import com.newrol.form.MenuItemListadoForm;
import com.newrol.form.mapper.IndicadorMapper;
import com.newrol.form.mapper.MenuMapper;
import com.newrol.manager.IndicadorManager;
import com.newrol.manager.MenuManager;
import com.newrol.manager.PortalManager;
import com.newrol.manager.ServicioManager;
import com.newrol.model.Indicador;
import com.newrol.model.IndicadorDependencias;
import com.newrol.model.Menu;
import com.newrol.model.MenuItem;
import com.newrol.model.MenuItemListado;
import com.newrol.model.MenuPortal;
import com.newrol.model.Portal;
import com.newrol.model.Servicio;
import com.newrol.services.ServiceIndicador;
import com.newrol.services.ServiceIndicadorDependencia;
import com.newrol.services.ServiceMenu;
import com.newrol.services.ServiceMenuItem;
import com.newrol.services.ServiceMenuPortal;

@Service("indicadorManager")
public class IndicadorManagerImpl implements IndicadorManager {

	@Autowired
	ServiceIndicador indicadorService;
	@Autowired
	ServiceIndicadorDependencia indicadorDependenciaService;




	protected IndicadorMapper getMapper() {
		return new IndicadorMapper();
	}

	@Override
	@Transactional
	public IndicadorForm getById(int id) {
		return getMapper().getForm(indicadorService.findById(id));
	}

	@Override
	public List<IndicadorForm> getAll() {
		List<Indicador> lista = indicadorService.getAll();
		return getMapper().getFormList(lista);
	}

	@Transactional
	public void saveOrUpdate(IndicadorForm indicadorForm) {
		DataView respuesta = new DataView();

		Indicador indicador = getMapper().getEntidad(indicadorForm);
		indicadorService.saveOrUpdate(indicador);
		
	}

	@Transactional
	public void update(IndicadorForm indicadorForm) {
		DataView respuesta = new DataView();
		Indicador indicador = indicadorService.findById(indicadorForm.getId());
		checkAndDeleteIndicadoresDependencia(indicador, indicadorForm);
		addIndicadoresDependencia(indicador, indicadorForm);
		getMapper().updateEntidad(indicador, indicadorForm);

	}
	
	public void checkAndDeleteIndicadoresDependencia(Indicador indicador,IndicadorForm indicadorForm) {
		boolean stillExists = false;
		if (indicador.getIndicadores() != null && indicador.getIndicadores().size() > 0) {
			Iterator<IndicadorDependencias> i = indicador.getIndicadores().iterator();
			while (i.hasNext()) {
				IndicadorDependencias indicadorDependencia = i.next(); // must be called before you can
												// call i.remove()
				stillExists = false;
				for (IndicadorDependenciasForm indicadorDependenciaForm : indicadorForm.getIndicadores()) {
					if (indicadorDependencia.getId() == indicadorDependenciaForm.getId()) {
						stillExists = true;
						indicadorDependencia.setColor(indicadorDependenciaForm.getColor());
						indicadorDependencia.setFinalBanda(indicadorDependenciaForm.getFinalBanda());
						indicadorDependencia.setInicioBanda(indicadorDependenciaForm.getInicioBanda());

						break;
					}
				}
				if (stillExists == false) {
					i.remove();
				}
			}
		}

	}

	public void addIndicadoresDependencia(Indicador indicador, IndicadorForm indicadorForm) {
		boolean needToAdd = false;
        if (indicadorForm.getIndicadores()!=null){
    		for (IndicadorDependenciasForm indicadorDependenciasForm : indicadorForm.getIndicadores()) {
    			needToAdd = true;
    			for (IndicadorDependencias indicadorDependencia : indicador.getIndicadores()) {
    				if (indicadorDependencia.getId() == indicadorDependenciasForm.getId()) {
    					needToAdd = false;
    					break;
    				}
    			}

    			if (needToAdd == true) {
    				IndicadorDependencias indicadorDependencia =new IndicadorDependencias();
    				indicadorDependencia.setIndicador(indicador);
    				indicadorDependencia.setColor(indicadorDependenciasForm.getColor());
    				indicadorDependencia.setFinalBanda(indicadorDependenciasForm.getFinalBanda());
    				indicadorDependencia.setInicioBanda(indicadorDependenciasForm.getInicioBanda());


    				indicadorDependenciaService.saveOrUpdate(indicadorDependencia);
    			}
    		}       	
        }

	}	



	

	@Override
	public IndicadorForm create() {
		IndicadorForm indicador = new IndicadorForm();

		return indicador;
	}

	



	@Override
	public String delete(int id) {
		Indicador indicador = new Indicador();
		indicador.setId(id);
		return indicadorService.delete(indicador);
	}

}