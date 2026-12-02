# Tablero de nómina v2.1 · NEWROL RRHH

Tablero de Consultas para directores (`reposv_personal`, Baradur sobre PHP 5.1.6) con la imagen nueva de NEWROL.

## Estructura

```
reposv_personal/         →  /var/www/reposv_personal/        (aplicación)
html/reposv_personal/    →  /var/www/html/reposv_personal/   (carpeta pública)
```

El `index.php` público carga la aplicación con `require_once('../../reposv_personal/vendor/baradur/Core.php')`. El enlace `html/reposv_personal/assets` apunta a `../../reposv_personal/storage/app/assets`.

## Configuración con credenciales

Estos archivos **no están en el repositorio**, porque tienen usuarios, claves y direcciones de las bases:

- `reposv_personal/.env`
- `reposv_personal/config/database.php`, `mail.php` y `app.php`
- `reposv_personal/config/reposv.php`: incluye los usuarios del tablero y las conexiones de los tableros
- `reposv_personal/app/http/controllers/conexion.php`
- `reposv_personal/docker-compose.yml`

En su lugar está, junto a cada uno, una copia `.ejemplo` con los valores sensibles reemplazados por `COMPLETAR`. Para instalar desde el repositorio:

1. Copie cada `.ejemplo` sin la extensión.
2. Complete los valores.

En un servidor que ya funciona, conserve sus archivos actuales.

Todos están en `.gitignore`, así que no se suben por error.

## Versión 2.1

- **Más filtros:** arriba, Período, Situación del personal y Tipo de planta; el resto se despliega con **Más filtros**, que muestra cuántos filtros adicionales están activos.
- **Resumen** en cinco tarjetas: agentes seleccionados, presencialidad del año, edad, antigüedad y remuneración promedio. Se calculan en `HomeController::procesarTabla`, en el mismo recorrido de los datos.
- **Presencialidad** con los indicadores del diseño (75 % o más, 50 a 74 %, menos de 50 %) y las marcas JUST, SPART y REDUC.
- **Ver datos** abre un panel lateral con el resumen del agente y el acceso a su ficha completa en la autogestión.
- **Modo claro/oscuro**, compartido con Equipe, la Autoconsulta y los GAPs (parámetro `?tema=light|dark`).

## PHP 5.1

El servidor usa PHP 5.1.6. Baradur convierte la sintaxis moderna de las clases, pero no la del PHP de las vistas Blade. En las vistas, entonces, no se pueden usar funciones anónimas, arrays con `[]`, `??` ni `?:`.

## Instalación

1. Haga una copia de seguridad de las dos carpetas del servidor.
2. Copie `reposv_personal/` sobre `/var/www/reposv_personal/` y `html/reposv_personal/` sobre `/var/www/html/reposv_personal/`.
3. Borre las cachés de Baradur:
   ```bash
   rm -f /var/www/reposv_personal/storage/framework/views/* /var/www/reposv_personal/storage/framework/classes/* /var/www/reposv_personal/storage/framework/config/*
   ```
4. Entre al tablero y procese.

La carpeta pública no lleva el enlace `storage` ni `info.php`. El enlace `storage` exponía los CSV de descargas sin iniciar sesión, e `info.php` muestra la configuración del servidor a cualquiera.
