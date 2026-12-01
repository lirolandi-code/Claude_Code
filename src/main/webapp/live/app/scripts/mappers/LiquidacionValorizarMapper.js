'use strict';

var liquidaciones = angular.module('LiquidacionesValorizarMapper', [])

liquidaciones.service('LiquidacionesValorizarMapper', function(ListadoData) {

  this.getModel = function(data) {
    
    var liquidacionValorizarModel = new Object();
    liquidacionValorizarModel.todosLegajos = data[0];
    liquidacionValorizarModel.segunSeleccion = data[1];
    liquidacionValorizarModel.conceptos = data[2];
    liquidacionValorizarModel.novedades = data[3];
    liquidacionValorizarModel.subsidios = data[4];
    liquidacionValorizarModel.ejecucion = data[5];

    return liquidacionValorizarModel;
  };

  this.getForm = function(data) {

    var list =new Array();
    list.push(data.todosLegajos);
    list.push(data.segunSeleccion);
    list.push(data.conceptos);
    list.push(data.novedades);
    list.push(data.subsidios);
    list.push(data.ejecucion);
    
    return list;
  };

});