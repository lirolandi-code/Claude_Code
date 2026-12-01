package com.newrol.manager.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.newrol.form.DependenciaForm;
import com.newrol.form.DependenciaLegajosForm;
import com.newrol.form.DependenciaVistaForm;
import com.newrol.form.LegajoFotoForm;
import com.newrol.form.LegajosVistaForm;
import com.newrol.form.VariableForm;
import com.newrol.form.VariablesEnum;
import com.newrol.form.mapper.DependenciaLegajoMapper;
import com.newrol.form.mapper.DependenciaMapper;
import com.newrol.form.mapper.DependenciaVistaMapper;
import com.newrol.form.mapper.LegajosVistaMapper;
import com.newrol.manager.DependenciaManager;
import com.newrol.manager.LegajoFotoManager;
import com.newrol.manager.VariablesManager;
import com.newrol.model.Dependencia;
import com.newrol.model.DependenciaCargo;
import com.newrol.model.DependenciaLegajos;
import com.newrol.model.DependenciaVista;
import com.newrol.model.LegajosVista;
import com.newrol.services.ServiceDependencia;
import com.newrol.services.ServiceLegajosVista;

@Service("dependenciaManager")
public class DependenciaManagerImpl implements DependenciaManager{

	@Autowired
	ServiceDependencia dependenciaService;
	
	@Autowired
	ServiceLegajosVista legajosVistaService;
	
	@Autowired
	private LegajoFotoManager legajoFotoManager;
	
	@Autowired
	private VariablesManager variablesManager;
	
	protected ServiceDependencia getService(){
		return dependenciaService;
	}

	protected DependenciaMapper getMapper(){
		return new DependenciaMapper();
	
}

	@Override
	@Transactional
	public List<DependenciaVistaForm> getDependenciasPrincipales() {
		//List<Dependencia> dependencias = dependenciaService.getDependenciasPrincipales();
		List<DependenciaVista> dependenciasVista = dependenciaService.getDependenciasPrincipalesNuevo();
		List<DependenciaVistaForm> dependenciasVistaForm = new DependenciaVistaMapper().getFormList(dependenciasVista);

		
		for (DependenciaVistaForm dependencia : dependenciasVistaForm) {
			if (dependencia.getCargo()!=null){
				dependencia.setFoto(obtenerFotoEnByteById(dependencia.getIdFoto(),dependencia.getNombreFoto()));

			}

		}
		/*List<DependenciaForm> dependenciasForm=getMapper().getFormList(dependencias);
		for (DependenciaForm dependencia : dependenciasForm) {
			DependenciaCargo dependenciaCargo=dependenciaService.getDependenciaCargo(dependencia.getCodigo());
			if (dependenciaCargo != null){
				dependencia.setCargo(dependenciaCargo.getCargo());

				LegajosVista legajoVista=legajosVistaService.getDetalleByLegajo(dependenciaCargo.getLegajo());
				dependencia.setFoto(obtenerFotoEnByteByLegajo(dependenciaCargo.getLegajo()));
				if (legajoVista!=null){
					dependencia.setResponsable(legajoVista.getNombre());
				}

			}
		}*/
		return dependenciasVistaForm;
	}
	
	@Override
	public List<Object> getDependenciasHijos(String codigoDependenciaPadre, int nivel) {
		//DependenciaLegajoMapper dependenciaLegajoMapper=new DependenciaLegajoMapper();
		List<DependenciaVistaForm> dependenciasHijas=new DependenciaVistaMapper().getFormList(dependenciaService.getDependenciasHijas(codigoDependenciaPadre, nivel));
		//List<DependenciaLegajosForm> legajosHijos=dependenciaLegajoMapper.getFormList(dependenciaService.getLegajosHijosDeDependencias(codigoDependenciaPadre));
//		for (DependenciaVistaForm dependencia : dependenciasHijas) {
//			DependenciaCargo dependenciaCargo=dependenciaService.getDependenciaCargo(dependencia.getCodigo());
//			if (dependenciaCargo != null){
//				dependencia.setCargo(dependenciaCargo.getCargo());
//
//				LegajosVista legajoVista=legajosVistaService.getDetalleByLegajo(dependenciaCargo.getLegajo());
//				dependencia.setFoto(obtenerFotoEnByteByLegajo(dependenciaCargo.getLegajo()));
//				if (legajoVista!=null){
//					dependencia.setResponsable(legajoVista.getNombre());
//				}
//
//			}
//		}
		
		for (DependenciaVistaForm dependencia : dependenciasHijas) {
			if (dependencia.getCargo()!=null){
				dependencia.setFoto(obtenerFotoEnByteById(dependencia.getIdFoto(),dependencia.getNombreFoto()));

			}

		}
		
		List listaHijos=new ArrayList();
        listaHijos.addAll(dependenciasHijas);
        //listaHijos.addAll(legajosHijos);
		return listaHijos;
	}

	@Override
	public List<LegajosVistaForm> getLegajosHijosDeDependencias(String codigo) {
		DependenciaLegajoMapper dependenciaLegajoMapper=new DependenciaLegajoMapper();
		LegajosVistaMapper legajosVistaMapper = new LegajosVistaMapper();
		List<DependenciaLegajosForm> legajosHijos=dependenciaLegajoMapper.getFormList(dependenciaService.getLegajosHijosDeDependencias(codigo));

		//		List<LegajosVista> detalleLegajos = 
		List<LegajosVistaForm> detalleLegajos = new ArrayList();
		for(int i=0; i<legajosHijos.size();i++) {
			
			LegajosVistaForm detalle = legajosVistaMapper.getForm(legajosVistaService.getDetalleByLegajo(legajosHijos.get(i).getLegajo()));
			detalle.setFoto(obtenerFotoEnByteByLegajo(detalle.getLegajo()));
			detalleLegajos.add(detalle);
		}
		
		
		return detalleLegajos;
	}
	
	public byte[] obtenerFotoEnByteById(int idFoto,String nombreFoto){
		//LegajoFotoForm legajoForm=legajoFotoManager.getByLegajo(legajo);
		VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_FOTOS_LEGAJOS.getMessage());
        String filePath = variable.getValor()+ "/" + idFoto+nombreFoto;
        File downloadFile = new File(filePath);
	    FileInputStream inputStream = null;
		try {
			inputStream = new FileInputStream(downloadFile);
		    try {
			    
			    byte[] bytesDeImagen=IOUtils.toByteArray(inputStream);
			    inputStream.close();
				return bytesDeImagen;
				
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return null;
	}
	
	
	public byte[] obtenerFotoEnByteByLegajo(int legajo){
		LegajoFotoForm legajoForm=legajoFotoManager.getByLegajo(legajo);
		VariableForm variable=variablesManager.getByCodigo(VariablesEnum.DIR_GRABACION_FOTOS_LEGAJOS.getMessage());
        String filePath = variable.getValor()+ "/" + legajoForm.getIdFoto()+legajoForm.getNombreDocumento();
        File downloadFile = new File(filePath);
	    FileInputStream inputStream = null;
		try {
			inputStream = new FileInputStream(downloadFile);
		    try {
			    
			    byte[] bytesDeImagen=IOUtils.toByteArray(inputStream);
			    inputStream.close();
				return bytesDeImagen;
				
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return null;
	}
	
	
}