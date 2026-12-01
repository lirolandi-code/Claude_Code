package com.newrol.services;

import com.newrol.form.SvHabpdat0Dto;

import java.util.List;

public interface MiLegajoService {
    List<Object[]> getLiquidacionesLookup(String username);
    List<SvHabpdat0Dto> buscarLiquidaciones(String estado, String tipo , String codigoEmpresa);
}
