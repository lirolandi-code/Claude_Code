package com.newrol.manager.impl;

import com.newrol.form.ConexionForm;
import com.newrol.form.mapper.ConexionMapper;
import com.newrol.manager.ConexionManager;
import com.newrol.model.Conexion;
import com.newrol.services.ServiceConexion;
import com.newrol.services.ServiceNovedades;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service("conexionManager")
public class ConexionManagerImpl implements ConexionManager {
    @Autowired
    ServiceConexion serviceConexion;
    @Autowired
    ServiceNovedades serviceNovedades;

    protected ConexionMapper getMapper(){
        return new ConexionMapper();
    }

    @Override
    public void save(ConexionForm conexion) {
        serviceConexion.saveOrUpdate(getMapper().getEntidad(conexion));
    }

    @Override
    public Conexion getById(Integer id) {
        return serviceConexion.findById(id);
    }

    @Override
    public Integer getLastId() {
        return serviceConexion.getLastId();
    }

    @Override
    public void cleanSesionesInactivas(Integer conexionId) {
        List<Conexion> conexiones = (List<Conexion>) serviceConexion.getAllDistinctSessions();
        for(Conexion conexion : conexiones) {
            //cierro las sesiones inactivas por mas de 15min
            if((new Date().getTime() - conexion.getFechaHoraUltimaActividad().getTime()) > 900000) {
                serviceNovedades.exit(conexion.getIdSesionSV());
            }
        }
    }

    @Override
    public void deleteBySessionId(String sessionId) {
        serviceConexion.deleteBySessionId(sessionId);
    }
}
