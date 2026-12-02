<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ingresar · Tablero de nómina</title>
    <link rel="shortcut icon" href="{{ asset('assets/favicon.ico') }}" type="image/x-icon">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Manrope:wght@600;700;800&family=Public+Sans:wght@400;500;600;700&family=IBM+Plex+Mono:wght@400;500&display=swap">
    <link href="{{ asset('assets/css/tablero-nr.css') }}?version={{date('dmYhis')}}" rel="stylesheet">
    <script>
        try { var nrM = /[?&]tema=(light|dark)(&|$)/.exec(location.search); var nrT = nrM ? nrM[1] : localStorage.getItem('nr_tema'); if (nrM) { localStorage.setItem('nr_tema', nrT); } if (nrT) { document.documentElement.setAttribute('data-theme', nrT); } } catch (e) {}
    </script>
</head>
<body>
@include('common.nr-iconos')

<section class="login">
    <div class="login-art">
        <span class="nav-brand"><span class="logo">N</span><span><b>NEWROL</b><small>TABLERO DE NÓMINA</small></span></span>
        <h1>La nómina de su área, en un solo tablero</h1>
        <p>Estructura organizativa, presencialidad, indicadores y listado de agentes, con descarga a Excel.</p>
        <div class="mods"><span>Estructura</span><span>Presencialidad</span><span>Tipo de planta</span><span>Nivel de estudios</span><span>Edad y antigüedad</span><span>Remuneraciones</span></div>
        <div class="foot"><span>Tablero de Control SV</span></div>
    </div>

    <div class="login-form">
        {{-- Mismo formulario de antes: route('confirm_login'), campos username y password --}}
        <form action="{{ route('confirm_login') }}" method="post">
            @csrf
            <div class="org" style="border:0;padding:0"><img src="{{ asset('assets/logonewrol.png') }}" alt="NEWROL" style="max-height:36px;max-width:100%" onerror="this.style.display='none'"></div>

            <div>
                <h2>Ingresar</h2>
                <p class="muted" style="margin:6px 0 0">Use el usuario y la clave del tablero.</p>
            </div>

            @if ( $error )
            <div class="flash danger" role="alert">
                <svg class="i"><use xlink:href="#i-alert"></use></svg>
                <span>{{ htmlspecialchars($error, ENT_QUOTES, 'ISO-8859-1') }}</span>
            </div>
            @endif

            <div class="field">
                <label for="username">Usuario</label>
                <div class="input-icon"><svg class="i"><use xlink:href="#i-user"></use></svg>
                    <input class="input" type="text" id="username" name="username" autocomplete="username" required autofocus>
                </div>
            </div>
            <div class="field">
                <label for="password">Clave</label>
                <div class="input-icon"><svg class="i"><use xlink:href="#i-lock"></use></svg>
                    <input class="input" type="password" id="password" name="password" autocomplete="current-password" required>
                </div>
            </div>
            <button class="nbtn primary block" type="submit" style="height:44px">Ingresar</button>
        </form>
    </div>
</section>
</body>
</html>
