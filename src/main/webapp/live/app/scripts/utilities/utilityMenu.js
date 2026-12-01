'use strict';

var utilityMenu = angular.module('MenuUtility', [])

utilityMenu.service('MenuUtility', function(MenuData) {

     this.setData = function(values) {
      MenuData["menu"] =values
    };

  
});











