@extends('conceptos.layouts.app')

@section('contenido')
@include('conceptos.partials.cabecera')

<form class="form-stack" method="post" action="{{ Cc::url('concepto/' . (int) $cabecera['codigo'] . '/atributos') }}" novalidate>
    @csrf
    <div class="card card-b">
        <div class="section-title"><span class="n">1</span><h3>Listados específicos</h3></div>
        <div class="grid-form">
            <div class="field @if(isset($errores['sindicato'])) invalid @endif">
                <label for="sindicato">Concepto de sindicato</label>
                <select class="select" id="sindicato" name="sindicato">
                    @foreach($sindicatos as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores['sindicato'] == $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['sindicato']))<span class="err">{{ Cc::e($errores['sindicato']) }}</span>@else<span class="help">Para incluirlo o encolumnarlo en los listados de sindicatos.</span>@endif
            </div>
            <div class="field @if(isset($errores['obraSocial'])) invalid @endif">
                <label for="obraSocial">Concepto de obra social</label>
                <select class="select" id="obraSocial" name="obraSocial">
                    @foreach($obrasSociales as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores['obraSocial'] == $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['obraSocial']))<span class="err">{{ Cc::e($errores['obraSocial']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['conceptoAsociado'])) invalid @endif">
                <label for="conceptoAsociado">Concepto asociado <span class="code">CONWUN</span></label>
                <input class="input mono" type="text" inputmode="numeric" id="conceptoAsociado" name="conceptoAsociado" value="{{ Cc::e($valores['conceptoAsociado']) }}" maxlength="3">
                @if(isset($errores['conceptoAsociado']))<span class="err">{{ Cc::e($errores['conceptoAsociado']) }}</span>@else<span class="help">Uso a confirmar con el sistema actual. Déjelo vacío si no corresponde.</span>@endif
            </div>
        </div>
    </div>

    @foreach(array('imp' => 'importe', 'uni' => 'unidades') as $pre => $que)
    <div class="card card-b">
        <div class="section-title"><span class="n">{{ $pre == 'imp' ? 2 : 3 }}</span><h3>Transferencia de {{ $que }} a la base de datos</h3></div>
        <p class="muted" style="margin:-6px 0 16px">Al cerrar la liquidación, {{ $pre == 'imp' ? 'el importe' : 'las unidades' }} del concepto se {{ $pre == 'imp' ? 'suma, resta o copia' : 'suman, restan o copian' }} en un campo numérico del legajo. Deje todo vacío si no transfiere.</p>
        <div class="grid-3">
            <div class="field @if(isset($errores[$pre . 'Estructura'])) invalid @endif">
                <label for="{{ $pre }}Estructura">Estructura</label>
                <select class="select" id="{{ $pre }}Estructura" name="{{ $pre }}Estructura" data-campos="{{ $pre }}Campo">
                    <option value="">Sin transferencia</option>
                    @foreach($estructuras as $e)
                    <option value="{{ Cc::e($e['codigo']) }}" @if($valores[$pre . 'Estructura'] == $e['codigo']) selected @endif>{{ Cc::e($e['codigo']) }} · {{ Cc::e($e['nombre']) }}</option>
                    @endforeach
                </select>
                @if(isset($errores[$pre . 'Estructura']))<span class="err">{{ Cc::e($errores[$pre . 'Estructura']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores[$pre . 'Campo'])) invalid @endif">
                <label for="{{ $pre }}Campo">Campo</label>
                <select class="select" id="{{ $pre }}Campo" name="{{ $pre }}Campo">
                    @include('conceptos.parciales.campos', array('campos' => $pre == 'imp' ? $camposImp : $camposUni, 'actual' => $valores[$pre . 'Campo']))
                </select>
                @if(isset($errores[$pre . 'Campo']))<span class="err">{{ Cc::e($errores[$pre . 'Campo']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores[$pre . 'Operacion'])) invalid @endif">
                <label for="{{ $pre }}Operacion">Operación</label>
                <select class="select" id="{{ $pre }}Operacion" name="{{ $pre }}Operacion">
                    <option value="">—</option>
                    @foreach($operacionesTransf as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores[$pre . 'Operacion'] == $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                @if(isset($errores[$pre . 'Operacion']))<span class="err">{{ Cc::e($errores[$pre . 'Operacion']) }}</span>@endif
            </div>
        </div>
    </div>
    @endforeach

    @if($puedeEditar)
    <div class="savebar" style="bottom:0">
        <span class="grow">Si cambia la estructura, el campo se actualiza solo (o confirme para ver los campos).</span>
        <button class="btn primary" type="submit"><svg class="i"><use xlink:href="#i-check"></use></svg>Confirmar</button>
    </div>
    @endif
</form>
@endsection
