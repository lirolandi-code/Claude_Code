
<body>
<div class="container mt-2">

    {{-- @include('partials.marco-usuario') --}}


    <div class="row mr-0 mt-2">
      <h3 class="col pt-2">Agregar novedad</h3>
    </div>
    <hr class="mb-3 mt-0">


    <form action="{{ route('rrhh.novedades.guardar', $agente->A01A01) }}" method="post" class="" id="myForm" enctype="multipart/form-data">
      @csrf
      <input type="hidden" name="documento" value="{{$agente->A01A22}}">
      <input type="hidden" id="dependencia" name="dependencia" value="{{$agente->dependencia->P20V72}}">
      <input type="hidden" id="agente_actual" name="agente_actual" value="{{$agente->A01A01}}">

      <div class="row">
        <div class="col-3">
          <label for="fecha">Fecha</label>
          <input type="date" value="{{ old('fecha', date('Y-m-d')) }}" name="fecha" id="fecha" class="form-control" readonly>
        </div>

        <div class="col-3">
          <label for="hora">Hora</label>
          <input type="time" value="{{ old('hora', date('H:i')) }}" name="hora" id="hora" class="form-control" readonly>
        </div>
      </div>

      <hr class="mb-0">


      <div class="col-12 p-0">
        <label for="articulo" class="mt-3">Articulo</label>
        <select name="articulo" id="articulo" class="form-control multiple-select" onchange="articuloChanged()">
          @foreach ($articulos as $articulo)
            <option value="{{ $articulo->codigo }}" @selected(old('articulo')==$articulo->codigo)>{{ $articulo->codigo }} - {{ $articulo->descripcion }}</option>
          @endforeach
        </select> 
      </div>

      <label for="observaciones" class="mt-3">Observaciones</label>
      <textarea type="text" name="observaciones" id="observaciones" class="form-control">{{ old('observaciones') }}</textarea>

      <hr>

      <div class="row m-0 mt-3 p-0" id="secciones">
      </div>

      <label for="att_adjuntos">Archivos adjuntos</label>
      <div class="attachemnts-card p-2" id="att_adjuntos">
        <button class="btn btn-sm btn-plain upload-btn" type="button" id="att_btn_novedad">
            <i class="fa fa-plus mr-2 m-0 p-0" style="vertical-align:middle;"></i>Agregar archivo
        </button>
        <input name="adjuntos[]" id="adjuntos_novedad" type="file" class="file d-none" multiple
            accept=".csv, .xls, .xlsx, .doc, .docx, .png, .jpeg, .jpg, .txt, .zip, .rar, .csv, .pdf" />
        <div class="image-container mt-2" id="container_novedades_att">
          {{-- LAS IMAGENES SE AGREGAN ACA CON JAVASCRIPT --}}
        </div>
        <span class="att-leyenda">Puede adjuntar hasta 5 archivos</span>
      </div>
      
    </form>
    
    <div id="error_container" class="mt-3 p-3 border rounded d-none">
      <span id="error2"></span>
    </div>

    <div class="row mt-4 ml-0">
      <button class="btn btn-success" id="guardar" onclick="guardarCambios()">Guardar</button>
      <span class="text-danger m-2" id="error" style="display:none">El agente supera el tope de días para el artículo seleccionado</span>
    </div>

</div>
</body>

<link href="{{ asset('assets/css/multiple-select.css') }}" rel="stylesheet">
<link href="{{ asset('assets/css/select2.min.css') }}" rel="stylesheet">
<!-- <link href="{{ asset('assets/css/imageupload.css') }}" rel="stylesheet" /> -->


<script src="{{ asset('assets/js/multiple-select.js') }}"></script>
<script src="{{ asset('assets/js/select2.min.js') }}"></script>
<script src="{{ asset('assets/js/imageupload2.js') }}?v={{date('Ymdhi')}}"></script>

