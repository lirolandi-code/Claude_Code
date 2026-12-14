<!DOCTYPE html>
<html lang="es" @if(Cc::tema()) data-theme="{{ Cc::e(Cc::tema()) }}" @endif>
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>{{ Cc::e($titulo) }} · Conceptos de cálculo</title>
    {{-- Tipografías: si el servidor no tiene salida a internet, se usan las fuentes del sistema. --}}
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Manrope:wght@600;700;800&family=Public+Sans:wght@400;500;600;700&family=IBM+Plex+Mono:wght@400;500&display=swap">
    <link rel="stylesheet" href="{{ asset('assets/conceptos/css/newrol.css') }}">
    <link rel="stylesheet" href="{{ asset('assets/conceptos/css/conceptos.css') }}">
    {{-- El tema que manda Equipe (?tema=) se aplica al entrar; después, el que elija el usuario. --}}
    <script>
        try {
            var nuevo = '{{ Cc::e(Cc::temaNuevo()) }}';
            if (nuevo) { localStorage.setItem('cc_tema', nuevo); }
            var t = localStorage.getItem('cc_tema');
            if (t) { document.documentElement.setAttribute('data-theme', t); }
        } catch (e) {}
    </script>
</head>
<body data-base="{{ Cc::e(Cc::url()) }}">
@include('conceptos.partials.iconos')

<div id="app" class="app">
    @include('conceptos.partials.nav')
    <div class="main">
        @include('conceptos.partials.topbar')
        <main class="content">
            @include('conceptos.partials.flash')
            @yield('contenido')
        </main>
    </div>
</div>

<script src="{{ asset('assets/conceptos/js/newrol.js') }}"></script>
<script src="{{ asset('assets/conceptos/js/conceptos.js') }}"></script>
</body>
</html>
