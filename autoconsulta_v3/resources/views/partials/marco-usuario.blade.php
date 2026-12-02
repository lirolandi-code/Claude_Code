<div class="row custom-container pb-2">
    <div class="col-auto">
      <div width="10%">
        <img src="https://miportal.segemar.gob.ar//Consulta_datos_generales/design/image/default_avatar_male.png" class="img-rounded" alt="" height="80">
      </div>
    </div>
    <div class="col mt-1">
        <h5 class="media-heading"><strong class="text-primary">{{$agente->nombre}}</strong></h5>
        <div class="row">
          <label class="col-6">Legajo: <strong>{{$agente->legajo}}</strong> </label>
          <label class="col-6">CUIT: <strong>{{$agente->cuit}}</strong> </label>
          <label class="col-6">{{$agente->tipo_doc}}: <strong>{{$agente->nro_doc}}</strong> </label>
          <label class="col-6">Ingreso: <strong>{{$agente->fecha_ingreso}}</strong> </label>
        </div>
    </div>
  </div>