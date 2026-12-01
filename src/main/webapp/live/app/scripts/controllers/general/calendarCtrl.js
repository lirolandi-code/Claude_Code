'use strict';

angular.module('Calendar', []).controller('calendarCtrl', function($scope, $rootScope,$state, $stateParams, $controller, CommonUtility, EventosFactory ,TareasFactory) {

    $scope.evento = {
        id: null,
        titulo: "",
        descripcion: "",
        categoriaId: null,
        fechaHoraDesdeAlta: "",
        fechaHoraHastaAlta: "",
        importancia: 1
    };
    $scope.categorias = [
        {
            id: 1,
            nombre: "General"
        },
        {
            id: 2,
            nombre: "Importantes"
        }
    ];

    $scope.view = "month"; //default
    $scope.tipoModal = ""; //Nuevo o Editar
    $scope.modal = {
        showConfirmEliminar: false,
        id: ""
    }

    $scope.deleteTemplate = "views/pages/common/dialogs/dialogEliminarGral.html";
    $scope.importanciaSelected = "<span><i class='fa fa-circle text-success'></i> Baja</span><span class='caret'></span>";
    $scope.tareasCalendario = [];
    $scope.allDay = false;


    function init() {
        $scope.usuario = CommonUtility.getUserId();

        $('.datePicker').datetimepicker({
            weekStart: 1,
            todayBtn: 1,
            autoclose: 1,
            todayHighlight: 1,
            startView: 2,
            minView: 2,
            forceParse: 0
        });

        $('.datetimepicker').datetimepicker({
            format: 'dd/mm/yyyy hh:ii',
            weekStart: 1,
            todayBtn: 1,
            autoclose: 1,
            todayHighlight: 1,
            startView: 2,
            maxView: 3,
            forceParse: 0
        });

      $('#calendar').fullCalendar({

          selectable: true,

          header: {
              left: 'prev,next today',
              center: 'title',
              right: 'month,agendaWeek,agendaDay'
          },

          views: {
              month: {
                  titleFormat: "MMMM YYYY",
                  columnFormat: "ddd"
              },
              week: {
                  columnFormat: "ddd",
                  slotLabelFormat: 'h(:mm)a'
              },
              day: {
                  titleFormat: "dddd D MMMM YYYY",
                  columnFormat: "dddd D",
                  slotLabelFormat: 'h(:mm)a'
              }
          },
          eventClick: function(event, jsEvent, view) {
            showEditTarea(event);
          },
          dayNamesShort: ['D', 'L', 'M', 'Mi', 'J', 'V', 'S'],

          eventLimit: true,

          select: function(startDate, endDate) {
              showTareaDay(startDate);
          },

          viewRender: function(view, element) {

              CommonUtility.showWait();

              TareasFactory.queryPanel({

                  idModel: $scope.usuario

              }, function(tareas) {

                  $scope.tareasCalendario = [];

                  reacomodarTareas(tareas);

                  $('#calendar').fullCalendar(
                          'removeEvents'
                  );

                  $('#calendar').fullCalendar(
                          'addEventSource',
                          $scope.tareasCalendario
                  );

                  $('#calendar').fullCalendar(
                          'refetchEvents'
                  );

                  CommonUtility.closeWait();
              });
          },

          events: $scope.tareasCalendario
      });
    }
    function showEditTarea(event) {

        $scope.tipoModal = "Editar";

        $scope.evento = {
            id: event.idTarea,
            titulo: event.title,
            descripcion: event.descripcion,
            categoriaId: event.categoriaId,
            fechaHoraDesdeAlta: moment(event.start).format("DD/MM/YYYY"),
            fechaHoraHastaAlta: moment(event.start).format("DD/MM/YYYY"),
            importancia: event.importancia
        };

        switch (event.importancia) {

            case 1:
                $scope.importanciaSelected =
                    "<span><i class='fa fa-circle text-success'></i> Baja</span><span class='caret'></span>";
                break;

            case 2:
                $scope.importanciaSelected =
                    "<span><i class='fa fa-circle text-warning'></i> Media</span><span class='caret'></span>";
                break;

            case 3:
                $scope.importanciaSelected =
                    "<span><i class='fa fa-circle text-danger'></i> Alta</span><span class='caret'></span>";
                break;
        }

        $scope.$apply();

        $('#eventModal').modal({
            show: true
        });
    }
    function reacomodarEventos(data) {
        var eventos = [];
        for (var i = 0; i < data.length; i++) {
            var evento = new Object();
            evento.id = data[i].id;
            evento.title = data[i].titulo;
            evento.descripcion = data[i].descripcion;
            evento.tipoLiquidacion = data[i].tipoLiquidacion;

            evento.start = new Date(moment(data[i].fechaHoraDesde).format("YYYY/MM/DD HH:mm:ss"));
            evento.end = new Date(moment(data[i].fechaHoraHasta).format("YYYY/MM/DD HH:mm:ss"));

            evento.editable = true;
            evento.allDay = (data[i].diaCompleto == 'S') ? true : false;

            switch (data[i].importancia) {
                case 1:
                    evento.className = ['calendarImp1', 'calendar'];
                    break;
                case 2:
                    evento.className = ['calendarImp2', 'calendar'];
                    break;
                case 3:
                    evento.className = ['calendarImp3', 'calendar'];
                    break;
            }
            eventos.push(evento);
        }
        $scope.eventos = eventos;
        if (!$scope.$$phase) {
            $scope.$apply();
        }
    }
    function reacomodarTareas(data) {

        for (var i = 0; i < data.length; i++) {

            var tarea = new Object();

            /*
             * Prefijo para evitar confundir
             * IDs de tareas con IDs de eventos.
             */
            tarea.id = "tarea_" + data[i].id;

            tarea.idTarea = data[i].id;

            tarea.title = data[i].titulo;

            tarea.descripcion = data[i].descripcion;
            tarea.categoriaId = data[i].categoriaId;
            tarea.importancia = data[i].importancia;

            /*
             * La tarea tiene una sola fecha,
             * por eso la mostramos como evento
             * de día completo.
             */
            tarea.start =
                    new Date(
                        moment(
                            data[i].fecha
                        ).format("YYYY/MM/DD")
                    );

            tarea.allDay = true;

            /*
             * Por ahora NO permitimos editar una
             * tarea arrastrándola desde el calendario.
             */
            tarea.editable = false;

            /*
             * Nos permite distinguir después
             * una tarea de un evento normal.
             */
            tarea.esTarea = true;

            /*
             * Conservamos el estado por si después
             * queremos mostrar distinto A / C.
             */
            tarea.estado = data[i].estado;

            switch (data[i].importancia) {

                case 1:
                    tarea.className =
                            ['calendarImp1', 'calendar'];
                    break;

                case 2:
                    tarea.className =
                            ['calendarImp2', 'calendar'];
                    break;

                case 3:
                    tarea.className =
                            ['calendarImp3', 'calendar'];
                    break;
            }
            if (data[i].estado == "C") {
                tarea.className.push("tareaCerrada");
            }

            $scope.tareasCalendario.push(
                    tarea
            );
        }
    }

    function showEventDay(startDate, endDate) {
        $scope.tipoModal = "Nuevo";

        var view = $('#calendar').fullCalendar('getView').name;
        $scope.view = view;

        if (view == 'month') {
            $scope.allDay = true;
            $scope.evento.fechaHoraDesdeAlta = startDate.format("DD/MM/YYYY");
            endDate = endDate.subtract(1, "days"); //resto un dia para que no arranque en la fecha siguiente a la seleccionada
            $scope.evento.fechaHoraHastaAlta = endDate.format("DD/MM/YYYY");

        } else { // view == 'agendaWeek' o 'agendaDay'
            $scope.allDay = (view == 'agendaDay') ? !startDate.hasTime() : !startDate.hasTime() && !endDate.hasTime();

            if (!$scope.allDay) {
                $scope.evento.fechaHoraDesdeAlta = startDate.format("DD/MM/YYYY HH:mm");
                $scope.evento.fechaHoraHastaAlta = endDate.format("DD/MM/YYYY HH:mm");
            } else {
                $scope.evento.fechaHoraDesdeAlta = startDate.format("DD/MM/YYYY");
                $scope.evento.fechaHoraHastaAlta = endDate.format("DD/MM/YYYY");
            }
        }

        $scope.$apply();
        $('#eventModal').modal({ show: true });

    }

    function showEditEvent(event) {
        $scope.tipoModal = "Editar";

        var view = $('#calendar').fullCalendar('getView').name;
        $scope.view = view;

        $scope.evento.id = event.id;
        $scope.evento.titulo = event.title;
        $scope.evento.descripcion = event.descripcion;
        $scope.evento.tipoLiquidacion = event.tipoLiquidacion;

        if (view == 'month') {
            if (event.end) {
                $scope.allDay = !event.start.hasTime() && !event.end.hasTime();
            } else {
                $scope.allDay = !event.start.hasTime();
            }

            if ($scope.allDay) {
                $scope.evento.fechaHoraDesdeAlta = event.start.format("DD/MM/YYYY");
                if (event.end) {
                    event.end = event.end.subtract(1, "days"); //resto un dia para que no arranque en la fecha siguiente a la seleccionada
                    $scope.evento.fechaHoraHastaAlta = event.end.format("DD/MM/YYYY");
                } else {
                    $scope.evento.fechaHoraHastaAlta = event.start.format("DD/MM/YYYY");
                }
            } else {
                $scope.evento.fechaHoraDesdeAlta = event.start.format("DD/MM/YYYY HH:mm");
                if (event.end) {
                    $scope.evento.fechaHoraHastaAlta = event.end.format("DD/MM/YYYY HH:mm");
                } else {
                    $scope.evento.fechaHoraHastaAlta = event.start.format("DD/MM/YYYY HH:mm");
                }
            }

        } else {

            if (view == 'agendaDay') {
                $scope.allDay = !event.start.hasTime();
            } else { //if(view == 'agendaWeek') {
                if (event.end) {
                    $scope.allDay = !event.start.hasTime() && !event.end.hasTime();
                } else {
                    $scope.allDay = !event.start.hasTime();
                }
            }

            if ($scope.allDay) {
                $scope.evento.fechaHoraDesdeAlta = event.start.format("DD/MM/YYYY");
                if (event.end) {
                    $scope.evento.fechaHoraHastaAlta = event.end.format("DD/MM/YYYY");
                } else {
                    $scope.evento.fechaHoraHastaAlta = event.start.format("DD/MM/YYYY");
                }
            } else {
                $scope.evento.fechaHoraDesdeAlta = event.start.format("DD/MM/YYYY HH:mm");
                if (event.end) {
                    $scope.evento.fechaHoraHastaAlta = event.end.format("DD/MM/YYYY HH:mm");
                } else {
                    $scope.evento.fechaHoraHastaAlta = event.start.format("DD/MM/YYYY HH:mm");
                }
            }

        }

        switch (event.className[0]) {
            case 'calendarImp1':
                $scope.evento.importancia = 1;
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-success'></i> Baja</span><span class='caret'></span>";
                break;
            case 'calendarImp2':
                $scope.evento.importancia = 2;
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-warning'></i> Media</span><span class='caret'></span>";
                break;
            case 'calendarImp3':
                $scope.evento.importancia = 3;
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-danger'></i> Alta</span><span class='caret'></span>";
                break;
        }
        $scope.$apply();
        $('#eventModal').modal({ show: true });
    }

    $scope.seleccionarImportancia = function(importancia) {
        switch (importancia) {
            case "alta":
                $scope.evento.importancia = 3;
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-danger'></i> Alta</span><span class='caret'></span>";
                break;
            case "media":
                $scope.evento.importancia = 2;
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-warning'></i> Media</span><span class='caret'></span>";
                break;
            case "baja":
                $scope.evento.importancia = 1;
                $scope.importanciaSelected = "<span><i class='fa fa-circle text-success'></i> Baja</span><span class='caret'></span>";
                break;
        }
    }

   $scope.volverPortales = function() {

       $rootScope.$broadcast(
           "actualizarTareasDashboard"
       );

       CommonUtility.saveMenu(null);

       $scope.mostrarPortales = true;
       $scope.menuesUsuario = [];

       $state.go(
           "home",
           {
               data: null
           }
       );
   };

    $scope.close = function() {
        $('#eventModal').modal('toggle');
        $scope.evento = {
            id: null,
            titulo: "",
            descripcion: "",
            fechaHoraDesdeAlta: "",
            fechaHoraHastaAlta: "",
            importancia: ""
        }
        $scope.importanciaSelected = "<span><i class='fa fa-circle text-success'></i> Baja</span><span class='caret'></span>"
    }

   $scope.delete = function() {

       $scope.modal.id =
           $scope.evento.id;

       $scope.modal.showConfirmEliminar =
           true;
   };
    function showTareaDay(startDate) {

      $scope.tipoModal = "Nueva";

      $scope.evento = {
        id: null,
        titulo: "",
        categoriaId: 1,
        descripcion: "",
        categoriaId: null,
        fechaHoraDesdeAlta: startDate.format("DD/MM/YYYY"),
        fechaHoraHastaAlta: startDate.format("DD/MM/YYYY"),
        importancia: 1
    };

    $scope.importanciaSelected =
        "<span><i class='fa fa-circle text-success'></i> Baja</span><span class='caret'></span>";

    $scope.$apply();

    $('#eventModal').modal({
        show: true
    });
}
 $scope.doEliminar = function(id) {

     CommonUtility.showWait();

     TareasFactory.delete(
         {
             idModel: id
         },
         function(data) {

             $scope.modal.showConfirmEliminar = false;

             $scope.close();

             CommonUtility.showSuccessMessage(
                 "La tarea se eliminó correctamente."
             );

             /*
              * Recargamos las tareas del calendario.
              */
             TareasFactory.queryPanel({

                 idModel: $scope.usuario

             }, function(tareas) {

                 $scope.tareasCalendario = [];

                 reacomodarTareas(tareas);

                 $('#calendar').fullCalendar(
                     'removeEvents'
                 );

                 $('#calendar').fullCalendar(
                     'addEventSource',
                     $scope.tareasCalendario
                 );

                 $('#calendar').fullCalendar(
                     'refetchEvents'
                 );

                 CommonUtility.closeWait();
             });
         }
     );
 };

    $scope.save = function() {

        CommonUtility.showWait();

        var fecha =
            $scope.evento.fechaHoraDesdeAlta.split("/");

        var fechaTarea =
            new Date(
                fecha[2]
                + "-"
                + fecha[1]
                + "-"
                + fecha[0]
                + "T00:00:00"
            ).getTime();

        var tarea = {
            titulo: $scope.evento.titulo,
            descripcion: $scope.evento.descripcion,
            categoriaId: $scope.evento.categoriaId,

            importancia:
                ($scope.evento.importancia == "")
                    ? 1
                    : $scope.evento.importancia,

            usuarioId: $scope.usuario,
            estado: "A",
            fecha: fechaTarea,
            fechaFormateada: fechaTarea
        };

        /*
         * Si estamos editando, mandamos también el ID.
         */
        if ($scope.tipoModal == "Editar") {
            tarea.id = $scope.evento.id;
        }

        var accion =
            ($scope.tipoModal == "Editar")
                ? "update"
                : "save";

        TareasFactory[accion](
            tarea,
            function(data) {

                $scope.close();

                CommonUtility.showSuccessMessage(
                    ($scope.tipoModal == "Editar")
                        ? "La tarea se editó correctamente."
                        : "La tarea se creó correctamente."
                );

                /*
                 * Recargamos solamente las tareas.
                 */
                TareasFactory.queryPanel({

                    idModel: $scope.usuario

                }, function(tareas) {

                    $scope.tareasCalendario = [];

                    reacomodarTareas(tareas);

                    $('#calendar').fullCalendar(
                        'removeEvents'
                    );

                    $('#calendar').fullCalendar(
                        'addEventSource',
                        $scope.tareasCalendario
                    );

                    $('#calendar').fullCalendar(
                        'refetchEvents'
                    );

                    CommonUtility.closeWait();
                });
            }
        );
    };

    init();
});
