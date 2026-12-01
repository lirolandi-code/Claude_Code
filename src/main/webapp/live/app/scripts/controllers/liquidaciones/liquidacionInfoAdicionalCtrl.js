'use strict';

angular.module('Consulta.LiquidacionInfoAdicional', []).controller('liquidacionInfoAdicionalCtrl', function($scope, $state, $stateParams, LiquidacionInfoAdicionalMapper, LiquidacionesFactory, CommonUtility, LookUpUtility) {


  $scope.initLiquidacionInfoAdicional = function() {
    console.log("LA DAT ES ,", $stateParams.data)
    $scope.model = LiquidacionInfoAdicionalMapper.getModel($stateParams.data.response.values.list);

  }

  $scope.doBackToList = function(data) {

    CommonUtility.showWait()
    LiquidacionesFactory["backToList"].query({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("liquidaciones", {
        data: data
      });
      CommonUtility.closeWait();


    })
  }

  $scope.volverPrincipal = function() {
    CommonUtility.showWait()
    LiquidacionesFactory["volverPrincipal"].save({
      sessionId: CommonUtility.getSessionId()
    }, function(data) {
      $state.go("liquidaciones", {
        data: data
      });
      CommonUtility.closeWait();
    });
  };


  $scope.initLiquidacionInfoAdicional()


});
