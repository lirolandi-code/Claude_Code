package com.newrol.services.impl;

import com.newrol.dao.LiquidacionEstadosDao;
import com.newrol.dao.LiquidacionWorkflowDao;
import com.newrol.dao.UsuarioDao;
import com.newrol.dao.milegajo.MiLegajoDaoImpl;
import com.newrol.form.SvHabpdat0Dto;
import com.newrol.model.LiquidacionEstados;
import com.newrol.model.LiquidacionWorkflow;
import com.newrol.services.MiLegajoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service("serviceMiLegajo")
public class MiLegajoServiceImpl implements MiLegajoService {

    @Autowired
    private UsuarioDao usuarioDao;

    @Autowired
    private MiLegajoDaoImpl miLegajoDao;

    @Autowired
    private LiquidacionEstadosDao liquidacionEstadosDao;

    @Autowired
    private LiquidacionWorkflowDao liquidacionWorflowDao;


    @Override
    public List<Object[]> getLiquidacionesLookup(String username) {
        Integer legajo = usuarioDao.getLegajoByUsuario(username);
        System.out.println("LOOKUP - Usuario: " + username);
        System.out.println("LOOKUP - Legajo obtenido: " + legajo);
        if (legajo == null) {
            throw new RuntimeException("No se encontró legajo para el usuario: " + username);
        }

        return miLegajoDao.getLiquidacionesLookup(legajo);
    }
    public List<SvHabpdat0Dto> buscarLiquidaciones(
            String estado, String tipo, String codigoEmpresa) {

        String habest = mapEstado(estado);
        String habtip = mapTipo(tipo);

        List<SvHabpdat0Dto> liquidaciones =
                miLegajoDao.buscarLiquidaciones(
                        habtip, habest, codigoEmpresa);

        for (SvHabpdat0Dto liquidacion : liquidaciones) {

            // Construimos el código de liquidación
            String codLiquidacion =
                    liquidacion.getHabtip()
                            + liquidacion.getHabemp()
                            + liquidacion.getHabsec()
                            + liquidacion.getHabpro();

            // 1. Recuperamos el porcentaje de avance
            LiquidacionEstados resultado =
                    liquidacionEstadosDao.getPorcentajeByCodigo(codLiquidacion);

            liquidacion.setEstado(resultado);

            // 2. Verificamos si permite cerrar
            List<LiquidacionWorkflow> tareas =
                    liquidacionWorflowDao.getAll(codLiquidacion);

            Boolean permiteCerrar = true;

            if (tareas.size() > 0) {

                for (LiquidacionWorkflow tarea : tareas) {

                    if (tarea.getEstado() == null) {
                        permiteCerrar = false;
                        break;
                    }
                }

            } else {
                permiteCerrar = false;
            }

            // 3. Guardamos el resultado en el DTO
            liquidacion.setPermiteCerrar(permiteCerrar);
        }

        return liquidaciones;
    }
    private String mapTipo(String tipo) {
        if (tipo == null) {
            throw new RuntimeException("El tipo no puede ser null");
        }

        String valor = tipo.trim().toLowerCase();

        if ("especial".equals(valor) || "especiales".equals(valor)) {
            return "E";
        }

        if ("normal".equals(valor) || "normales".equals(valor)) {
            return "N";
        }

        throw new RuntimeException("Tipo inválido: " + tipo);
    }
    private String mapEstado(String estado) {
        if (estado == null) {
            return null;
        }

        String valor = estado.trim().toLowerCase();

        if ("cerrada".equals(valor)) {
            return "C";
        }

        if ("abierta".equals(valor)) {
            return "A"; // usamos "A" como indicador lógico (no real)
        }

        throw new RuntimeException("Estado inválido: " + estado);
    }

}
