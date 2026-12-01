package com.newrol.dao;

import com.newrol.model.Conexion;

import java.util.List;

public interface ConexionDao extends GenericDao<Conexion> {
    Integer getLastId();
    List<Conexion> getAllDistinctSessions();
    void deleteBySessionId(String sessionId);
}
