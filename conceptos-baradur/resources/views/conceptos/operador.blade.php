@extends('conceptos.layouts.app')

@section('contenido')
<div class="page-h">
    <div>
        <a href="{{ $volver !== '' ? Cc::url($volver) : Cc::url('operadores') }}" class="btn ghost sm" style="margin-left:-12px"><svg class="i"><use xlink:href="#i-back"></use></svg>{{ $volver !== '' ? 'Volver a la fórmula' : 'Operadores' }}</a>
        <h1 style="margin-top:6px">{{ $nuevo ? 'Nuevo operador' : Cc::e($nombreActual) }}</h1>
        <p>Un operador le pone nombre a un dato para usarlo en las fórmulas: un campo del legajo, un valor de tabla, un período retroactivo, un concepto o un auxiliar.</p>
    </div>
</div>

<form class="form-stack" method="post" action="{{ Cc::e(Cc::url('operadores/' . ($nuevo ? 'nuevo' : 'editar' . Cc::query(array('n' => $nombreActual))))) }}" style="max-width:900px" id="formOperador" novalidate>
    @csrf
    <input type="hidden" name="volver" value="{{ Cc::e($volver) }}">
    <div class="card card-b">
        <div class="grid-form">
            <div class="field @if(isset($errores['nombre'])) invalid @endif">
                <label for="nombre">Nombre <span class="req">*</span></label>
                <input class="input mono cc-mayus" type="text" id="nombre" name="nombre" value="{{ Cc::e($valores['nombre']) }}" maxlength="17" required>
                @if(isset($errores['nombre']))<span class="err">{{ Cc::e($errores['nombre']) }}</span>@else<span class="help">Hasta 17 caracteres. Es lo que se escribe en las fórmulas.</span>@endif
            </div>
            <div class="field @if(isset($errores['tipo'])) invalid @endif">
                <label for="tipo">Tipo de operador <span class="req">*</span></label>
                <select class="select" id="tipo" name="tipo" data-grupos>
                    @foreach($tipos as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores['tipo'] == $cod) selected @endif>{{ Cc::e($cod) }} · {{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['tipo']))<span class="err">{{ Cc::e($errores['tipo']) }}</span>@endif
            </div>
        </div>
    </div>

    {{-- Tipo 2: tabla y opción --}}
    <div class="card card-b" data-grupo="2">
        <div class="section-title"><span class="n">2</span><h3>Valores de tabla</h3></div>
        <div class="grid-form">
            <div class="field @if(isset($errores['tabla'])) invalid @endif">
                <label for="tabla">Código de tabla</label>
                <input class="input mono cc-mayus" type="text" id="tabla" name="tabla" value="{{ Cc::e($valores['tabla']) }}" maxlength="3" list="ccTablas" autocomplete="off">
                <datalist id="ccTablas">
                    @foreach($tablas as $t)
                    <option value="{{ Cc::e($t['codigo']) }}">{{ Cc::e($t['nombre']) }}</option>
                    @endforeach
                </datalist>
                @if(isset($errores['tabla']))<span class="err">{{ Cc::e($errores['tabla']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['opcion'])) invalid @endif">
                <label for="opcion">Opciones para establecer el valor del ítem</label>
                <select class="select" id="opcion" name="opcion" data-subgrupos>
                    @foreach($opcionesTabla as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores['opcion'] == $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['opcion']))<span class="err">{{ Cc::e($errores['opcion']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['auxiliar']) && $valores['tipo'] == '2') invalid @endif" data-subgrupo="1">
                <label for="auxiliar">Por código de auxiliar</label>
                <input class="input mono" type="text" inputmode="numeric" id="auxiliar" name="auxiliar" value="{{ Cc::e($valores['auxiliar']) }}" maxlength="3">
                @if(isset($errores['auxiliar']) && $valores['tipo'] == '2')<span class="err">{{ Cc::e($errores['auxiliar']) }}</span>@else<span class="help">El ítem es el resultado de ese auxiliar.</span>@endif
            </div>
            <div class="field @if(isset($errores['constante'])) invalid @endif" data-subgrupo="2">
                <label for="constante">Por constante</label>
                <div style="display:flex;gap:8px">
                    <input class="input mono" type="text" id="constante" name="constante" value="{{ Cc::e($valores['constante']) }}" maxlength="20">
                    <select class="select" name="comillas" style="width:auto" aria-label="Tipo de constante">
                        <option value='"' @if($valores['comillas'] != "'") selected @endif>Alfanumérica "…"</option>
                        <option value="'" @if($valores['comillas'] == "'") selected @endif>Numérica '…'</option>
                    </select>
                </div>
                @if(isset($errores['constante']))<span class="err">{{ Cc::e($errores['constante']) }}</span>@endif
            </div>
            <div class="field full" data-subgrupo="4">
                <span class="cc-label">Por importe del concepto</span>
                <p class="muted" style="margin:0">El ítem es el importe calculado hasta ese momento en el concepto (o el valor del auxiliar). Antes de devolver el valor de la tabla, ese cálculo se pone en cero. Se usa, por ejemplo, con *MMAA RETRO / '10000'.</p>
            </div>
        </div>
    </div>

    {{-- Tipo 1 y tipo 2 opción 3: estructura y campo --}}
    <div class="card card-b" data-grupo="1 2" data-subgrupo-de="2:3">
        <div class="section-title"><span class="n">1</span><h3>Campo del legajo</h3></div>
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
                <label for="campo">Campo</label>
                <select class="select" id="campo" name="campo">
                    @include('conceptos.parciales.campos', array('campos' => $campos, 'actual' => $valores['campo']))
                </select>
                @if(isset($errores['campo']))<span class="err">{{ Cc::e($errores['campo']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['parteFecha'])) invalid @endif" data-grupo="1" data-solo-fecha>
                <label for="parteFecha">Formato para la fecha recuperada</label>
                <select class="select" id="parteFecha" name="parteFecha">
                    @foreach($partesFecha as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if((string) $valores['parteFecha'] === (string) $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['parteFecha']))<span class="err">{{ Cc::e($errores['parteFecha']) }}</span>@else<span class="help">Solo para campos de tipo fecha.</span>@endif
            </div>
            <div class="field" data-grupo="1">
                <label for="marca">Toma tabla o primario</label>
                <select class="select" id="marca" name="marca">
                    @foreach($marcas as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores['marca'] == $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                <span class="help">*SI y *PR, para campos que son un código.</span>
            </div>
        </div>
    </div>

    {{-- Tipo 3: período retroactivo --}}
    <div class="card card-b" data-grupo="3">
        <div class="section-title"><span class="n">3</span><h3>Período retroactivo</h3></div>
        <div class="grid-3">
            <div class="field @if(isset($errores['concepto']) && $valores['tipo'] == '3') invalid @endif">
                <label for="concepto">Código de concepto</label>
                <input class="input mono" type="text" inputmode="numeric" id="concepto" name="concepto" value="{{ Cc::e($valores['concepto']) }}" maxlength="3">
                @if(isset($errores['concepto']) && $valores['tipo'] == '3')<span class="err">{{ Cc::e($errores['concepto']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['tipoValor']) && $valores['tipo'] == '3') invalid @endif">
                <label for="tipoValor">Tipo de valor</label>
                <select class="select" id="tipoValor" name="tipoValor">
                    @foreach($tiposValorRetro as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores['tipoValor'] == $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
            </div>
            <div class="field @if(isset($errores['periodo'])) invalid @endif">
                <label for="periodo">Período</label>
                <select class="select" id="periodo" name="periodo">
                    @for($p = 1; $p <= $maxHistoria; $p++)
                    <option value="{{ $p }}" @if((int) $valores['periodo'] == $p) selected @endif>{{ Cc::ceros($p, 2) }}</option>
                    @endfor
                </select>
                @if(isset($errores['periodo']))<span class="err">{{ Cc::e($errores['periodo']) }}</span>@else<span class="help">Meses hacia atrás.</span>@endif
            </div>
            <div class="field">
                <label for="quincena">Quincena</label>
                <select class="select" id="quincena" name="quincena">
                    @foreach($quincenas as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if((string) $valores['quincena'] === (string) $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
            </div>
            <div class="field">
                <span class="cc-label">Valores acumulados</span>
                <label class="check"><input type="checkbox" name="acumulados" value="S" @if($valores['acumulados'] == 'S') checked @endif> Obtiene valores acumulados</label>
            </div>
        </div>
    </div>

    {{-- Tipo 5: concepto --}}
    <div class="card card-b" data-grupo="5">
        <div class="section-title"><span class="n">5</span><h3>Concepto calculado en la misma liquidación</h3></div>
        <div class="grid-form">
            <div class="field @if(isset($errores['concepto']) && $valores['tipo'] == '5') invalid @endif">
                <label for="concepto5">Código de concepto</label>
                <input class="input mono" type="text" inputmode="numeric" id="concepto5" name="concepto5" value="{{ Cc::e($valores['concepto5']) }}" maxlength="3">
                @if(isset($errores['concepto']) && $valores['tipo'] == '5')<span class="err">{{ Cc::e($errores['concepto']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['tipoValor']) && $valores['tipo'] == '5') invalid @endif">
                <label for="tipoValor5">Tipo de valor</label>
                <select class="select" id="tipoValor5" name="tipoValor5">
                    @foreach($tiposValorConcepto as $cod => $t)
                    <option value="{{ Cc::e($cod) }}" @if($valores['tipoValor5'] == $cod) selected @endif>{{ Cc::e($t['sigla']) }} · {{ Cc::e($t['nombre']) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['tipoValor']) && $valores['tipo'] == '5')<span class="err">{{ Cc::e($errores['tipoValor']) }}</span>@endif
            </div>
        </div>
    </div>

    {{-- Tipo 6: auxiliar --}}
    <div class="card card-b" data-grupo="6">
        <div class="section-title"><span class="n">6</span><h3>Auxiliar</h3></div>
        <div class="grid-form">
            <div class="field @if(isset($errores['auxiliar']) && $valores['tipo'] == '6') invalid @endif">
                <label for="auxiliar6">Código de auxiliar</label>
                <input class="input mono" type="text" inputmode="numeric" id="auxiliar6" name="auxiliar6" value="{{ Cc::e($valores['auxiliar6']) }}" maxlength="3">
                @if(isset($errores['auxiliar']) && $valores['tipo'] == '6')<span class="err">{{ Cc::e($errores['auxiliar']) }}</span>@else<span class="help">Los auxiliares se calculan a pedido, en el momento en que los usa la fórmula.</span>@endif
            </div>
        </div>
    </div>

    @if(isset($errores['definicion']))
    <div class="flash danger"><svg class="i"><use xlink:href="#i-alert"></use></svg><span>{{ Cc::e($errores['definicion']) }}</span></div>
    @endif

    <div class="savebar" style="bottom:0">
        <span class="grow">Se completa solo la sección del tipo elegido.</span>
        <a class="btn" href="{{ $volver !== '' ? Cc::url($volver) : Cc::url('operadores') }}">Cancelar</a>
        <button class="btn primary" type="submit"><svg class="i"><use xlink:href="#i-check"></use></svg>{{ $nuevo ? 'Crear operador' : 'Guardar cambios' }}</button>
    </div>
</form>
@endsection
