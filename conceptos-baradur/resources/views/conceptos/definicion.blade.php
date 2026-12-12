@extends('conceptos.layouts.app')

@section('contenido')
@include('conceptos.partials.cabecera')

<form class="form-stack" method="post" action="{{ Cc::url(Cc::segmento($cof) . '/' . ($nuevo ? 'nuevo' : (int) $cabecera['codigo'])) }}" novalidate>
    @csrf
    <div class="card card-b">
        <div class="grid-form">
            <div class="field @if(isset($errores['codigo'])) invalid @endif">
                <label for="codigo">Código <span class="req">*</span></label>
                @if($nuevo)
                <input class="input mono" type="text" inputmode="numeric" id="codigo" name="codigo" value="{{ Cc::e($valores['codigo']) }}" maxlength="3" required>
                @if(isset($errores['codigo']))<span class="err">{{ Cc::e($errores['codigo']) }}</span>@else<span class="help">De 1 a 999. Le sugerimos el primero libre.</span>@endif
                @else
                <input class="input mono" type="text" id="codigo" value="{{ Cc::e(Cc::ceros($valores['codigo'], 3)) }}" readonly>
                @endif
            </div>
            <div class="field @if(isset($errores['descripcion'])) invalid @endif">
                <label for="descripcion">Descripción <span class="req">*</span></label>
                <input class="input cc-mayus" type="text" id="descripcion" name="descripcion" value="{{ Cc::e($valores['descripcion']) }}" maxlength="20" required>
                @if(isset($errores['descripcion']))<span class="err">{{ Cc::e($errores['descripcion']) }}</span>@else<span class="help">Hasta 20 caracteres.</span>@endif
            </div>

            @if($cof == 'C')
            <div class="field @if(isset($errores['tipo'])) invalid @endif">
                <label for="tipo">Tipo de concepto <span class="req">*</span></label>
                <select class="select" id="tipo" name="tipo">
                    @foreach($tipos as $cod => $t)
                    <option value="{{ Cc::e($cod) }}" @if($valores['tipo'] == $cod) selected @endif>{{ Cc::e($t['nombre']) }} ({{ Cc::e($t['sigla']) }})</option>
                    @endforeach
                </select>
                @if(isset($errores['tipo']))<span class="err">{{ Cc::e($errores['tipo']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['asignacion'])) invalid @endif">
                <label for="asignacion">Tipo de asignación <span class="req">*</span></label>
                <select class="select" id="asignacion" name="asignacion">
                    @foreach($asignaciones as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores['asignacion'] == $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['asignacion']))<span class="err">{{ Cc::e($errores['asignacion']) }}</span>@else<span class="help">Los fijos entran en todas las liquidaciones; los automáticos, solo si se cumple su condición.</span>@endif
            </div>
            <div class="field @if(isset($errores['permanencia'])) invalid @endif">
                <label for="permanencia">Permanencia</label>
                <select class="select" id="permanencia" name="permanencia">
                    @foreach($permanencias as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores['permanencia'] == $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['permanencia']))<span class="err">{{ Cc::e($errores['permanencia']) }}</span>@else<span class="help">Cuánto duran las novedades del concepto al cerrar la liquidación.</span>@endif
            </div>
            <div class="field @if(isset($errores['impresion'])) invalid @endif">
                <label for="impresion">Modo de impresión <span class="req">*</span></label>
                <select class="select" id="impresion" name="impresion">
                    @foreach($impresiones as $cod => $nombre)
                    <option value="{{ Cc::e($cod) }}" @if($valores['impresion'] == $cod) selected @endif>{{ Cc::e($nombre) }}</option>
                    @endforeach
                </select>
                @if(isset($errores['impresion']))<span class="err">{{ Cc::e($errores['impresion']) }}</span>@endif
            </div>
            <div class="field @if(isset($errores['historia'])) invalid @endif">
                <label for="historia">Períodos retroactivos</label>
                <select class="select" id="historia" name="historia">
                    @for($h = 0; $h <= $maxHistoria; $h++)
                    <option value="{{ $h }}" @if((int) $valores['historia'] == $h) selected @endif>{{ Cc::ceros($h, 2) }}</option>
                    @endfor
                </select>
                @if(isset($errores['historia']))<span class="err">{{ Cc::e($errores['historia']) }}</span>@else<span class="help">Meses de historia que se guardan al cerrar (00 a {{ $maxHistoria }}).</span>@endif
            </div>
            <div class="field">
                <span class="cc-label">Participa en</span>
                <label class="check"><input type="checkbox" name="aguinaldo" value="S" @if($valores['aguinaldo'] == 'S') checked @endif> Aguinaldo <small class="muted">· también define los topes de aportes</small></label>
                <label class="check"><input type="checkbox" name="ganancias" value="S" @if($valores['ganancias'] == 'S') checked @endif> Impuesto a las Ganancias</label>
            </div>
            @endif
        </div>
    </div>

    @if($puedeEditar)
    <div class="savebar" style="bottom:0">
        <span class="grow">Los campos con * son obligatorios.@if($cof == 'C') Al confirmar sigue la {{ $valores['asignacion'] == 'A' ? 'evaluación automática' : 'forma de cálculo' }}.@endif</span>
        <a class="btn" href="{{ Cc::url($cof == 'X' ? '?tipo=X' : '') }}">Volver</a>
        <button class="btn primary" type="submit"><svg class="i"><use xlink:href="#i-check"></use></svg>Confirmar</button>
    </div>
    @endif
</form>
@endsection
