'use strict';

var liquidacionInfoAdicionalMapper = angular.module('LiquidacionInfoAdicionalMapper', [])


liquidacionInfoAdicionalMapper.service('LiquidacionInfoAdicionalMapper', function(AltaNovedadUtility) {
  this.getModel = function(data) {
    var liquidacion = new Object()

    liquidacion.cierre = data[0];
    liquidacion.contabiliza = data[1];
      if( data[0].text =="*NO"){
    	liquidacion.cierre.text=false
    }else{
    	liquidacion.cierre.text=true
    }
     if( data[1].text =="*NO"){
    	liquidacion.contabiliza.text=false
    }else{
    	liquidacion.contabiliza.text=true
    }
    return liquidacion;
  };
  this.getForm = function(data) {
  
  };


});
