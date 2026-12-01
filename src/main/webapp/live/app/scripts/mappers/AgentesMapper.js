'use strict';

var agentesMapper = angular.module('AgentesMapper', [])

agentesMapper.service('AgentesMapper', function(ListadoData,NovedadFactory) {
    this.getModel = function(data) {
    	console.log("DATA MODE",data)
    	var agentesModel=new ListadoData(data["list"],data["next"],data["searchFields"],NovedadFactory["paginateAgentes"])
        return agentesModel;
    };
    this.getForm = function(data) {
 		return data
    };
  	
});
