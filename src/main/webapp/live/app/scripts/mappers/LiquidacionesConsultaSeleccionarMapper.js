'use strict';

var liquidacionesConsultaSeleccionar = angular.module('LiquidacionesConsultaSeleccionarMapper', [])

liquidaciones.service('LiquidacionesConsultaSeleccionarMapper', function(ListadoData,LiquidacionesConsultaFactory) {
  this.getModel = function(data) {
    //En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    /*var seleccionada = new Object();
    seleccionada.legajo = data[0];
    seleccionada.apenom = data[1];
    seleccionada.filas = new Array();
    var cantRegXFila = 5;
    for(var i = 0; i < data[2].length; i++){
    	var objFila = new Object();
    	objFila.codigo = data[2][i].text;
    	objFila.descripcion = data[2][i+1].text;
    	objFila.unidades = data[2][i+2].text;
    	objFila.haberes = data[2][i+3].text;
    	objFila.descuento = data[2][i+4].text;
    	seleccionada.filas.push(objFila);
    	i = i + cantRegXFila -1;
    }
    seleccionada.neto = new Array(); 
    seleccionada.neto = data[3];*/
    
    //return seleccionada;
    var liquidacionesConsultaSeleccionarModel=new ListadoData(data,true,null,LiquidacionesConsultaFactory["liquidacionesConsultaSeleccionarPaginate"],null,null)
    return liquidacionesConsultaSeleccionarModel;
  };
  this.getForm = function(data) {
    var list =new Array();
    
    return list;
  };

});