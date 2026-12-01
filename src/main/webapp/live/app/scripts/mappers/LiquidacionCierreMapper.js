'use strict';

var liquidaciones = angular.module('LiquidacionCierreMapper', [])

liquidaciones.service('LiquidacionCierreMapper', function(ListadoData) {
  this.getModel = function(data) {
    //En este caso,el model va a ser de tipo ListadoData,que manejara internamente el paginado.
    var liquidacionCierreModel = new Object();
    liquidacionCierreModel.empresa = data[0];
    liquidacionCierreModel.descrip = data[1];
    liquidacionCierreModel.transferirBase = data[2];
    liquidacionCierreModel.actualizarHistoria = data[3];
    liquidacionCierreModel.actualizarGanancias = data[4];
    liquidacionCierreModel.ejecutarU44 = data[5];
    liquidacionCierreModel.actualizarMejorRem = data[6];
    liquidacionCierreModel.depurarVariables = data[7];
    liquidacionCierreModel.salvarLiquidacion = data[8];
    return liquidacionCierreModel;
  };
  this.getForm = function(data) {
    var list =new Array();
    list.push(data.empresa);
    list.push(data.descrip);
    list.push(data.transferirBase);
    list.push(data.actualizarHistoria);
    list.push(data.actualizarGanancias);
    list.push(data.ejecutarU44);
    list.push(data.actualizarMejorRem);
    list.push(data.depurarVariables);
    list.push(data.salvarLiquidacion);
    return list;
  };

});
