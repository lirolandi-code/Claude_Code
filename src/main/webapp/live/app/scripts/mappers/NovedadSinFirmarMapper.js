'use strict';

var novedadSinFirmarMapper = angular.module('NovedadSinFirmarMapper', [])


novedadSinFirmarMapper.service('NovedadSinFirmarMapper', function() {
    this.getModel = function(data) {
    var novedadSinFirmarModel=new Object()
    novedadSinFirmarModel["agente"]=data["Agente"]
    novedadSinFirmarModel["novedad"]=data["Novedad"]
    console.log("ANio ",data["Ano"])
    if (data["Ano"]==undefined){
    	novedadSinFirmarModel["anio"]=data["A"]
    }else{
    	novedadSinFirmarModel["anio"]=data["Ano"]
    }
    
    novedadSinFirmarModel["periodo"]=data["Periodo"]
    novedadSinFirmarModel["cantDias"]=data["CantDias"]
    novedadSinFirmarModel["observ"]=data["Observ"]
    novedadSinFirmarModel["fecha"]=data["Fecha"]
    return novedadSinFirmarModel;
    };
    this.getForm = function(data) {
    	var novedadSinFirmarForm=new Object()
    	novedadSinFirmarForm["cursorX"]=data["cursorX"]
        novedadSinFirmarForm["cursorY"]=data["cursorY"]
    	return novedadSinFirmarForm;
    };
  
	
});

