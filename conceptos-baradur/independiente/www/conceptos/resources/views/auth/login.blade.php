<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ingresar · Conceptos de cálculo</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Manrope:wght@600;700;800&family=Public+Sans:wght@400;500;600;700&family=IBM+Plex+Mono:wght@400;500&display=swap">
    <link rel="stylesheet" href="{{ asset('assets/conceptos/css/newrol.css') }}">
    <link rel="stylesheet" href="{{ asset('assets/conceptos/css/conceptos.css') }}">
    <script>
        try { var ccT = localStorage.getItem('cc_tema'); if (ccT) { document.documentElement.setAttribute('data-theme', ccT); } } catch (e) {}
    </script>
</head>
<body>
@include('conceptos.partials.iconos')

<section class="login">
    <div class="login-art">
        <span class="nav-brand"><span class="logo">E</span><span><b>EQUIPE</b><small>RECURSOS HUMANOS</small></span></span>
        <h1>Conceptos de cálculo de la liquidación</h1>
        <p>Defina los conceptos y auxiliares, su forma de cálculo y los operadores que usa el liquidador.</p>
        <div class="mods"><span>Conceptos</span><span>Auxiliares</span><span>Forma de cálculo</span><span>Evaluación automática</span><span>Operadores</span></div>
    </div>

    <div class="login-form">
        <form method="post" action="{{ route('confirm_login') }}">
            @csrf
            <div>
                <h2>Ingresar</h2>
                <p class="muted" style="margin:6px 0 0">Use el mismo usuario y contraseña que en la Autoconsulta.</p>
            </div>

            @if (isset($error) && $error)
            <div class="flash danger" role="alert">
                <svg class="i"><use xlink:href="#i-alert"></use></svg>
                <span>{{ Cc::e($error) }}</span>
            </div>
            @endif
            @if (isset($message) && $message)
            <div class="flash ok" role="status">
                <svg class="i"><use xlink:href="#i-check"></use></svg>
                <span>{{ Cc::e($message) }}</span>
            </div>
            @endif

            <div class="field">
                <label for="username">Usuario</label>
                <input class="input" type="text" id="username" name="username" autocomplete="username" required autofocus>
            </div>
            <div class="field">
                <label for="password">Contraseña</label>
                <input class="input" type="password" id="password" name="password" autocomplete="current-password" required>
            </div>
            <button class="btn primary" type="submit" style="height:44px;width:100%;justify-content:center">Ingresar</button>
        </form>
    </div>
</section>
</body>
</html>
