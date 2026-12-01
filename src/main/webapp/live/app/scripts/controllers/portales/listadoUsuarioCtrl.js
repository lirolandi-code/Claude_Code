'use strict';


angular.module('Listado.Portales.Usuario', ['datatables']).controller('listadoUsuarioCtrl', function listadoMenu($controller, $scope, $compile, DTOptionsBuilder, DTColumnBuilder, UsuarioFactory) {

    //Extiendo de un controller
    $controller('listadoAbstractPortalesCtrl', { $scope: $scope });

    $scope.dtColumns = [
        DTColumnBuilder.newColumn('id').withTitle('ID'),
        DTColumnBuilder.newColumn('nombre').withTitle('Nombre'),
        DTColumnBuilder.newColumn('cuil').withTitle('Cuil'),
        DTColumnBuilder.newColumn('legajo').withTitle('Legajo'),
        DTColumnBuilder.newColumn('sector').withTitle('Sector'),
        DTColumnBuilder.newColumn('sexo').withTitle('Sexo'),
        DTColumnBuilder.newColumn('cuil').withTitle('Cuil'),
        DTColumnBuilder.newColumn('interno').withTitle('Interno'),
        DTColumnBuilder.newColumn('email').withTitle('Email'),
        DTColumnBuilder.newColumn('nombrePerfil').withTitle('Perfil'),
        DTColumnBuilder.newColumn('equipo.nombre').withTitle('Equipo').withOption('defaultContent', ''),
    ];

    $scope.editTemplate = "views/pages/portales/editUsuario.html";
    $scope.newTemplate = "views/pages/portales/newUsuario.html";

    $scope.factoryAbm = UsuarioFactory;
    $scope.init();

    //Asi se sobreescribe un comportamiento
    //$scope.getModel = function(){alert("ad")};

    $scope.data = {
        perfilSelected: null,
        equipoSelected: null
    };

    UsuarioFactory.create(function(result) {
        $scope.data.perfiles = result.perfiles;
        $scope.data.equipos = result.equipos;
    });

    $scope.onNewModel = function() {
        $scope.limpiarErrores();
        $scope.model = {};
        $scope.data.perfilSelected = null;
        $scope.data.equipoSelected = null;
    };

    /* $scope.beforeSave = function() {
        $scope.model["idPerfil"] = $scope.data["perfilSelected"];
    };

    $scope.beforeUpdate = function() {
        $scope.model["idPerfil"] = $scope.data["perfilSelected"];
    }; */

    $scope.onGetModel = function() {
        $scope.data.perfilSelected = $scope.model.idPerfil;
        $scope.data.equipoSelected = $scope.model.equipo ? $scope.model.equipo.id : null;
    };

    $scope.save = function() {
        $scope.model["idPerfil"] = $scope.data["perfilSelected"];
        $scope.model["equipo"] = $scope.data.equipoSelected ? getEquipoSelected($scope.data["equipoSelected"]) : null;
        $scope.saveModel();
    }

    $scope.update = function() {
        $scope.model["idPerfil"] = $scope.data["perfilSelected"];
        $scope.model["equipo"] = $scope.data.equipoSelected ? getEquipoSelected($scope.data["equipoSelected"]) : null;
        $scope.saveModel();
    }

    function getEquipoSelected(id) {
        return $scope.data.equipos.find(equipo => {
            return equipo.id == id;
        });
    }
});