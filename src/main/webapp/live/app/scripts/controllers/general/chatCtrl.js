'use strict';

angular.module('Common.ChatCtrl', []).controller('chatCtrl', function($http, $scope, ChatSocket, CommonUtility, LegajoFotoFactory, $rootScope) {
    $scope.participants = new Array();
    $scope.conversacionActiva = new Object();
    $scope.showConversacion = false;
    $scope.showCrearConversacion = false;
    $scope.mymessage = "";
    $scope.mostrarSoloConectados = false;
    $scope.resultadoSearch = new Array();
    $scope.participantSelected = null;
    $scope.alertNotify = false;
    $scope.notify = new Object();
    $scope.unreadMessages = 0;
    var baseUrlChat = location.protocol + '//' + location.hostname + ':' + location.port + '/chata';
    $scope.equiposDifusion = [];
    $scope.canalesChat = [];

    cargarEquiposDifusion();
    $scope.myImg = "";
   function cargarCanalesChat() {

       var idUsuario = CommonUtility.getUserId();

       $http({
           method: "GET",
           url: location.protocol + '//' +
                location.hostname + ':' +
                location.port +
                '/Sv_Web/chat/difusion/no-leidos/' + idUsuario

       }).then(function(response) {

           $scope.canalesChat = [];

           for (var i = 0; i < response.data.length; i++) {

               var idEquipo = response.data[i][0];
               var cantidad = response.data[i][1];

               for (var j = 0; j < $scope.equiposDifusion.length; j++) {

                   var equipo = $scope.equiposDifusion[j];

                   if (Number(equipo.id) === Number(idEquipo)) {

                       $scope.canalesChat.push({
                           id: equipo.id,
                           nombre: equipo.nombre,
                           msjNoLeidos: cantidad
                       });

                       break;
                   }
               }
           }

           // NUEVO: comprobar qué canales se cargaron
           console.log("CANALES CHAT:", $scope.canalesChat);

          // Actualizar contador general del chat
          recalcularMensajesNoLeidos();

       });
   }

    function getImgByLegajo(legajo, asingTo, callback) {

        var urlImg = "imgs/default_avatar_male.png";

        LegajoFotoFactory["operaciones"].query({
            legajo: legajo
        }, function(data) {

            if (data.idFoto) {

                if (data.idFoto != 0) {

                    var baseUrl =
                        location.protocol + '//' +
                        location.hostname + ':' +
                        location.port + '/Sv_Web';

                    urlImg =
                        baseUrl +
                        "/documentoLegajo/file/download/" +
                        legajo +
                        '?decache=' + Math.random();
                }
            }

            if (asingTo == "myImg") {

                $scope[asingTo] = urlImg;

            } else {

                for (var i = 0; i < $scope.participants.length; i++) {

                  /* console.log(
                        "BUSCO FOTO legajo:",
                        legajo,
                        "participant:",
                        $scope.participants[i]
                    );*/
                    if (String($scope.participants[i].legajo) == String(legajo)) {

                       // console.log("ASIGNO FOTO:", urlImg);

                        $scope.participants[i].img = urlImg;

                        var imgElement =
                            document.getElementById(
                                "img_" + $scope.participants[i].username
                            );

                        if (imgElement) {
                            imgElement.src = urlImg;
                        }
                    }
                }
            }

            (callback) ? callback() : "";

        });
    }
   $scope.indiceFotosCargadas = 0;

   $scope.cargarFotosChat = function() {

       if ($scope.indiceFotosCargadas == 0) {
           $scope.cargarSiguienteLoteFotos();
       }
   };

 $scope.cargarSiguienteLoteFotos = function() {

     var cantidadPorLote = 20;

     var limite =
         Math.min(
             $scope.indiceFotosCargadas + cantidadPorLote,
             $scope.participants.length
         );

     for (var i = $scope.indiceFotosCargadas;
          i < limite;
          i++) {

         var participant =
             $scope.participants[i];

         if (participant.legajo &&
             !participant.fotoCargada) {

             participant.fotoCargada = true;

             getImgByLegajo(
                 participant.legajo
             );
         }
     }

     $scope.indiceFotosCargadas =
         limite;
 };
   $scope.scrollChatUsuarios = function(elemento) {

       var filas =
           elemento.querySelectorAll(
               ".chat-friend-list li"
           );

       if (!filas || filas.length == 0) {
           return;
       }

       var altoFila =
           filas[0].offsetHeight;

       if (!altoFila) {
           return;
       }

       /*
        * Calculamos aproximadamente qué usuario
        * está llegando al final de la zona visible.
        */
       var ultimoVisible =
           Math.ceil(
               (elemento.scrollTop +
                elemento.clientHeight)
               / altoFila
           );

       /*
        * Cuando estamos a 5 usuarios del final
        * del lote cargado, pedimos otros 20.
        */
       if (ultimoVisible >=
           $scope.indiceFotosCargadas - 5) {

           $scope.cargarSiguienteLoteFotos();
       }
   };
    $scope.doLoginChat = function() {

        var idUsuario = CommonUtility.getUserId();
        var legajo = CommonUtility.getUserLegajo();
        var nombre = CommonUtility.getUserName();

        var datos = {
            username: idUsuario + "_" + nombre,
            password: Math.random()
        };

        $http({
            method: "POST",
            url: baseUrlChat + "/login",
            data: $.param(datos),
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'
            }

        }).then(function mySuccess(response) {

            console.log("Data", response);

            getImgByLegajo(legajo, "myImg", function() {

                cargarUsuariosChat(function() {

                    initStompClient();

                });

            });

        }, function myError(response) {

            console.log("Data Error", response);

        });
    }

   $scope.mostrarConversacion = function(user, messages) {
       $scope.mymessage = "";

       $scope.showCrearConversacion = false;
       $scope.conversacionActiva.username = user.username;
       $scope.conversacionActiva.nombre = user.nombre;
       $scope.conversacionActiva.img = getImg(user.username);
       $scope.showConversacion = true;

       var idUsuarioLogueado = CommonUtility.getUserId();

       $http({
           method: "GET",
           url: location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web/chat/mensajes/' + idUsuarioLogueado + '/' + user.username
       }).then(function(response) {

           user.messages = [];

           for (var i = 0; i < response.data.length; i++) {
               var item = response.data[i];

               var msj = {};
               msj.id = i;
               msj.message = item.mensaje;

               msj.tieneAdjunto = item.tieneAdjunto;
               msj.idDocumento = item.idDocumento;
               msj.nombreAdjunto = item.nombreAdjunto;

               if (item.emisorIdUsuario == idUsuarioLogueado) {
                   msj.username = "you";
               } else {
                   msj.username = user.username;
               }

               var fecha = new Date(item.fechaHora);
               var hora = fecha.getHours();
               hora = (hora < 10) ? "0" + hora : hora;

               var min = fecha.getMinutes();
               min = (min < 10) ? "0" + min : min;

               msj.time = hora + ":" + min + " hs.";

               user.messages.push(msj);
           }

           $scope.conversacionActiva.messages = user.messages;

           limpiarNoLeidos(user.username);
           recalcularMensajesNoLeidos();
           marcarMensajesLeidos(user.username, idUsuarioLogueado);
           scrollChatAlFinal();
       });
   };

    $scope.nuevoChat = function() {
        $scope.showConversacion = false;
        $scope.showCrearConversacion = true;
    }

    $scope.mostrarConversacionNotify = function(user, nombre) {

        $scope.mymessage = "";

        var messages = getMessages(user);
        var img = getImg(user);

        $scope.conversacionActiva.username = user;
        $scope.conversacionActiva.nombre = nombre;
        $scope.conversacionActiva.img = img;
        $scope.conversacionActiva.messages = messages;

        $scope.showConversacion = true;
        $scope.alertNotify = false;

        limpiarNoLeidos(user);

        recalcularMensajesNoLeidos();

        $('.toggle-right-sidebar').click();
    }

    $scope.ocultarNotify = function() {
        $scope.alertNotify = false;
    }

$scope.sendMessage = function(user, nombre) {
    var participant = getParticipant(user);

    if (!participant) {
        return;
    }

    var textoMensaje = $scope.mymessage;

    var mensajeGuardar = {
        emisorIdUsuario: CommonUtility.getUserId(),
        receptorIdUsuario: user,
        mensaje: textoMensaje,
        tieneAdjunto: 0
    };

    $http({
        method: "POST",
        url: location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web/chat/mensaje',
        data: mensajeGuardar
    }).then(function(response) {

        var msj = {
            username: "you",
            message: textoMensaje,
            tieneAdjunto: 0
        };

        var hora = new Date().getHours();
        hora = (hora < 10) ? "0" + hora : hora;

        var min = new Date().getMinutes();
        min = (min < 10) ? "0" + min : min;

        msj.time = hora + ":" + min + " hs.";
        msj.id = participant.messages.length;

        participant.messages.push(msj);

        participant.ultimaActividad = new Date().getTime();

        ordenarParticipantes();

        if ($scope.showConversacion) {
            scrollChatAlFinal();
        }

        if (participant.online) {
            var sendTo = user + "_" + nombre;
            var destination = "/app/chat.private." + sendTo;

            ChatSocket.send(destination, {}, JSON.stringify({
                message: textoMensaje
            }));
        }

        $scope.showCrearConversacion = false;
        $scope.sendToNew = '';
        $scope.mymessage = '';
    });
};
    $scope.searchParticipantes = function(text) {
        var resultado = new Array();
        $scope.participantSelected = null;

        if (text != '') {
            for (var i = 0; i < $scope.participants.length; i++) {
                var strCompare = $scope.participants[i].nombre.substr(0, text.length).toLowerCase();
                if (text.localeCompare(strCompare, 'es', { sensitivity: 'base' }) == 0) resultado.push($scope.participants[i]);
            }
        }

        $scope.resultadoSearch = resultado;
    }

    $scope.seleccionarParticipante = function(participant) {
        $scope.participantSelected = participant;
        $scope.sendToNew = participant.nombre;
    }

    $scope.doKeyPress = function(keyEvent, user) {

      if (keyEvent.which === 13) {

        if ($scope.conversacionActiva.idEquipo) {

            $scope.sendDifusion();

        } else {

            $scope.sendMessage(user.username, user.nombre);
        }
       }
    };

    function existParticipant(participant) {
        var exist = false;
        for (var i = 0; i < $scope.participants.length; i++) {
            if (participant == $scope.participants[i].username) {
                exist = true;
                break;
            }
        }
        return exist;
    }
    $scope.cerrarConversacionAlCambiarTab = function() {
        $scope.showConversacion = false;
        $scope.showCrearConversacion = false;
        $scope.conversacionActiva = {};
    };

    function getImg(user) {
        var img = "";
        for (var i = 0; i < $scope.participants.length; i++) {
            if ($scope.participants[i].username == user) {
                img = $scope.participants[i].img;
            }
        }
        return img;
    }

    function getMessages(user) {
        var messages = [];
        for (var i = 0; i < $scope.participants.length; i++) {
            if ($scope.participants[i].username == user) {
                messages = $scope.participants[i].messages;
            }
        }
        return messages;
    }

    function addMensajeNoLeido(user) {
        for (var i = 0; i < $scope.participants.length; i++) {
            if ($scope.participants[i].username == user) {
                $scope.participants[i].msjNoLeidos++;
            }
        }
    }

    function limpiarNoLeidos(user) {
        for (var i = 0; i < $scope.participants.length; i++) {
            if ($scope.participants[i].username == user) {
                $scope.participants[i].msjNoLeidos = 0;
            }
        }
    }
    function moverParticipanteArriba(username) {
        for (var i = 0; i < $scope.participants.length; i++) {
            if ($scope.participants[i].username == username) {
                var participante = $scope.participants.splice(i, 1)[0];
                $scope.participants.unshift(participante);
                break;
            }
        }
    }
   function ordenarParticipantes() {
        $scope.participants.sort(function(a, b) {

            if (a.msjNoLeidos > 0 && b.msjNoLeidos == 0) {
                return -1;
            }

            if (a.msjNoLeidos == 0 && b.msjNoLeidos > 0) {
                return 1;
            }

            return (b.ultimaActividad || 0) - (a.ultimaActividad || 0);
        });
    }
    function marcarMensajesLeidos(emisor, receptor) {
        $http({
            method: "POST",
            url: location.protocol + '//' + location.hostname + ':' + location.port +
                 '/Sv_Web/chat/mensajes/marcar-leidos/' + emisor + '/' + receptor
        });
    }
    function getParticipant(username) {
        for (var i = 0; i < $scope.participants.length; i++) {
            if ($scope.participants[i].username == username) {
                return $scope.participants[i];
            }
        }
        return null;
    }
function scrollChatAlFinal() {
    setTimeout(function() {
        var chatItems = $('.chat-items');
        chatItems.scrollTop(chatItems[0].scrollHeight);
    }, 300);
}
 function cargarUsuariosChat(callback) {

     $http({
         method: "GET",
         url: location.protocol + '//' + location.hostname + ':' + location.port +
              '/Sv_Web/portales/usuario?receptor=' + CommonUtility.getUserId()
     }).then(function(response) {

         var usuarios = response.data;

         for (var i = 0; i < usuarios.length; i++) {

             var usuario = usuarios[i];

             if (usuario.id != CommonUtility.getUserId()) {

                 var existente = getParticipant(usuario.id);

                 if (existente) {

                     existente.msjNoLeidos = usuario.msjNoLeidos || 0;
                     existente.ultimaActividad = usuario.ultimaActividad || 0;

                 } else {

                     var participant = {};

                     participant.username = usuario.id;
                     participant.legajo = usuario.legajo;
                     participant.nombre = usuario.nombre;
                     participant.time = "";
                     participant.messages = [];
                     participant.msjNoLeidos = usuario.msjNoLeidos || 0;
                     participant.ultimaActividad = usuario.ultimaActividad || 0;
                     participant.online = false;
                     participant.img = "imgs/default_avatar_male.png";

                     $scope.participants.push(participant);

                     //getImgByLegajo(participant.legajo);
                 }
             }
         }

         ordenarParticipantes();
         recalcularMensajesNoLeidos();

         if (callback) {
             callback();
         }

     });
 }
  function recalcularMensajesNoLeidos() {

      var total = 0;

      // Contar mensajes privados
      for (var i = 0; i < $scope.participants.length; i++) {
          total += Number($scope.participants[i].msjNoLeidos || 0);
      }

      // Contar mensajes de difusión
      for (var j = 0; j < $scope.canalesChat.length; j++) {
          total += Number($scope.canalesChat[j].msjNoLeidos || 0);
      }

      $scope.unreadMessages = total;
      $rootScope.unreadMessages = total;

      console.log("TOTAL NO LEIDOS:", total);
  }
    //function scroll new messages
    (function($) {
        $.fn.goTo = function() {
            $('.chat-items').animate({
                scrollTop: $(this).offset().top + 'px'
            }, 'fast');
            return this; // for chaining...
        }
    })(jQuery);


    var initStompClient = function() {
        ChatSocket.init(window.location.origin + '/chata/ws');
        ChatSocket.connect(function(frame) {

            $scope.username = frame.headers['user-name'];

            //LOGIN
  ChatSocket.subscribe("/app/chat.participants", function(message) {

      var participants = JSON.parse(message.body);

      console.log("PARTICIPANTS SOCKET:", participants);
      console.log("MI USER ID:", CommonUtility.getUserId());

      for (var i = 0; i < participants.length; i++) {

          var idUsuario = participants[i].username.split("_")[0];
          var nombre = participants[i].username.split("_")[1];

          participants[i].username = idUsuario;

          if (participants[i].username != CommonUtility.getUserId()) {

              var existente = getParticipant(participants[i].username);

              if (existente) {

                  existente.online = true;
                  existente.time = participants[i].time;
                  existente.nombre = nombre;

                  if (!existente.img && existente.legajo) {
                      getImgByLegajo(existente.legajo);
                  }

              } else {

                  var fecha = new Date(participants[i].time);

                  participants[i].time =
                      fecha.getDate() + "/" +
                      (fecha.getMonth() + 1) + "/" +
                      fecha.getFullYear() + " " +
                      fecha.getHours() + ":" +
                      fecha.getMinutes();

                  participants[i].messages = [];
                  participants[i].msjNoLeidos = 0;
                  participants[i].nombre = nombre;
                  participants[i].online = true;
                  participants[i].legajo = null;

                  $scope.participants.push(participants[i]);
              }
          }
      }

      ordenarParticipantes();
      $scope.$applyAsync();
  });
     ChatSocket.subscribe("/topic/chat.difusion", function(message) {

         console.log("DIFUSION RECIBIDA:", message);

         // Actualizar usuarios y notificaciones
         cargarUsuariosChat();
         cargarCanalesChat();

         // Si hay una conversación de difusión abierta,
         // actualizar sus mensajes
         if ($scope.showConversacion &&
             $scope.conversacionActiva &&
             $scope.conversacionActiva.idEquipo) {

        $scope.mostrarDifusion({
           id: $scope.conversacionActiva.idEquipo,
          nombre: $scope.conversacionActiva.nombre
        });
        }

         $scope.$applyAsync();
     });
            //NUEVO PARTICIPANTE
   ChatSocket.subscribe("/topic/chat.login", function(message) {

       var participant = JSON.parse(message.body);

       console.log("LOGIN SOCKET:", participant);
       console.log("MI USER ID:", CommonUtility.getUserId());

       var idUsuario = participant.username.split("_")[0];
       var nombre = participant.username.split("_")[1];

       participant.username = idUsuario;

       var existente = getParticipant(participant.username);

       if (existente) {

           existente.online = true;

           if (!existente.img && existente.legajo) {
               getImgByLegajo(existente.legajo);
           }

       } else {

           var fecha = new Date(participant.time);

           participant.time =
               fecha.getDate() + "/" +
               (fecha.getMonth() + 1) + "/" +
               fecha.getFullYear() + " " +
               fecha.getHours() + ":" +
               fecha.getMinutes();

           participant.messages = [];
           participant.msjNoLeidos = 0;
           participant.ultimaActividad = 0;
           participant.nombre = nombre;
           participant.online = true;
           participant.legajo = null;

           $scope.participants.push(participant);
       }

       ordenarParticipantes();
       $scope.$applyAsync();
   });
        ChatSocket.subscribe("/topic/chat.logout", function(message) {

            var username = JSON.parse(message.body).username;

            var idUsuario = username.split("_")[0];

            for (var index in $scope.participants) {

                if ($scope.participants[index].username == idUsuario) {

                    $scope.participants[index].online = false;

                    ordenarParticipantes();

                    break;
                }
            }
              $scope.$applyAsync();
        });

            ChatSocket.subscribe("/topic/chat.typing", function(message) {
                var parsed = JSON.parse(message.body);
                if (parsed.username == $scope.username) return;

                for (var index in $scope.participants) {
                    var participant = $scope.participants[index];

                    if (participant.username == parsed.username) {
                        $scope.participants[index].typing = parsed.typing;
                    }
                }
            });

            ChatSocket.subscribe("/topic/chat.message", function(message) {
                console.log("Nuevo Mensaje ", message)

                $scope.messages.unshift(JSON.parse(message.body));
            });

            //NUEVO MENSAJE
            ChatSocket.subscribe("/user/exchange/amq.direct/chat.message", function(message) {
                console.log("Nuevo Exchange ", message)

                var msj = JSON.parse(message.body);
                var hora = new Date().getHours();
                hora = (hora < 10) ? "0" + hora : hora;
                var min = new Date().getMinutes();
                min = (min < 10) ? "0" + min : min;
                msj.time = hora + ":" + min + " hs.";

               var idUsuario = msj.username.split("_")[0];
               var nombre = msj.username.split("_")[1];

               msj.username = idUsuario;

                for (var i = 0; i < $scope.participants.length; i++) {
                   if ($scope.participants[i].username == msj.username) {

                       msj.id = $scope.participants[i].messages.length;
                       msj.nombre = nombre;

                       $scope.participants[i].messages.push(msj);
                       $scope.participants[i].ultimaActividad = new Date().getTime();

                       if ($scope.conversacionActiva.username != msj.username) {

                           addMensajeNoLeido(msj.username);
                           recalcularMensajesNoLeidos();

                       } else {

                           marcarMensajesLeidos(msj.username, CommonUtility.getUserId());
                       }

                       ordenarParticipantes();

                       break;
                   }
                }

                if (!$scope.chatActivo) {
                    $scope.unreadMessages++;
                    $scope.alertNotify = true;
                    $scope.notify.username = msj.username;
                    $scope.notify.nombre = msj.nombre;
                    $scope.notify.message = (msj.message.length > 20) ? msj.message.substring(0, 34) + "..." : msj.message;
                    getImgByLegajo(msj.username + "Notify");

                    let message = "<div>";
                    message += "<img id='img_" + $scope.notify.username + "Notify' class='img-circle' style='height: 30px; width: auto;' src='imgs/default_avatar_male.png'>";
                    message += "&nbsp;<strong>" + $scope.notify.nombre.toUpperCase() + "</strong>&nbsp;";
                    message += "<span>dice: " + $scope.notify.message + "</span>"
                    message += "</div>";

                    $scope.utility.showInfoMessage(message);
                } else {
                    if ($scope.showConversacion) {
                       scrollChatAlFinal();
                    }
                }
            });

            ChatSocket.subscribe("/user/exchange/amq.direct/errors", function(message) {
                toaster.pop('error', "Error", message.body);
            });

        }, function(error) {
            toaster.pop('error', 'Error', 'Connection error ' + error);

        });
    };
    $scope.abrirAdjunto = function() {

        //if (!$scope.conversacionActiva.online) {
          //  return;
       // }

        document.getElementById("inputAdjuntoChat").click();
    }
  $scope.subirAdjuntoChat = function(files) {
      if (!files || files.length == 0) {
          return;
      }

      var file = files[0];

      var formData = new FormData();
      formData.append("file", file);

      $http.post(
          location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web/chat/adjunto',
          formData,
          {
              transformRequest: angular.identity,
              headers: { 'Content-Type': undefined }
          }
      ).then(function(response) {

          var documento = response.data;

          var mensajeAdjunto = {
              emisorIdUsuario: CommonUtility.getUserId(),
              receptorIdUsuario: $scope.conversacionActiva.username,
              mensaje: "",
              tieneAdjunto: 1,
              idDocumento: documento.id,
              nombreAdjunto: documento.nombre
          };

          $http({
              method: "POST",
              url: location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web/chat/mensaje',
              data: mensajeAdjunto
          }).then(function(responseMensaje) {

              var msj = {};
              msj.id = $scope.conversacionActiva.messages.length;
              msj.username = "you";
              msj.message = "";
              msj.tieneAdjunto = 1;
              msj.idDocumento = documento.id;
              msj.nombreAdjunto = documento.nombre;

              var hora = new Date().getHours();
              hora = (hora < 10) ? "0" + hora : hora;

              var min = new Date().getMinutes();
              min = (min < 10) ? "0" + min : min;

              msj.time = hora + ":" + min + " hs.";

              $scope.conversacionActiva.messages.push(msj);

              var participant = getParticipant($scope.conversacionActiva.username);
              if (participant) {
                  participant.messages = $scope.conversacionActiva.messages;
                  participant.ultimaActividad = new Date().getTime();
                  ordenarParticipantes();
              }

              document.getElementById("inputAdjuntoChat").value = "";
          });
      });
  };
  $scope.getUrlDescargaAdjunto = function(idDocumento) {
      return location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web/chat/adjunto/download/' + idDocumento;
  };

  $scope.mostrarDifusiones = function() {
      $scope.optSelected = 'difusion';
      cargarEquiposDifusion();
  };

  function cargarEquiposDifusion() {

      $http({
          method: "GET",
          url: location.protocol + '//' +
               location.hostname + ':' +
               location.port + '/Sv_Web/equipos'

      }).then(function(response) {

          $scope.equiposDifusion = response.data;

          cargarCanalesChat();
      });
  }
   $scope.mostrarDifusion = function(equipo) {

       $scope.conversacionActiva = {};

       $scope.conversacionActiva.idEquipo = equipo.id;
       $scope.conversacionActiva.nombre = equipo.nombre;
       $scope.conversacionActiva.messages = [];

       $scope.showConversacion = true;
       $scope.showCrearConversacion = false;

       var idUsuario = CommonUtility.getUserId();

       $http({
           method: "GET",
           url: location.protocol + '//' +
                location.hostname + ':' +
                location.port +
                '/Sv_Web/chat/difusion/mensajes/' +
                equipo.id + '/' + idUsuario

       }).then(function(response) {

           var mensajes = [];

           for (var i = 0; i < response.data.length; i++) {

               var item = response.data[i];

               var msj = {};

               msj.id = item.id;
               msj.message = item.mensaje;
               msj.tieneAdjunto = item.tieneAdjunto;
               msj.username = "difusion";
               msj.emisorIdUsuario = item.emisorIdUsuario;

               var fecha = new Date(item.fechaHora);

               var hora = fecha.getHours();
               hora = (hora < 10) ? "0" + hora : hora;

               var min = fecha.getMinutes();
               min = (min < 10) ? "0" + min : min;

               msj.time = hora + ":" + min + " hs.";

               mensajes.push(msj);
           }

           $scope.conversacionActiva.messages = mensajes;

           scrollChatAlFinal();

           // Marcar mensajes de difusión como leídos
          $http({
              method: "POST",
              url: location.protocol + '//' +
                   location.hostname + ':' +
                   location.port +
                   '/Sv_Web/chat/difusion/marcar-leidos/' +
                   equipo.id + '/' + idUsuario,

              // NUEVO: recibir la respuesta como texto
              transformResponse: [function(data) {
                  return data;
              }]

          }).then(function(response) {

              console.log("DIFUSION MARCADA COMO LEIDA:", response.data);

              // Limpiar contador del canal
              for (var j = 0; j < $scope.canalesChat.length; j++) {

                  if (Number($scope.canalesChat[j].id) === Number(equipo.id)) {

                      $scope.canalesChat[j].msjNoLeidos = 0;
                      break;
                  }
              }

              // Actualizar contador general
              recalcularMensajesNoLeidos();

          }, function(error) {

              console.error("Error al marcar difusión como leída:", error);

          });

       });

   };
   $scope.getNombreEmisor = function(idUsuario) {

       if (Number(idUsuario) === Number(CommonUtility.getUserId())) {
           return "Vos";
       }

       for (var i = 0; i < $scope.participants.length; i++) {

           if (Number($scope.participants[i].username) === Number(idUsuario)) {
               return $scope.participants[i].nombre;
           }
       }

       return "Usuario " + idUsuario;
   };
    $scope.filtroConectados = function(participant) {
      if (!$scope.mostrarSoloConectados) {
         return true;
      }

     return participant.online;
    };
    $scope.cantidadUsuariosConectados = function() {

        var cantidad = 0;

        for (var i = 0; i < $scope.participants.length; i++) {
            if ($scope.participants[i].online) {
                cantidad++;
            }
        }

        return cantidad;
    };

    $scope.sendDifusion = function() {
    var texto = $scope.mymessage;

    var body = {
        emisorIdUsuario: CommonUtility.getUserId(),
        idEquipo: $scope.conversacionActiva.idEquipo,
        mensaje: texto
    };

    $http({
        method: "POST",
        url: location.protocol + '//' + location.hostname + ':' + location.port + '/Sv_Web/chat/difusion',
        data: body
    }).then(function() {

        var msj = {};
        msj.id = $scope.conversacionActiva.messages.length;
        msj.username = "you";
        msj.message = texto;
        msj.tieneAdjunto = 0;

        var hora = new Date().getHours();
        hora = (hora < 10) ? "0" + hora : hora;

        var min = new Date().getMinutes();
        min = (min < 10) ? "0" + min : min;

        msj.time = hora + ":" + min + " hs.";

        $scope.conversacionActiva.messages.push(msj);

        $scope.mymessage = "";

        scrollChatAlFinal();
        ChatSocket.send("/app/chat.difusion", {}, JSON.stringify({
            message: texto
        }));
    });
};
    //$scope.doLoginChat();

})
