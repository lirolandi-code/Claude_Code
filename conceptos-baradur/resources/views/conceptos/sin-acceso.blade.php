<!DOCTYPE html>
<html lang="es" @if($tema) data-theme="{{ Cc::e($tema) }}" @endif>
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Conceptos de cálculo</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Manrope:wght@600;700;800&family=Public+Sans:wght@400;500;600;700&family=IBM+Plex+Mono:wght@400;500&display=swap">
    <link rel="stylesheet" href="{{ asset('assets/conceptos/css/newrol.css') }}">
    <link rel="stylesheet" href="{{ asset('assets/conceptos/css/conceptos.css') }}">
</head>
<body>
@include('conceptos.partials.iconos')

<section class="login">
    <div class="login-art">
        <span class="nav-brand"><span class="logo">E</span><span><b>EQUIPE</b><small>RECURSOS HUMANOS</small></span></span>
        <h1>Conceptos de cálculo de la liquidación</h1>
        <p>Defina los conceptos y auxiliares, su forma de cálculo y los operadores que usa el liquidador.</p>
    </div>

    <div class="login-form">
        <div class="cc-acceso">
            @if($cerrada)
            <h2>Sesión cerrada</h2>
            <p class="muted">Para volver a entrar, use el menú de Equipe.</p>
            @else
            <h2>Ingrese desde Equipe</h2>
            <p class="muted">Este administrador se abre desde el menú del sistema Equipe, que envía su usuario. No tiene un ingreso propio.</p>
            @if($error)
            <div class="flash danger" role="alert">
                <svg class="i"><use xlink:href="#i-alert"></use></svg>
                <span>{{ Cc::e($error) }}</span>
            </div>
            @endif
            @endif
        </div>
    </div>
</section>
</body>
</html>
