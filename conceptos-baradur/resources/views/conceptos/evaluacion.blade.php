@extends('conceptos.layouts.app')

@section('contenido')
@include('conceptos.partials.cabecera')

@if(!$valores['automatico'])
<div class="callout" style="margin-bottom:18px">
    <svg class="i"><use xlink:href="#i-info"></use></svg>
    <div>Este concepto no es de asignación automática, así que la condición no se usa al liquidar. Para que se aplique, cambie el tipo de asignación en la pestaña Definición.</div>
</div>
@endif

<form class="form-stack" method="post" action="{{ Cc::url('concepto/' . (int) $cabecera['codigo'] . '/evaluacion') }}" style="max-width:860px" novalidate>
    @csrf
    <div class="card card-b">
        <div class="section-title"><span class="n">?</span><h3>Condición de ejecución</h3></div>
        <p class="muted" style="margin:-6px 0 16px">El concepto entra en la liquidación del legajo solo si el campo cumple la condición.</p>
        <div class="grid-form">
            <div class="field @if(isset($errores['estructura'])) invalid @endif">
                <label for="estructura">Estructura</label>
                <select class="select" id="estructura" name="estructura" data-campos="campo">
                    <option value="">Elija una estructura…</option>
                    @foreach($estructuras as $e)
                    <option value="{{ Cc::e($e['codigo']) }}" @if($valores['estructura'] == $e['codigo']) selected @endif>{{ Cc::e($e['codigo']) }} · {{ Cc::e($e['nombre']) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['estructura']))<span class="err">{{ Cc::e($errores['estructura']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['campo'])) invalid @endif">
                <label for="campo">Según campo</label>
                <select class="select" id="campo" name="campo">
                    @include('conceptos.parciales.campos', array('campos' => $campos, 'actual' => $valores['campo']))
                </select>
                @if(isset($errores['campo']))<span class="err">{{ Cc::e($errores['campo']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['condicion'])) invalid @endif">
                <label for="condicion">Condición</label>
                <select class="select" id="condicion" name="condicion">
                    <option value="">—</option>
                    @foreach($condiciones as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores['condicion'] == $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['condicion']))<span class="err">{{ Cc::e($errores['condicion']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['valor'])) invalid @endif">
                <label for="valor">Contra el valor</label>
                <input class="input mono" type="text" id="valor" name="valor" value="{{ Cc::e($valores['valor']) }}" maxlength="15" @if(count($items)) list="itemsCampo" @endif>
                @if(count($items))
                <datalist id="itemsCampo">
                    @foreach($items as $it)
                    <option value="{{ Cc::e($it['mostrar']) }}">{{ Cc::e($it['nombre']) }}</option>
                    @endforeach
                </datalist>
                @endif
                @if(isset($errores['valor']))<span class="err">{{ Cc::e($errores['valor']) }}</span>@else<span class="help">Sin comillas.@if($tablaCampo !== '') El campo usa la tabla {{ Cc::e($tablaCampo) }}: puede elegir uno de sus ítems.@endif</span>@endif
            </div>
        </div>
    </div>

    @if($puedeEditar)
    <div class="savebar" style="bottom:0">
        <span class="grow">Deje todo vacío si el concepto no es automático.</span>
        <button class="btn primary" type="submit"><svg class="i"><use xlink:href="#i-check"></use></svg>Confirmar</button>
    </div>
    @endif
</form>
@endsection
