@extends('conceptos.layouts.app')

@section('contenido')
<div class="page-h">
    <div>
        <a href="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $cabecera['codigo'] . '/ver') }}" class="btn ghost sm" style="margin-left:-12px"><svg class="i"><use xlink:href="#i-back"></use></svg>Volver</a>
        <h1 style="margin-top:6px">Copiar {{ $cof == 'X' ? 'auxiliar' : 'concepto' }} {{ (int) $cabecera['codigo'] }}</h1>
        <p>Se copian la definición, los atributos, la evaluación automática y la forma de cálculo de <b>{{ Cc::e($cabecera['descripcion']) }}</b>.</p>
    </div>
</div>
<form class="form-stack" method="post" action="{{ Cc::url(Cc::segmento($cof) . '/' . (int) $cabecera['codigo'] . '/copiar') }}" style="max-width:760px" novalidate>
    @csrf
    <div class="card card-b">
        <div class="grid-form">
            <div class="field @if(isset($errores['codigo'])) invalid @endif">
                <label for="codigo">Código nuevo <span class="req">*</span></label>
                <input class="input mono" type="text" inputmode="numeric" id="codigo" name="codigo" value="{{ Cc::e($valores['codigo']) }}" maxlength="3" required>
                @if(isset($errores['codigo']))<span class="err">{{ Cc::e($errores['codigo']) }}</span>@else<span class="help">Le sugerimos el primero libre.</span>@endif
            </div>
            <div class="field @if(isset($errores['descripcion'])) invalid @endif">
                <label for="descripcion">Descripción <span class="req">*</span></label>
                <input class="input cc-mayus" type="text" id="descripcion" name="descripcion" value="{{ Cc::e($valores['descripcion']) }}" maxlength="20" required>
                @if(isset($errores['descripcion']))<span class="err">{{ Cc::e($errores['descripcion']) }}</span>@endif
            </div>
        </div>
    </div>
    <div class="savebar" style="bottom:0">
        <span class="grow">Los operadores que apuntan al original no se copian.</span>
        <button class="btn primary" type="submit"><svg class="i"><use xlink:href="#i-copy"></use></svg>Copiar</button>
    </div>
</form>
@endsection
