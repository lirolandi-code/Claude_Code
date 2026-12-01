var gap = angular.module('Model.Gap',[])

gap.factory('Gap', function (Seccion) {
      var Gap = function(data) {
        var data = data

     
        var getData = function() {
             return data;
        };


        return {
            getData: getData
        }


    };
    return Gap;
});

