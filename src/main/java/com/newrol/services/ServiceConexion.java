package com.newrol.services;

import com.newrol.model.Conexion;

import java.util.List;

public interface ServiceConexion extends GenericService<Conexion> {
    Integer getLastId();
    List<Conexion> getAllDistinctSessions();
    void deleteBySessionId(String sessionId);
}
