package com.newrol.form.mapper;

import com.newrol.form.ConexionForm;
import com.newrol.model.Conexion;

public class ConexionMapper extends MapperImpl<Conexion, ConexionForm>{
    @Override
    public Conexion getEntidad(ConexionForm form) {
        Conexion ent = new Conexion();
        if (form != null){
            if (form.getId()!=0){
                ent.setId(form.getId());
            }
            ent.setIdSesionSV(form.getIdSesionSV());
            ent.setFechaHoraUltimaActividad(form.getFechaHoraUltimaActividad());
        }
        return ent;
    }

    @Override
    public ConexionForm getForm(Conexion ent) {
        ConexionForm form = new ConexionForm();
        if (ent != null){
            if (ent.getId()!=0){
                form.setId(ent.getId());
            }
            form.setIdSesionSV(ent.getIdSesionSV());
            form.setFechaHoraUltimaActividad(ent.getFechaHoraUltimaActividad());
        }
        return form;
    }
}
