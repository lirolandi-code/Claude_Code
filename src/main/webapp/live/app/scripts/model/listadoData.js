var listadoData = angular.module('Model.ListadoData', [])

listadoData.factory('ListadoData', function(CommonUtility) {
  var ListadoData = function(list, isNext, searchFields, servicePaginate, callBackNewData, columnas) {
    var data = list
    var columnas = columnas
    var isNext = isNext
    var searchFields = searchFields
    var actualPage = 0
    var servicePaginate = servicePaginate
    var selected = new Array();
    var prueba = new Object()
    var getListado = function() {
      if (data != undefined) {
        return data;
      } else {
        return ""
      }
    };
    var getColumnas = function() {
      if (columnas != undefined) {
        return columnas;
      } else {
        return ""
      }
    };
    var getSelected = function() {
      if (data != undefined) {
        var x;
        //Inicializo los seleccionados
        selected = new Array();
        for (x in data) {
          if (data[x].isSelected != undefined && data[x].isSelected == true) {
            var entry = new Object()
            console.log("ENTR ", entry)
            entry["cursorX"] = data[x][0]["cursorX"]
            entry["cursorY"] = data[x][0]["cursorY"]
            selected.push(entry)
          }
        }
        return selected
      };
    }
    var getCamposBusqueda = function() {
      if (searchFields != undefined) {
        return searchFields;
      } else {
        return ""
      }
    };
    var getCamposBusquedaByName = function(fieldName) {
      if (searchFields != undefined) {
        for (field in searchFields) {
          if (searchFields[field]["name"] == fieldName) {
            return searchFields[field];
          }

        }
      } else {
        return ""
      }
    };
    var hasNext = function() {
      if (isNext != undefined)
        if (isNext == true) {
          return true
        }
      return false
    }
    var hasPrevious = function() {
      if (actualPage > 0) {
        return true
      }
      return false;
    }
    var afterPaginateNext = function(dataNew) {
      actualPage++
      data = dataNew["response"]["values"]["list"]
      isNext = dataNew["response"]["values"]["next"]
      if (callBackNewData != undefined)
        callBackNewData()
    }
    var afterPaginatePrev = function(dataNew) {
      actualPage--
      data = dataNew["response"]["values"]["list"]
      isNext = dataNew["response"]["values"]["next"]
      if (callBackNewData != undefined)
        callBackNewData()
    }
    var next = function(dataNew) {
      doPaginate("next", afterPaginateNext)
    }
    var prev = function(dataNew) {
      doPaginate("prev", afterPaginatePrev)
    }
    var doPaginate = function(paginateType, afterPaginate) {
      console.log("PAGINATE ", CommonUtility)
      servicePaginate.query({
        sessionId: CommonUtility.getSessionId(),
        paginateType: paginateType
      }, function(data) {
        afterPaginate(data)
      })
    }

    return {
      getListado: getListado,
      getColumnas: getColumnas,
      getSelected: getSelected,
      getCamposBusqueda: getCamposBusqueda,
      getCamposBusquedaByName: getCamposBusquedaByName,
      hasNext: hasNext,
      hasPrevious: hasPrevious,
      afterPaginateNext: afterPaginateNext,
      afterPaginatePrev: afterPaginatePrev,
      next: next,
      prev: prev
    }


  };
  return ListadoData;
});
