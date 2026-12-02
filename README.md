# Autoconsulta v4 · NEWROL RRHH

Sitio de autogestión del empleado (`autoconsulta_v3`, Baradur sobre PHP 5.1.6) con la imagen y la navegación nuevas de NEWROL. Incluye las vistas gerenciales y el modo claro/oscuro.

## Estructura

```
autoconsulta_v3/         →  /var/www/autoconsulta_v3/        (aplicación)
html/autoconsulta_v3/    →  /var/www/html/autoconsulta_v3/   (carpeta pública)
```

- **Nombre de la carpeta:** se mantiene `autoconsulta_v3` para que coincida con el servidor. El `index.php` público carga la aplicación con `require_once('../../autoconsulta_v3/vendor/baradur/Core.php')`.
- **Enlaces de la carpeta pública:** `archivos`, `assets`, `fondo_recibo` y `public` apuntan a las carpetas del mismo nombre en `../../autoconsulta_v3/storage/app/`.

## Configuración con credenciales

Estos archivos **no están en el repositorio**, porque tienen usuarios, claves y direcciones de servidores:

- `autoconsulta_v3/config/database.php`, `mail.php`, `app.php` y `filesystems.php`
- `autoconsulta_v3/docker-compose.yml`

En su lugar está, junto a cada uno, una copia `.ejemplo` con los valores sensibles reemplazados por `COMPLETAR`. Para instalar desde el repositorio:

1. Copie cada `.ejemplo` sin la extensión.
2. Complete los valores.

En un servidor que ya funciona, conserve sus archivos actuales.

Tampoco se suben las imágenes con firmas (fondos de recibo con `firma` en el nombre). Quedan solo en el servidor.

## Versión 4

- **Imagen nueva:** menú lateral, barra superior, pestañas y tarjetas en todas las pantallas del empleado (Datos personales, Haberes, Asistencia, Licencias, Carrera, Capacitación, Contratos, etc.) y en las vistas gerenciales.
- **Archivos nuevos:**
  - `resources/views/partials/nr-*.blade.php`;
  - `app/http/services/Vista.php`, que escapa el HTML y marca la sección activa;
  - `storage/app/assets/css/newrol.css` y `js/newrol.js`.
- **Modo claro/oscuro:** compartido con Equipe, el Tablero y los GAPs (clave `nr_tema`). Si el sitio se abre con `?tema=light|dark`, toma ese tema.

La funcionalidad no cambia: controladores, modelos, rutas, consultas y servicios externos quedan como estaban.

## Instalación

1. Haga una copia de seguridad de las dos carpetas del servidor.
2. Copie `autoconsulta_v3/` sobre `/var/www/autoconsulta_v3/` y `html/autoconsulta_v3/` sobre `/var/www/html/autoconsulta_v3/`.
3. Borre las cachés de Baradur:
   ```bash
   rm -f /var/www/autoconsulta_v3/storage/framework/views/* /var/www/autoconsulta_v3/storage/framework/classes/* /var/www/autoconsulta_v3/storage/framework/config/*
   ```
4. Entre a la autoconsulta y recorra las pantallas.

La carpeta pública no lleva `info.php`, porque muestra la configuración del servidor a cualquiera que lo abra.
