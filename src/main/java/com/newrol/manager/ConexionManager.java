package com.newrol.manager;


import com.newrol.form.ConexionForm;
import com.newrol.model.Conexion;


public interface ConexionManager {
    void save(ConexionForm conexion);
    Conexion getById(Integer id);
    Integer getLastId();
    void cleanSesionesInactivas(Integer idConexion);
    void deleteBySessionId(String sessionId);
}
