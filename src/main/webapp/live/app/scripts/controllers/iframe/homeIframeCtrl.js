'use strict';


angular.module('Common.Cors.Iframe', []).controller('iframeCtrl', function($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, MenuUtility, ngDialog, GapFactory, GapEdicionMapper, GapPrincipalEntityMapper, Gap, $q, $http, growl, $sce, $window, $location) {
//call g1o74a00 parm('D' '1' '2' '000001' 'O74A00' '' '')
		$scope.utility=CommonUtility
        $scope.utility.setTypeConnection("cors");
        $scope.init = function() {
        	 CommonUtility.showWait()
        	GapFactory.iframeExecute.query({call: $stateParams.call,session: $stateParams.session}
        , function(data) {
        	//CommonUtility.setSessionId(data.sessionId)

            if ($scope.hasError(data) == true) {
                CommonUtility.showErrorMessage(data.error)
            } else if (data.typeResponse == "list") {
                $state.go("gapListadoEdicion", {
                    form: data
                });
            } else {
                $state.go("gapEdicion", {
                    form: data
                });

            }
//http://localhost:8080/Sv_Web/live/app/#/iframe/call g1o74a00 parm('D' '1' '2' '000001' 'O74A00' '' '')/sipadm/sipadm
            CommonUtility.closeWait();


        })
       		$state.params.call
            //console.log("PAra$",$scope.utility.findGetParameter("call"))
            //$scope.utility.setMenuLateralVisibility(false)
			//$scope.utility.setTipoConexion("iframe")

        }
       $scope.hasError = function(data) {

        if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
            return true
        }
        if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
            return true
        }
    }
        $scope.init();
    });