<script>
  var secciones = @json($articulos->toArray());
  var actual = {{date('Y')}};
  var agente_actual = @json($agente->A01A01);
  var familiares = {};
  var periodos = {};
  var usados = {};
  var topes = {};
  var articulos = {};
  var agente = undefined;
  var tipo_dias = 'L';

  var select_article = 'Seleccione un artículo';
  var not_found = "No se encontraron resultados";
  var searching = "Buscando...";

  var maximo = 730;
  var confirmado = false;

  var input_dias = undefined; //document.getElementById('dias')
  var input_desde = undefined; //document.getElementById('desde') 
  var input_hasta = undefined; //document.getElementById('hasta')
  //input_vuelve = undefined; //document.getElementById('vuelve')

  var input_articulo = document.getElementById('articulo')

  var guardar = document.getElementById('guardar')
  var error = document.getElementById('error')

  var container = document.getElementById('error_container');
  var error2 = document.getElementById('error2');

  var date = new Date();
  var currentDate = date.toISOString(true).substring(0,10);
  var currentTime = date.toISOString(true).substring(11,16);

  // $('.multiple-select').select2({
  //   language: { noResults: () => not_found, searching: () => searching, placeholder: select_article },
  // });

  
  async function cargarDatosAgente(agente) {
    var url = '/autoconsulta_v3/rrhh/agentes/' + agente;
    await fetch(url)
        .then(response => response.json())
        .then(response => procesarAgente(response.results))
        .catch(err => console.error(err));
  }

  function calcBusinessDays(start, end) {
    // This makes no effort to account for holidays
    // Counts end day, does not count start day

    // make copies we can normalize without changing passed in objects    
    var start = new Date(start);
    var end = new Date(end);

    // initial total
    var totalBusinessDays = 1;

    // normalize both start and end to beginning of the day
    start.setHours(0,0,0,0);
    end.setHours(0,0,0,0);

    var current = new Date(start);
    current.setDate(current.getDate() + 1);
    var day;

    // loop through each day, checking
    while (current <= end) {
        day = current.getDay();
        if (day >= 1 && day <= 5) {
            ++totalBusinessDays;
        }
        current.setDate(current.getDate() + 1);
    }

    return totalBusinessDays;
  }


  function procesarAgente(response) {
    input_articulo.setAttribute('disabled', 'disabled');
    console.log(response)
    // let need_refresh = false;
    // if (articulos.length > 0) {
    //   need_refresh = true;
    // }

    articulos = response.articulos;
    topes = response.topes;
    usados = response.usado;
    agente = response.agente;
    periodos = response.agente.periodos;
    familiares = response.agente.familiares;
    tipo_dias = 'L';


    input_articulo.innerHTML = '';
    articulos.forEach(art => {
      var opt = document.createElement('option');
      opt.value = art.codigo;
      opt.textContent = art.codigo + ' - ' + art.descripcion;
      input_articulo.appendChild(opt);
    });
    input_articulo.removeAttribute('disabled');

    guardar.disabled = false;
    
    // document.getElementById('documento').value = agente.nro_doc;
    
    document.getElementById('dependencia').value = response.dependencia ? response.dependencia.P20V72 : '';

    /* var ms = document.querySelector('.multiple-select');
    let w = ms.clientWidth;
    if (need_refresh) {
      $('#'+ms.id).multipleSelect('refreshOptions', {dropWidth: w});
    } else {
      $('#'+ms.id).multipleSelect({dropWidth: w});
    } */

    articuloChanged(true)
    cambiarConfirmado()

  }

  function parseDate(date) {
    var dd = date.substr(8, 2)
    var mm = parseInt(date.substr(5, 2)) - 1
    var yyyy = date.substr(0, 4)
    return new Date(yyyy,mm,dd)
  }

  function cambiarConfirmado() {
    //console.log(confirmado)
    confirmado = false;
    container.classList.remove('bg-danger');
    container.classList.remove('bg-warning');
    container.classList.add('d-none');
    error2.textContent = '';
    error2.classList.remove('text-white');
    //guardar.textContent = 'Guardar'
  }

  function cambioDias() {

    /* if (input_dias.value > maximo) {
      input_dias.value = maximo
    } */

    var fecha = parseDate(input_desde.value);
    var ms = fecha.getTime() + (86400000 * (input_dias.value -1));
    var nueva = new Date(ms);

    input_hasta.value = nueva.toISOString().split('T')[0]
  }

  function cambioHasta() {

    var fechadesde = parseDate(input_desde.value);
    var fechahasta = parseDate(input_hasta.value);
    var dif_time = fechahasta - fechadesde;
    if (dif_time < 0) {
      input_dias.value = 1;
      var ms = fechadesde.getTime();
      var nueva = new Date(ms);
      input_hasta.value = nueva.toISOString().split('T')[0]
    } else {
      var fecha = parseDate(input_desde.value);
      var ms = fecha.getTime() + (86400000 * (maximo -1));
      var nueva = new Date(ms);
      if (fechahasta > nueva) {
        input_hasta.value = nueva.toISOString().split('T')[0]
        dif_time = nueva - fechadesde;
      } 
      var dif_days = Math.ceil(dif_time / (1000 * 60 * 60 * 24)); 
      input_dias.value = dif_days + 1
    }
  }

  function cambioDesde() {
    var fechadesde = parseDate(input_desde.value);
    var fechahasta = parseDate(input_hasta.value);

    if (fechadesde >= fechahasta) {
      input_dias.value = 1;
    }
    cambioDias();
    return;
    //}

    actualizarMaximos()
  }

  function actualizarMaximos() {
    return;
    
    if (!input_desde || !input_desde.value) return;
    if (!input_dias) return;

    if (input_dias.value > maximo && tipo_dias!='H') {
      input_dias.value = maximo
    } 

    input_dias.value = 1;

    var fecha = parseDate(input_desde.value);
    var ms = fecha.getTime() + (86400000 * (maximo -1));
    var nueva = new Date(ms);
    
    if ( tipo_dias!='H') {
      input_hasta.setAttribute('max', nueva.toISOString().split('T')[0])
      input_dias.setAttribute("max", maximo);
    } else {
      input_hasta.removeAttribute('max');
      input_dias.removeAttribute('max');
    }

    cambioDias()
  }


  /* function justificarChanged() {
    checked = document.getElementById('justificar').checked;
    guardar.textContent = checked ? 'Confirmar' : 'Guardar';
  } */

  function crearSecciones(sel) {
    input_dias = undefined;
    input_desde = undefined;
    input_hasta = undefined;

    //var fperiodos = [];

    var sec_cont = document.querySelector('#secciones');
    sec_cont.innerHTML = "";

    try {
      inputs = articulos.find(s => s.codigo === sel);
    } catch (error) {
      inputs = undefined;
    }
   
    if (!inputs) return;
    
   
    counter = 0;
    inputs.secciones.forEach(sec => {
      console.log(sec);
      console.log("SECCION", sec.idSeccion)

      if (sec.idSeccion==2) {
        var dsec = document.createElement('div');
        dsec.classList.add('p-0');
        dsec.classList.add('col-12');
        dsec.classList.add('d-flex');
        if (counter > 0) dsec.classList.add('mt-3');
        dsec.innerHTML = `<div>
            <label for="fecha_desde">Fecha desde</label>
            <input class="form-control" type="date" id="fecha_desde"
              name="fecha_desde" autocomplete="false" value="" oninput="cambioDesde()"
              style="width:160px;">
          </div>
          <div class="p-0 ml-3">
            <label for="dias">Dias</label>
            <input class="form-control" type="number" id="dias" min="1" max="365"
              name="dias" autocomplete="false" value="1" oninput="cambioDias()"
              style="max-width:130px;">
          </div>
          <div class="p-0 ml-3">
            <label for="fecha_hasta">Fecha hasta</label>
            <input class="form-control" type="date" id="fecha_hasta"
              name="fecha_hasta" autocomplete="false" value="" oninput="cambioHasta()"
              style="width:160px;">
          </div>`;
        sec_cont.appendChild(dsec);
        counter++;

        input_desde = document.getElementById('fecha_desde');
        input_hasta = document.getElementById('fecha_hasta');
        input_dias = document.getElementById('dias');
        input_desde.value = currentDate;
        input_hasta.value = currentDate;

      }

      if (sec.idSeccion==3) {
        var dsec = document.createElement('div');
        dsec.classList.add('p-0');
        dsec.classList.add('col-12');
        dsec.classList.add('d-flex');
        if (counter > 0) dsec.classList.add('mt-3');
        var txt = `<div class="col-12 p-0"><label for="periodo">Perdíodo</label>
          <select name="periodo" id="periodo" class="form-control" onchange="periodoChanged()">`;
        periodos.forEach(per => {
          txt += `<option value="` + per.P33W69 + `">` + per.P33W69 + ' - ' + per.P33W83 + ` días</option>`;
        });
        txt += `</select></div>`;
        dsec.innerHTML = txt;
        sec_cont.appendChild(dsec);
        counter++;
      }

      if (sec.idSeccion==4) {
        var dsec = document.createElement('div');
        dsec.classList.add('p-0');
        dsec.classList.add('col-12');
        dsec.classList.add('d-flex');
        if (counter > 0) dsec.classList.add('mt-3');
        dsec.innerHTML = `<div>
            <label for="fecha_desde">Fecha desde</label>
            <input class="form-control" type="date" id="fecha_desde"
              name="fecha_desde" autocomplete="false" value="" oninput="cambioDesde()"
              style="width:160px;">
          </div>
          <div class="p-0 ml-3">
            <label for="dias">Dias</label>
            <input class="form-control" type="number" id="dias" min="1" max="365"
              name="dias" autocomplete="false" value="1" oninput="cambioDias()"
              style="max-width:130px;">
          </div>
          <div class="p-0 ml-3">
            <label for="fecha_hasta">Fecha hasta</label>
            <input class="form-control" type="date" id="fecha_hasta"
              name="fecha_hasta" autocomplete="false" value="" oninput="cambioHasta()"
              style="width:160px;">
          </div>`
        sec_cont.appendChild(dsec);
        var dsec2 = document.createElement('div');
        dsec2.classList.add('p-0');
        dsec2.classList.add('col-12');
        dsec2.classList.add('d-flex');
        dsec2.innerHTML = `<div class="col-12 p-0 mt-3">
            <div class="form-check" style="max-width:130px;">
              <input class="form-check-input" type="checkbox" value="" id="justificar" name="justificar">
              <label class="form-check-label" for="justificar">
                Justificado
              </label>
            </div>
          </div>`;
        sec_cont.appendChild(dsec2);
        counter++;

        input_desde = document.getElementById('fecha_desde');
        input_hasta = document.getElementById('fecha_hasta');
        input_dias = document.getElementById('dias');

        input_desde.value = currentDate;
        input_hasta.value = currentDate;
      }

      if (sec.idSeccion==5) {
        var dsec = document.createElement('div');
        dsec.classList.add('p-0');
        dsec.classList.add('col-12');
        dsec.classList.add('d-flex');
        if (counter > 0) dsec.classList.add('mt-3');
        dsec.innerHTML = `<div><label for="hora_desde">Hora desde</label>
            <input class="form-control" type="time" id="hora_desde"
              name="hora_desde" autocomplete="false" value=""
              style="width:100px;">
          </div>
          <div class="p-0 ml-3">
            <label for="hora_hasta">Hora hasta</label>
            <input class="form-control" type="time" id="hora_hasta"
              name="hora_hasta" autocomplete="false" value=""
              style="width:100px;">
          </div>`;
        sec_cont.appendChild(dsec);
        counter++;

        hora_desde = document.getElementById('hora_desde');
        hora_hasta = document.getElementById('hora_hasta');
        hora_desde.value = currentTime;
        hora_hasta.value = currentTime;
      }

      if (sec.idSeccion==6) {
        var dsec = document.createElement('div');
        dsec.classList.add('p-0');
        dsec.classList.add('col-12');
        dsec.classList.add('row');
        dsec.classList.add('m-0');
        if (counter > 0) dsec.classList.add('mt-3');
        var txt = `<div class="col-9 pl-0">
            <label for="dom_calle">Calle</label>
            <input class="form-control" type="text" id="dom_calle"
              name="dom_calle" autocomplete="false" value="` + agente.dom_calle + `">
          </div>
          <div class="col-3 pr-0">
            <label for="dom_nro_puerta">Número</label>
            <input class="form-control" type="text" id="dom_nro_puerta"
              name="dom_nro_puerta" autocomplete="false" value="` + agente.dom_nro_puerta + `">
          </div>
          <div class="col-3 pl-0 mt-3">
            <label for="dom_piso">Piso</label>
            <input class="form-control" type="text" id="dom_piso"
              name="dom_piso" autocomplete="false" value="` + agente.dom_piso + `">
          </div>
          <div class="col-3 mt-3">
            <label for="dom_departamento">Departamento</label>
            <input class="form-control" type="text" id="dom_departamento"
              name="dom_departamento" autocomplete="false" value="` + agente.dom_departamento + `">
          </div>
          <div class="col-6 pr-0 mt-3">
            <label for="dom_localidad">Localidad</label>
            <input class="form-control" type="text" id="dom_localidad"
              name="dom_localidad" autocomplete="false" value="` + agente.dom_localidad + `">
          </div>
          <div class="col-9 pl-0 mt-3">
            <label for="dom_entre_calle1">Entre calle 1</label>
            <input class="form-control" type="text" id="dom_entre_calle1"
              name="dom_entre_calle1" autocomplete="false" value="` + agente.dom_entre_calle1 + `">
          </div>
          <div class="col-3 pr-0 mt-3">
            <label for="dom_entre_calle2">Entre calle 2</label>
            <input class="form-control" type="text" id="dom_entre_calle2"
              name="dom_entre_calle2" autocomplete="false" value="` + agente.dom_entre_calle2 + `">
          </div>
          <div class="col-12 pl-0 pr-0 mt-3">
            <label for="dom_des_provincia">Provincia</label>
            <input class="form-control" type="text" id="dom_des_provincia"
              name="dom_des_provincia" autocomplete="false" value="` + agente.dom_des_provincia + `">
          </div>
          <div class="col-12 pl-0 pr-0 mt-3">
            <label for="dom_observaciones">Observaciones domicilio</label>
            <input class="form-control" type="text" id="dom_observaciones"
              name="dom_observaciones" autocomplete="false" value="">
          </div>
          `;
        dsec.innerHTML = txt;
        sec_cont.appendChild(dsec);
        counter++;
      }

      if (sec.idSeccion==7) {
        var dsec = document.createElement('div');
        dsec.classList.add('p-0');
        dsec.classList.add('col-12');
        dsec.classList.add('d-flex');
        if (counter > 0) dsec.classList.add('mt-3');
        var txt = `<div class="col-12 p-0"><label for="familiar">Familiar</label>
          <select name="familiar" id="familiar" class="form-control">`;
        familiares.forEach(fam => {
          txt += `<option value="` + fam.fam_nro_doc + `">` + fam.fam_parentesco + ' - ' + fam.fam_nombre + `</option>`;
        });
        txt += `</select></div>`;
        dsec.innerHTML = txt;
        sec_cont.appendChild(dsec);
        counter++;
      }

      if (sec.idSeccion==8) {
        //if (fperiodos.length==0) return;

        var dsec = document.createElement('div');
        dsec.classList.add('p-0');
        dsec.classList.add('col-12');
        dsec.classList.add('d-flex');
        if (counter > 0) dsec.classList.add('mt-4');
        dsec.innerHTML = `<div class="col-12 mb-3" id="text_periodo"
          style="background:lightgray;padding:.25rem 1rem;border-radius:.25rem;"></div>`;
        sec_cont.appendChild(dsec);
        
        var dsec2 = document.createElement('div');
        dsec2.classList.add('p-0');
        dsec2.classList.add('col-12');
        dsec2.classList.add('d-flex');
        dsec2.innerHTML = `<div>
            <label for="fecha_desde">Fecha desde</label>
            <input class="form-control" type="date" id="fecha_desde"
              name="fecha_desde" autocomplete="false" value="" oninput="cambioDesde()"
              style="width:160px;">
          </div>
          <div class="p-0 ml-3">
            <label for="dias">Dias</label>
            <input class="form-control" type="number" id="dias" min="1" max="365"
              name="dias" autocomplete="false" value="1" oninput="cambioDias()"
              style="max-width:130px;">
          </div>
          <div class="p-0 ml-3">
            <label for="fecha_hasta">Fecha hasta</label>
            <input class="form-control" type="date" id="fecha_hasta"
              name="fecha_hasta" autocomplete="false" value="" oninput="cambioHasta()"
              style="width:160px;">
          </div>`;
        console.log(dsec2);
        sec_cont.appendChild(dsec2);
        counter++;

        input_desde = document.getElementById('fecha_desde');
        input_hasta = document.getElementById('fecha_hasta');
        input_dias = document.getElementById('dias');
        input_desde.value = currentDate;
        input_hasta.value = currentDate;

        periodoChanged()
      }
    });

    if (counter > 0) {
      sec_cont.classList.add('mb-3');
    } else {
      sec_cont.classList.remove('mb-3');
    }

  }

  function periodoChanged() {
    var sel = document.getElementById('periodo').value;
    var texto = document.getElementById('text_periodo');
    var per = periodos.find(s => s.P33W69 == sel);
    console.log(per, sel)
    texto.innerHTML = `Tiene acreditado los siguientes días de vacaciones: 
      <span style="font-weight:500" class="ml-2">del año ` + sel + ` - ` + per.P33W83 + ` días</span>`;
  }

  function articuloChanged(permite_guardar=true) {

    var sel = input_articulo.value.trim();
    console.log("inputARTICULO", sel)
    
    /* if (!isNaN(sel)) {
      sel = '00'+sel;
    } */

    guardar.disabled = !permite_guardar;
    error.style.display = 'none';

    crearSecciones(sel);

    if (input_dias) {
      input_dias.removeAttribute("max");
    }      

    maximo = 730; // Valor por defecto (es el maximo existente en la novp15)


    // OMITIMOS LOS TOPES!!!
    return;

    // Verificamos los topes del articulo seleccionado
    if (topes.hasOwnProperty(sel)) {
      console.log("TOPES", topes[sel])

      topes[sel].forEach(top => {
        // Si hay un tope TO (total) cambiamos el maximo
        if (top.tipo == 'TO') {
          maximo = top.valor;
        }

        // Si hay un tope AN (anual) y es menor al maximo actual, cambiamos el maximo
        if (top.tipo == 'AN') {
          if (top.valor < maximo) {
            maximo = top.valor
          }
        }

        // Si hay un tope ME (mensual) y es menor al maximo actual, cambiamos el maximo
        if (top.tipo == 'ME') {
          if (top.valor < maximo) {
            maximo = top.valor
          }
        }

        // Si hay un tope MA (maximo) directamente seteamos ese valor
        if (top.tipo == 'MA') {
          maximo = top.valor;
        }

        tipo_dias = top.dias;
      });

    } 

    console.log("MAX: " + maximo + " - DIAS: " + tipo_dias)
    actualizarMaximos()

  }

  async function guardarCambios(continuar = false) {

    // Si ya hicimos la verificacion guardamos directamente
    if (confirmado) {
      confirmarGuardado(continuar)
      return;
    }

    container.classList.remove('bg-danger');
    container.classList.add('d-none');

    if (input_desde && input_desde.value=='') {
      container.classList.add('bg-danger');
      container.classList.remove('d-none');
      error2.classList.add('text-white');
      error2.textContent = "La fecha desde no puede estar vacía";
      confirmado = false;
      return;
    }

    if (input_hasta && input_hasta.value=='') {
      container.classList.add('bg-danger');
      container.classList.remove('d-none');
      error2.classList.add('text-white');
      error2.textContent = "La fecha hasta no puede estar vacía";
      confirmado = false;
      return;
    }

    // Llamamos a la api para verificar si se puede guardar
    const params = new URLSearchParams({
        seccion: 'rrhh',
        novedad: '0',
        agente: agente.A01A01,
        articulo: input_articulo.value.trim(),
        desde: input_desde ? input_desde.value.replaceAll('-', '') : '0',
        hasta: input_hasta ? input_hasta.value.replaceAll('-', '') : '0',
        dependencia: document.getElementById('dependencia').value
    });

    var url = `/novedades/api/verificar?${params.toString()}`;
      
     console.log("URL", url);
    //console.log(url); return;
    await fetch(url)
        .then(response => response.json())
        .then(response => procesarGuardado(response, continuar))
        .catch(err => console.error(err));
  }

  function procesarGuardado(response, continuar=false) {

    console.log("RESPUESTA", response)

    if (response.error) {
      console.log("ERROR", response.error)
      container.classList.add('bg-danger');
      container.classList.remove('d-none');
      error2.classList.add('text-white');
      error2.textContent = response.error;
      confirmado = false;
    }

    if (response.warning) {
      console.log("ERROR", response.warning)
      container.classList.add('bg-warning');
      container.classList.remove('d-none');
      error2.textContent = response.warning;
      //guardar.textContent = 'Confirmar'
      confirmado = true; 
    }

    guardar.disabled = false;

    if (response.message) {
      console.log("OK");
      confirmado = true;
      //return;
      confirmarGuardado(continuar);
    }
  }

  function confirmarGuardado(continuar = false) {
    guardar.disabled = true;
    guardar.textContent = 'Guardando...';
    document.getElementById('agente_actual').value = '';


    console.log(document.getElementById('agente_actual').value)

    document.getElementById('myForm').submit();
  }


  $(document).ready(function(e) {

    document.getElementById('articulo').selectedIndex = 0;

    if (agente_actual) {
      console.log(agente_actual);
      cargarDatosAgente(agente_actual);      
      articuloChanged(true)
      cambiarConfirmado()
    }

    // precargarAdjuntos([], true, 'xxx');
  });


</script>

