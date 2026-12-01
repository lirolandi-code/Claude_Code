'use strict';

var agenteMapper = angular.module('AgenteMapper', [])


agenteMapper.service('AgenteMapper', function() {
    this.getModel = function(data) {

    };
    this.getForm = function(data) {
    	var agenteForm=new Object()
    	agenteForm["cursorX"]=data["cursorX"]
    	agenteForm["cursorY"]=data["cursorY"]
      return agenteForm;
    };
  
	
});
