'use strict';

var principalMapper = angular.module('PrincipalMapper', [])


principalMapper.service('PrincipalMapper', function() {
    this.getModel = function(data) {

    };
    this.getForm = function(data) {
    	var form=new Object()
    	form["cursorX"]=data["cursorX"]
        form["cursorY"]=data["cursorY"]
    	return form;
    };
  
	
});