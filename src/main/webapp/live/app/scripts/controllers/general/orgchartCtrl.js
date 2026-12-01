'use strict';

angular.module('OrgChart', []).controller('orgchartCtrl', function($scope, $location, $anchorScroll, CommonUtility, LegajoFotoFactory, OrgChartFactory) {

    var oc = "";

    function init() {
        CommonUtility.showWait()

        $scope.usuario = CommonUtility.getUserId();
        $scope.dependencias = new Object();
        $scope.listHijos = [];
        $scope.listDependencia = "";
        $scope.hijoSelected = null;
        $scope.mostrarFicha = false;
        $scope.legajoTieneFoto = false;
        $scope.cargoFoto = false;
        $scope.mostrarZoom = false;
        $scope.treeview = "";
        document.getElementById("chart-container").innerHTML = "";

        OrgChartFactory["list"].query({
            userId: $scope.usuario
        }, function(data) {

            var datascource = reacomodarDependencias(data);
            $scope.dependencias = datascource;

            oc = $('#chart-container').orgchart({
                'data': datascource,
                'nodeId': 'id',
                'nodeContent': 'title',
                'pan': true,
                'zoom': false,
                'toggleSiblingsResp': true
            });

            initMatrix();

            $scope.mostrarZoom = true;
            bindClickFicha();
            bindClickHijos();
            generarTreeView();
            $scope.goto(datascource.id);

            setTimeout(function() {
                mejorarCentrado(); //se agrega debido a que el sidebar toma espacio de la pantalla
                bindClickNodeTree();
            }, 1000)

            CommonUtility.closeWait();
        })
    }

    function initMatrix(nivel) {
        if (!nivel || nivel > 2) {
            var newMatrix = "0.5, 0, 0, 0.5, -2000, 12";
        } else {
            var newMatrix = "0.5, 0, 0, 0.5, -531, 100";
        }
        $('.orgchart').css({ 'transform': 'matrix(' + newMatrix + ')' });
    }

    function bindClickFicha() {
        $('.addLegajos').on('click', function(event) {
            CommonUtility.showWait()
            var id_nivel = $(this).parentsUntil()[3].id.split("_");
            var id = id_nivel[0];
            $scope.listDependencia = $(this).parentsUntil()[3].innerText.split("\n")[0]; //titulo modal

            OrgChartFactory["listHijos"].query({
                codigo: id
            }, function(data) {
                $scope.listHijos = data;
                $('#listModal').modal({ show: true });
                CommonUtility.closeWait();
            })
        })
    }

    function bindClickHijos() {
        $('.addHijos').on('click', function(event) {
            CommonUtility.showWait()

            var id_nivel = $(this).offsetParent()[0].id.split("_");
            var id = id_nivel[0];
            var nivel = id_nivel[1];
            document.getElementById("chart-container").innerHTML = "";

            OrgChartFactory["getHijos"].query({
                codigo: id,
                nivel: parseInt(nivel) + 1 //nivel siguiente al padre
            }, function(data) {
                //addHijos(data, id, nivel);
                var datascource = reacomodarDependencias(data)

                oc.init({ 'data': datascource });

                bindClickFicha();
                bindClickHijos();
                generarTreeView();


                initMatrix(nivel);


                $scope.goto(id + "_" + nivel);

                setTimeout(function() {
                    mejorarCentrado();
                    bindClickNodeTree();
                }, 1000)
                CommonUtility.closeWait();
            })
        })
    }

    function bindClickNodeTree() {
        $('.node_tree').on('click', function(event) {
            var id = $(this)[0].classList[1];
            $scope.goto(id);
        })
    }

    function generarTreeView() {
        $scope.treeview = "<ul>";
        $scope.treeview += generarListNode($scope.dependencias);
        $scope.treeview += "</ul>";
    }

    function generarListNode(node) {
        var list = "";
        var id = node.id.split("_")[0];

        if (node.children.length > 0) {
            list += '<li><span class="node_tree ' + node.id + '">' + id + '</span><ul>';
            for (var i = node.children.length - 1; i > 0; i--) {
                list += generarListNode(node.children[i]);
            }
            list += "</ul></li>";
        } else {
            list += '<li class="node_tree ' + node.id + '">' + id + '</li>';
        }
        return list;
    }

    function generarEstructura(dataDependencia) {
        var objBase = new Object();
        objBase.id = dataDependencia.codigo + "_" + dataDependencia.nivel;
        objBase.codigoPadre = dataDependencia.codigoPadre;
        objBase.nivel = dataDependencia.nivel;
        objBase.name = getTemplateName(dataDependencia.codigo, dataDependencia.nombre, dataDependencia.foto);
        objBase.title = getTemplateTitle(dataDependencia.responsable, dataDependencia.cargo, dataDependencia.cantidadLegajos, dataDependencia.cantidadHijos);
        objBase.children = [];
        return objBase;
    }

    function reacomodarDependencias(data) {
        for (var i = 0; i < data.length; i++) {
            data[i] = generarEstructura(data[i]);
        }

        for (var i = 0; i < data.length; i++) {
            for (var j = 0; j < data.length; j++) {
                var id_nivel = data[j].id.split("_");
                var id = id_nivel[0];
                if (data[i].codigoPadre == id) {
                    data[j].children.push(data[i]);
                    break;
                }
            }
        }

        return data[data.length - 1]; //dependecia principal
    }

    // function addHijos(data, id, nivel) {
    //   var hijos = []
    //   nivel = parseInt(nivel);

    //   for (var i = 0; i < data.length; i++) {
    //     var obj = generarEstructura(data[i]);
    //     hijos.push(obj)
    //   }

    //   // TODO : PENSAR LA MANERA DINAMICA DE HACER ESTO!!!!! 
    //   switch (nivel) {
    //     case 1:
    //       $scope.dependencias.children = hijos;
    //       break;
    //     case 2:
    //       for (var j = 0; j < $scope.dependencias.children.length; j++) {
    //         var id_nivel = $scope.dependencias.children[j].id.split("_");
    //         if (id_nivel[0] == id) {
    //           $scope.dependencias.children[j].children = hijos;
    //           break;
    //         }
    //       }
    //       break;
    //     case 3:
    //       var hijosPushed = false;
    //       for (var j = 0; j < $scope.dependencias.children.length && !hijosPushed; j++) {
    //         for (var k = 0; k < $scope.dependencias.children[j].children.length && !hijosPushed; k++) {
    //           var id_nivel = $scope.dependencias.children[j].children[k].id.split("_");
    //           if (id_nivel[0] == id) {
    //             $scope.dependencias.children[j].children[k].children = hijos;
    //             hijosPushed = true;
    //           }
    //         }
    //       }
    //       break;
    //     case 4:
    //       var hijosPushed = false;
    //       for (var j = 0; j < $scope.dependencias.children.length && !hijosPushed; j++) {
    //         for (var k = 0; k < $scope.dependencias.children[j].children.length && !hijosPushed; k++) {
    //           for (var i = 0; i < $scope.dependencias.children[j].children[k].children.length && !hijosPushed; i++) {
    //             var id_nivel = $scope.dependencias.children[j].children[k].children[i].id.split("_");
    //             if (id_nivel[0] == id) {
    //               $scope.dependencias.children[j].children[k].children[i].children = hijos;
    //               hijosPushed = true;
    //             }
    //           }
    //         }
    //       }
    //       break;
    //     case 5:
    //       var hijosPushed = false;
    //       for (var j = 0; j < $scope.dependencias.children.length && !hijosPushed; j++) {
    //         for (var k = 0; k < $scope.dependencias.children[j].children.length && !hijosPushed; k++) {
    //           for (var i = 0; i < $scope.dependencias.children[j].children[k].children.length && !hijosPushed; i++) {
    //             for (var l = 0; l < $scope.dependencias.children[j].children[k].children[i].children.length && !hijosPushed; l++) {
    //               var id_nivel = $scope.dependencias.children[j].children[k].children[i].children[l].id.split("_");
    //               if (id_nivel[0] == id) {
    //                 $scope.dependencias.children[j].children[k].children[i].children[l].children = hijos;
    //                 hijosPushed = true;
    //               }
    //             }
    //           }
    //         }
    //       }
    //       break;
    //   }

    // }

    function getTemplateName(codigo, nombre, foto) {
        var template = "";
        template = '<div style="text-align: left; padding-left: 10px;" title="' + nombre + '">';
        template += '<h5><strong class="text-primary addLegajos pointer">' + nombre + '</strong></h5>';
        template += '<h6>Código: <strong>' + codigo + '</strong></h6>';
        if (foto != null) {
            template += '</div><img src="data:image/JPEG;base64,' + foto + '">';
        } else {
            template += '</div><img src="imgs/default_avatar_male.png">';
        }
        return template;
    }

    function getTemplateTitle(responsable, cargo, cantidadLegajos, cantidadHijos) {
        var template = '<div class="row">';
        template += '<div class="col-sm-10 text-left">';
        template += '<strong>' + responsable + '</strong><br>' + cargo + '<br>';
        template += '</div>';
        template += '<div class="col-sm-2">';
        //template += (cantidadLegajos>0) ? '<i class="addLegajos fa fa-list-alt pointer"></i>' : '';
        template += '</div>';
        template += '</div>'

        template += (cantidadHijos > 0) ? '<p class="cantHijos">+' + cantidadHijos + '</p><i class="addHijos fa fa-chevron-down"></i>' : '';
        return template;
    }

    function centerChart(hijo) {
        var parent = $('#chart-container');
        var child = (hijo) ? $('#' + hijo) : $('.orgchart');

        child.css("position", "absolute");
        //child.css("top", 200 + "px"); //((parent.height() - child.outerHeight()) / 2) + parent.scrollTop()
        child.css("left", ((parent.width() - child.outerWidth()) / 2) + parent.scrollLeft() + "px");
        child.css("transform", 'matrix(0.5, 0, 0, 0.5, 0,0)');
    }

    //function scrollTo
    (function($) {
        $.fn.goTo = function() {
            $('#chart-container').animate({
                scrollLeft: $(this).offset().left + 'px',
                scrollTop: $(this).offset().top + 'px'
            }, 'fast');
            return this; // for chaining...
        }
    })(jQuery);

    $scope.close = function() {
        $scope.hijoSelected = null;
        $scope.mostrarFicha = false;
        $('#listModal').modal('toggle');
    }

    $scope.verFicha = function(legajo) {
        for (var i = 0; i < $scope.listHijos.length; i++) {
            if ($scope.listHijos[i].legajo == legajo) {
                $scope.hijoSelected = $scope.listHijos[i];
                break;
            }
        }

        $scope.obtenerImagen(legajo);
        $scope.mostrarFicha = true;
    }

    $scope.obtenerImagen = function(legajo) {
        $scope.backgroundImgUrl = "imgs/loadingImg.gif";
        var numeroLegajo = legajo;
        LegajoFotoFactory["operaciones"].query({
            legajo: numeroLegajo
        }, function(data) {
            if (data.idFoto != 0) {
                $scope.legajoTieneFoto = true;
                var baseUrl = location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web';

                $scope.backgroundImgUrl = baseUrl + "/documentoLegajo/file/download/" + numeroLegajo + '?decache=' + Math.random();
            } else {
                $scope.legajoTieneFoto = false;
            }
            $scope.cargoFoto = true;
        })
    }

    $scope.zoomInit = function() {
        init();
    }

    $scope.zoomIn = function() {
        var matrix = window.getComputedStyle($(".orgchart")[0]).transform;
        matrix = matrix.split(",");
        matrix[0] = parseFloat(matrix[0].replace("matrix(", "")) + 0.05;
        matrix[3] = parseFloat(matrix[3]) + 0.05;

        var newMatrix = "matrix(" + matrix[0] + ", 0, 0, " + matrix[3] + ", " + matrix[4] + ", " + matrix[5];
        $('.orgchart').css('transform', newMatrix);
    }

    $scope.zoomOut = function() {
        var matrix = window.getComputedStyle($(".orgchart")[0]).transform;
        matrix = matrix.split(",");
        matrix[0] = parseFloat(matrix[0].replace("matrix(", "")) - 0.05;
        matrix[0] = (matrix[0] < 0.01) ? 0.01 : matrix[0];
        matrix[3] = parseFloat(matrix[3]) - 0.05;
        matrix[3] = (matrix[3] < 0.01) ? 0.01 : matrix[3];
        var newMatrix = "matrix(" + matrix[0] + ", 0, 0, " + matrix[3] + ", " + matrix[4] + ", " + matrix[5];
        $('.orgchart').css('transform', newMatrix);
    }

    $scope.volverListado = function() {
        $scope.hijoSelected = null;
        $scope.mostrarFicha = false;
    }

    $scope.goto = function(node) {
        $('.orgchart').css("position", "unset");
        var targetElm = document.querySelector(`#${CSS.escape(node)}`);
        // targetElm.scrollIntoView({behavior: "smooth", block: "center", inline: "center"}); 
        $location.hash(node);
        $anchorScroll();
        targetElm.style.cssText += 'background: burlywood; border:5px solid #fd8394;';

    }

    var interval = null;

    $scope.addMove = function(direction) {
        initIntervalMove(direction);
    }

    function mejorarCentrado() {
        var matrix = window.getComputedStyle($(".orgchart")[0]).transform;
        matrix = matrix.split(",");
        matrix[4] = parseFloat(matrix[4]) - 450;

        var newMatrix = matrix[0] + ", 0, 0, " + matrix[3] + ", " + matrix[4] + ", " + matrix[5];
        $('.orgchart').css('transform', newMatrix);
    }

    function initIntervalMove(direction) {
        if (!interval) {
            interval = setInterval(function() {
                $scope.$apply(function() {
                    switch (direction) {
                        case "left":
                            var matrix = window.getComputedStyle($(".orgchart")[0]).transform;
                            matrix = matrix.split(",");
                            matrix[4] = parseFloat(matrix[4]) + 50;

                            var newMatrix = matrix[0] + ", 0, 0, " + matrix[3] + ", " + matrix[4] + ", " + matrix[5];
                            $('.orgchart').css('transform', newMatrix);
                            break;

                        case "up":
                            var matrix = window.getComputedStyle($(".orgchart")[0]).transform;
                            matrix = matrix.split(",");
                            matrix[5] = parseFloat(matrix[5].replace(")", "")) - 50;

                            var newMatrix = matrix[0] + ", 0, 0, " + matrix[3] + ", " + matrix[4] + ", " + matrix[5] + ")";
                            $('.orgchart').css('transform', newMatrix);
                            break;

                        case "right":
                            var matrix = window.getComputedStyle($(".orgchart")[0]).transform;
                            matrix = matrix.split(",");
                            matrix[4] = parseFloat(matrix[4]) - 50;

                            var newMatrix = matrix[0] + ", 0, 0, " + matrix[3] + ", " + matrix[4] + ", " + matrix[5];
                            $('.orgchart').css('transform', newMatrix);
                            break;

                        case "down":
                            var matrix = window.getComputedStyle($(".orgchart")[0]).transform;
                            matrix = matrix.split(",");
                            matrix[5] = parseFloat(matrix[5].replace(")", "")) + 50;

                            var newMatrix = matrix[0] + ", 0, 0, " + matrix[3] + ", " + matrix[4] + ", " + matrix[5] + ")";
                            $('.orgchart').css('transform', newMatrix);
                            break;
                    }
                });
            }, 500);
        }
    }

    $scope.clearIntervalMove = function() {
        if (interval) {
            window.clearInterval(interval);
            interval = null;
        }
    }

    init();
});