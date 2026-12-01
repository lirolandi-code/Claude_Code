var seccion = angular.module('Model.Seccion',[])

seccion.factory('Seccion', function () {
       var Seccion = function(data) {
        var data = data
     
        var getData = function() {
       	    return data;
        };

        return {
            getData: getData
        }


    };
    return Seccion;
});
