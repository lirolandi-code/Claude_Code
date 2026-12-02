<!DOCTYPE html>
<html>
<head>
    <title>{{ $datos['asunto'] }}</title>
</head>
<body>
    <h1>Hola,</h1>
    <p>Has recibido un nuevo mensaje:</p>
    <div style="background: #f4f4f4; padding: 15px; border-radius: 5px;">
        <p>{{ $datos['mensaje'] }}</p>
    </div>
    <p><small>Enviado por: {{ $datos['nombre_usuario'] ?? 'Un usuario' }}</small></p>
</body>
</html>