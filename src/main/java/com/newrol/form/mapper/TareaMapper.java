package com.newrol.form.mapper;


import java.util.Calendar;
import java.util.Date;

import com.newrol.form.TareaForm;
import com.newrol.model.Categoria;
import com.newrol.model.Equipo;
import com.newrol.model.Tarea;
import com.newrol.model.Usuario;

public class TareaMapper extends MapperImpl<Tarea,TareaForm>{


	public Tarea getEntidad(TareaForm form) {

		Tarea ent = new Tarea();

		if (form != null) {

			if (form.getId() != 0) {
				ent.setId(form.getId());
			}

			ent.setDescripcion(form.getDescripcion());
			ent.setTitulo(form.getTitulo());
			ent.setEstado(form.getEstado());
			if (form.getUsuarioId() != 0) {

				ent.setIdUsuario(
						form.getUsuarioId()
				);
			}
			ent.setFecha(form.getFecha());

			Categoria categoria = new Categoria();
			categoria.setId(form.getCategoriaId());
			ent.setCategoria(categoria);
			ent.setRepiteMensual(
					form.getRepiteMensual() != null
							? form.getRepiteMensual()
							: "N"
			);
			ent.setImportancia(form.getImportancia());
			ent.setTareaOrigenId(
					form.getTareaOrigenId()
			);
			ent.setObservacion(
					form.getObservacion()
			);
			ent.setDocumentoId(
					form.getDocumentoId()
			);

			if (form.getEquipoId() != null) {
				Equipo equipo = new Equipo();
				equipo.setId(form.getEquipoId());
				ent.setEquipo(equipo);
			} else {
				ent.setEquipo(null);
			}
		}

		return ent;
	}

	public TareaForm getForm(Tarea ent) {

		TareaForm form = new TareaForm();

		if (ent != null) {

			form.setId(ent.getId());
			form.setDescripcion(ent.getDescripcion());
			form.setTitulo(ent.getTitulo());
			form.setFecha(ent.getFecha());
			form.setEstado(ent.getEstado());
			form.setCategoriaId(ent.getCategoria().getId());
			form.setImportancia(ent.getImportancia());
			form.setRepiteMensual(
					ent.getRepiteMensual()
			);
			form.setTareaOrigenId(
					ent.getTareaOrigenId()
			);
			form.setObservacion(
					ent.getObservacion()
			);
			form.setDocumentoId(
					ent.getDocumentoId()
			);
			if (ent.getIdUsuario() != null) {
				form.setUsuarioId(
						ent.getIdUsuario()
				);
			}

			if (ent.getEquipo() != null) {
				form.setEquipoId(ent.getEquipo().getId());
			} else {
				form.setEquipoId(null);
			}
		}

		return form;
	}


}
