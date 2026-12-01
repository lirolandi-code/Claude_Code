'use strict';

angular.module('Consulta.Novedades', []).controller('consultaNovedadesCtrl', function ($scope, $state, $stateParams, $controller, CommonFactory, EnumKeys, CommonUtility, LookUpUtility, MenuUtility, ngDialog, AdmNovedadesFactory, AdmNovedadesMapper, ListadoData, DocumentoNovedadesFactory, LegajoFotoFactory, $location, $http, DocumentoPatologiaFactory) {
  $controller('listadoAbstractCtrl', {
    $scope: $scope
  });

  $scope.tabActiva = "DATOS";
  $scope.listadoArchivosNuevos = new Array()
  $scope.legajoTieneFoto = false;
  $scope.backgroundImgUrl = "";

  $scope.init = function () {
    $scope.model = AdmNovedadesMapper.getModel($stateParams.data.response.values.list);
    $scope.nroNovedad = $stateParams.data.response.values.list[1][3]["text"].trim()
    $scope.documentosGuardados = $stateParams.data.response.documentos;
    $scope.idsDocumentosAEliminar = new Array()
    $scope.novedadPatologia = new Object()
    $scope.obtenerImagen()
  }


  $scope.obtenerImagen = function () {
    var numeroLegajo = $scope.model.legajo.trim();
    LegajoFotoFactory["operaciones"].query({
      legajo: numeroLegajo
    }, function (data) {
      if (data.idFoto != 0) {
        $scope.legajoTieneFoto = true
        var baseUrl = location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web';

        $scope.backgroundImgUrl = baseUrl + "/documentoLegajo/file/download/" + numeroLegajo + '?decache=' + Math.random();
      } else {

      }
    })
  }

  $scope.agregar = function () {
    var files = document.getElementById("subirDoc").files;

    for (var i = 0; i < files.length; i++) {
      files[i].descripcion = "";
      $scope.listadoArchivosNuevos.push(files[i]);
    }

    document.getElementById("subirDoc").values = ""; //limpio el input
  }

  $scope.uploadDocumentoPatologia = function (element, valor) {
    $scope.$apply(function ($scope) {
      $scope.archivoDocumentoPatologia = element.files;
      //Esto lo pongo en nulo ya que se reseta el documento que va a tener la patologia
      $scope.novedadPatologia.documento = null
    });

  };

  $scope.guardarDocumentoPatologia = function (patologiaId) {
    var fd = new FormData();
    fd.append('file', $scope.archivoDocumentoPatologia[0]);
    fd.append('descripcion', $scope.novedadPatologia.descripcion);

    DocumentoPatologiaFactory["operaciones"].save({
      patologia: patologiaId
    }, fd, function (data) {
      $scope.novedadPatologia.nombreDocumento = data.nombreDocumento;
      $scope.novedadPatologia.documento = data.idDocumento;
      $scope.novedadPatologia.descripcion = data.descripcionDocumento;

      document.getElementById("subirDocPatologia").value = "";
      CommonUtility.showSuccessMessage("Guardado con exito!!!")
      $scope.archivoDocumentoPatologia = null
      CommonUtility.closeWait();
    });
  };

  $scope.guardarArchivos = function () {
    CommonUtility.showWait();
    var fd = new FormData();
    for (var x in $scope.listadoArchivosNuevos) {
      fd.append('files', $scope.listadoArchivosNuevos[x]);
      //Guardar la descripcion correspondiente
      fd.append('descripciones', $scope.listadoArchivosNuevos[x].descripcion);

    }

    if ($scope.listadoArchivosNuevos.length != 0) {
      DocumentoNovedadesFactory["saveFile"].save({
        sessionId: CommonUtility.getSessionId(),
        nroNovedad: $scope.nroNovedad
      }, fd, function (data) {
        document.getElementById("subirDoc").value = "";
        $scope.listadoArchivosNuevos = new Array()
        $scope.documentosGuardados = data.response.values.listadoDocumentos;
        if ($scope.idsDocumentosAEliminar.length != 0) {
          $scope.eliminar()
        } else {

          CommonUtility.showSuccessMessage("Los archivos han sido actualizados")
        }
        CommonUtility.closeWait();
      });
    } else {
      $scope.eliminar()
    }
  };

  $scope.uploadedFile = function (element, valor) {
    /* $scope.$apply(function($scope) {
       for (var file in element.files) {
       $scope.listadoArchivosNuevos.push(element.files[file]);
     }
      });*/
  };

  $scope.deleteFilePatologia = function() {
    DocumentoPatologiaFactory["deleteFile"].save({
      sessionId: CommonUtility.getSessionId(), documentoId:$scope.novedadPatologia.documento, idNovedadPatologia:$scope.novedadPatologia.id
    }, function(data) {
      if ($scope.hasError(data) == true) {
          CommonUtility.showErrorMessage(data.error)
      }else{
          //Lo pongo en vacio,para que no se muestre mas la opcion de borrar
          $scope.novedadPatologia.nombreDocumento=""
          $scope.novedadPatologia.descripcion=null
          $scope.novedadPatologia.documento=null
      }
    });
  }

  $scope.openFilePatologia = function (name, id) {
    var sessionId = CommonUtility.getSessionId();
    var url = $location.protocol() + '://' + $location.host() + ':' + $location.port() + '/Sv_Web/documentoPatologia/file/download/{' + sessionId + '}';
    $http({ method: 'GET', url: url, params: { fileName: $scope.novedadPatologia.documento + $scope.novedadPatologia.nombreDocumento }, responseType: 'arraybuffer' }).
      success(function (data, status, headers) {
        headers = headers();
        var filename = headers['x-filename'];
        var contentType = headers['content-type'];

        var a = document.createElement("a");
        document.body.appendChild(a);
        a.style = "display: none";

        try {
          var blob = new Blob([data], { type: contentType });
          var fileURL = URL.createObjectURL(blob);
          //                window.open(fileURL);
          a.href = fileURL;
          //Esto es el nombre del archivo,como el que tengo en el objeto es de tipo nombre.extension,le remuevo la extension para tener solo el nombre
          a.download = $scope.novedadPatologia.nombreDocumento.split('.')[0];
          a.target = "_blank";
          a.click();
          window.URL.revokeObjectURL(url);

        } catch (ex) {
          growl.error('Ocurrio un error al abrir el archivo');
        }
      }).
      error(function (data, status, headers, config) {
        growl.error('Ocurrio un error al abrir el archivo');
      });
  }

  $scope.openFile = function (name, id) {
    var sessionId = CommonUtility.getSessionId();
    var url = $location.protocol() + '://' + $location.host() + ':' + $location.port() + '/Sv_Web/documentoNovedad/file/download/{' + sessionId + '}';

    $http({ method: 'GET', url: url, params: { fileName: id + name }, responseType: 'arraybuffer' }).
      success(function (data, status, headers) {
        headers = headers();
        var filename = headers['x-filename'];
        var contentType = headers['content-type'];

        var a = document.createElement("a");
        document.body.appendChild(a);
        a.style = "display: none";

        try {
          var blob = new Blob([data], { type: contentType });
          var fileURL = URL.createObjectURL(blob);
          //                window.open(fileURL);
          a.href = fileURL;
          a.download = name;
          a.target = "_blank";
          a.click();
          window.URL.revokeObjectURL(url);

        } catch (ex) {
          growl.error('Ocurrio un error al abrir el archivo');
        }
      }).
      error(function (data, status, headers, config) {
        growl.error('Ocurrio un error al abrir el archivo');
      });
  }

  $scope.eliminar = function () {
    DocumentoNovedadesFactory["eliminar"].save({
      sessionId: CommonUtility.getSessionId()
    }, $scope.idsDocumentosAEliminar, function (data) {
      $scope.idsDocumentosAEliminar = new Array()
      CommonUtility.showSuccessMessage("Los archivos han sido actualizados")
      CommonUtility.closeWait();
    });

  }

  $scope.doBack = function () {
    CommonUtility.showWait()
    AdmNovedadesFactory["back"].query({
      sessionId: CommonUtility.getSessionId()
    }, function (data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $state.go("admNovedades", {
          data: data
        });
      }
      CommonUtility.closeWait();
    })
  }

  $scope.doBackNovMedicas = function () {
    CommonUtility.showWait()
    AdmNovedadesFactory["back"].query({
      sessionId: CommonUtility.getSessionId()
    }, function (data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $state.go("admNovedadesMedicas", {
          data: data
        });
      }
      CommonUtility.closeWait();
    })
  }

  $scope.eliminarDocumentoGuardado = function (index, idDocumento) {
    $scope.documentosGuardados.splice(index, 1);
    $scope.idsDocumentosAEliminar.push(idDocumento)

  }

  $scope.eliminarDocumentoNuevo = function (index) {
    $scope.listadoArchivosNuevos.splice(index, 1);

  }

  $scope.getNovedadPatologia = function (id) {
    CommonUtility.showWait()
    $scope.tabActiva = 'NOV_MED';
    //Limpio el input de archivo por si quedo sucio
    document.getElementById("subirDocPatologia").value = "";
    AdmNovedadesFactory["getNovedadPatologia"].query({
      id: $scope.nroNovedad
    }, function (data) {
      if ($scope.hasError(data) == true) {
        CommonUtility.showErrorMessage(data.error)
      } else {
        $scope.novedadPatologia.patologiaSelected = data.response.novedadPatologia.idPatologia;
        $scope.novedadPatologia.id = data.response.novedadPatologia.id;
        //$scope.novedadPatologia.idNovedad = data.response.novedadPatologia.idNovedad;
        $scope.novedadPatologia.nronovedad = $scope.nroNovedad; //data.response.novedadPatologia.nronovedad;
        $scope.novedadPatologia.observacion = data.response.novedadPatologia.observacion;
        $scope.novedadPatologia.patologias = data.response.patologias;
        $scope.novedadPatologia.documento = data.response.novedadPatologia.idDocumento;
        $scope.novedadPatologia.nombreDocumento = data.response.novedadPatologia.nombreDocumento;
        $scope.novedadPatologia.descripcion = data.response.novedadPatologia.descripcionDocumento;
      }
      CommonUtility.closeWait();
    })
  }

  $scope.guardarNovPatologia = function () {
    if ($scope.novedadPatologia.patologiaSelected == undefined) {
      CommonUtility.showErrorMessage("Debe seleccionar una Patología")
    } else {
      CommonUtility.showWait()
      var formNovPatologia = new Object()
      formNovPatologia.id = $scope.novedadPatologia.id;
      //formNovPatologia.idNovedad = $scope.novedadPatologia.idNovedad;
      formNovPatologia.idPatologia = $scope.novedadPatologia.patologiaSelected;
      formNovPatologia.nronovedad = $scope.novedadPatologia.nronovedad;
      formNovPatologia.observacion = $scope.novedadPatologia.observacion;
      formNovPatologia.idDocumento = $scope.novedadPatologia.documento;
      formNovPatologia.descripcionDocumento = $scope.novedadPatologia.descripcion;

      AdmNovedadesFactory["guardarNovPatologia"].save({
        sessionId: CommonUtility.getSessionId()
      }, formNovPatologia, function (data) {
        //Si no cargo archivos
        //Actualizo el ID
        $scope.novedadPatologia.id = data.id;
        if ($scope.archivoDocumentoPatologia == undefined || $scope.archivoDocumentoPatologia == null) {
          CommonUtility.showSuccessMessage("Guardado con exito!!!")
          CommonUtility.closeWait();
        } else {
          $scope.guardarDocumentoPatologia(data.id);
        }


      })
    }
  }

  $scope.hasError = function (data) {
    if (data["typeResponse"] == EnumKeys.getTypeResponseError()) {
      return true
    }
    if (data["typeResponse"] == EnumKeys.getTypeResponseSesionError()) {
      return true
    }
  }

  $scope.init()
});
