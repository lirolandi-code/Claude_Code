'use strict';

angular.module('Alta.Gap.Dinamico', []).controller('gapDinamicoCtrl', function($scope, $state, GapFactory, CommonUtility) {

    $scope.doCallDinamico = function() {
        console.log("S", $scope.call);


        GapFactory["gapDinamico"].query({
            sessionId: CommonUtility.getSessionId()
        }, {
            call: $scope.call
        }, function(data) {
            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            }else{
                $state.go("gapPrincipal", {
                data: data
            });
            }
            


        })

    }
     $scope.hasError = function(data) {

        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
    }

});