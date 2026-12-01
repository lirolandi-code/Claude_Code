'use strict';

var gapPrincipalEntityMapper = angular.module('GapPrincipalEntityMapper', [])


gapPrincipalEntityMapper.service('GapPrincipalEntityMapper', function() {
    this.getModel = function(data) {
    
    };
    this.getForm = function(data) {
    	var entity=new Object()
    	entity["cursorX"]=data["cursorX"]
        entity["cursorY"]=data["cursorY"]
    	return entity;
    };
  
	
});

