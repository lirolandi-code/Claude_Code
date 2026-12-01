package com.newrol.form.mapper;

import java.util.ArrayList;
import java.util.HashSet;

import org.hibernate.LazyInitializationException;

import com.newrol.form.IndicadorForm;
import com.newrol.model.Indicador;
import com.newrol.model.IndicadorDependencias;

public class IndicadorMapper extends MapperImpl<Indicador, IndicadorForm> {

	private IndicadorDependenciaMapper indicadorDependenciasMapper = new IndicadorDependenciaMapper();

	public Indicador getEntidad(IndicadorForm form) {
		Indicador ent = new Indicador();
		if (form != null) {
			if (form.getId() != 0) {
				ent.setId(form.getId());
			}
			ent.setDescripcion(form.getDescripcion());
			ent.setCodigo(form.getCodigo());
			ent.setActivo(form.getActivo());
			ent.setAplicacion(form.getAplicacion());
			ent.setPorDefectoEnDependencias(form.getPorDefectoEnDependencias());
			ent.setTipoDeGraficoEnLegajos(form.getTipoDeGraficoEnLegajos());

			if (form.getIndicadores()!=null){
				ent.setIndicadores(new HashSet<IndicadorDependencias>(indicadorDependenciasMapper.getEntidadList(form.getIndicadores())));
				for (IndicadorDependencias indicadorDependencia : ent.getIndicadores()) {
					indicadorDependencia.setIndicador(ent);
				}
			}




		}
		return ent;
	}

	public Indicador updateEntidad(Indicador ent, IndicadorForm form) {
		if (form != null) {
			if (form.getId() != 0) {
				ent.setId(form.getId());
			}
			ent.setDescripcion(form.getDescripcion());
			ent.setCodigo(form.getCodigo());
			ent.setActivo(form.getActivo());
			ent.setAplicacion(form.getAplicacion());
			ent.setPorDefectoEnDependencias(form.getPorDefectoEnDependencias());
			ent.setTipoDeGraficoEnLegajos(form.getTipoDeGraficoEnLegajos());
		}
		// ent.setMenuPortal(new
		// HashSet<MenuPortal>(menuPortalMapper.getEntidadList(form.getMenuPortales())));
		// for (MenuItem menuItems : ent.getMenuesItems()) {
		// menuItems.setMenu(ent);
		// }
		return ent;
	}

	public IndicadorForm getForm(Indicador ent) {
		IndicadorForm form = new IndicadorForm();
		if (ent != null) {
			form.setId(ent.getId());
			form.setDescripcion(ent.getDescripcion());
			form.setCodigo(ent.getCodigo());
			form.setActivo(ent.getActivo());
			form.setAplicacion(ent.getAplicacion());
			form.setPorDefectoEnDependencias(ent.getPorDefectoEnDependencias());
			form.setTipoDeGraficoEnLegajos(ent.getTipoDeGraficoEnLegajos());
		}
			
		try {
			if (ent.getIndicadores()!=null){
				form.setIndicadores(indicadorDependenciasMapper.getFormList(new ArrayList<IndicadorDependencias>(ent.getIndicadores())));

			}
		} catch (LazyInitializationException e) {
			System.out.println("s");
		}

		return form;
	}

}