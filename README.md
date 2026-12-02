# Equipe · sistema central NEWROL RRHH

Proyecto Java (Spring MVC 3.2, Hibernate 4.2) con el frontend AngularJS en `src/main/webapp/live`, incluida la imagen nueva de Equipe.

## Compilar

Requiere **JDK 8** y Maven. Con un JDK más nuevo no compila, porque falta `javax.annotation`.

```bash
mvn -DskipTests package
```

Genera `target/Sv_Web.war`, para Tomcat 9.

## Configuración de la base de datos

Los archivos con usuario, clave y dirección de la base **no están en el repositorio**:

- `src/main/webapp/WEB-INF/context.xml`
- `src/main/webapp/WEB-INF/spring/app-config.xml`

En su lugar están `context.xml.ejemplo` y `app-config.xml.ejemplo`, con los valores reemplazados por `COMPLETAR_URL`, `COMPLETAR_USERNAME` y `COMPLETAR_PASSWORD`. Para compilar:

1. Copie cada `.ejemplo` sin la extensión.
2. Complete los valores de su servidor.

Los dos archivos están en `.gitignore`, así que no se suben por error.

## Base de datos

Antes de desplegar esta versión, ejecute `sql/menues_iconos.sql` en la base de `menues` (`novedadespasos`).

## Imagen nueva (Equipe)

Cambios respecto de la versión anterior del frontend:

- `live/app/styles/css/equipe.css`: estilos de Equipe, modo claro y oscuro.
- `live/app/styles/fonts/`: tipografías Manrope, Public Sans e IBM Plex Mono.
- `live/app/scripts/equipe.js`: íconos, saludo, nombre del usuario, tema e imágenes de los portales.
- `live/app/imgs/portales/`: íconos de los portales, en SVG y PNG.
- `live/app/index.html`: carga de Equipe y versión de los archivos.
- `live/app/views/layouts/dashboard.html`: encabezado, menú lateral, portales e inicio del portal.
- `live/app/views/pages/login.html`: login nuevo.
- `live/app/views/pages/portales/newPortal.html` y `editPortal.html`: elegir el ícono del portal.
- `live/app/scripts/controllers/common/loginCtrl.js`: color por defecto del menú.
- `live/app/scripts/controllers/dashboard.js`: los puntos de menú de tipo URL se abren con `&tema=light|dark`.
- `live/app/scripts/controllers/portales/listadoPortalCtrl.js`: columna Ícono en la lista de portales.
- `WEB-INF/web.xml`: Tomcat entrega directamente los `.svg`, `.woff2` y `.ttf`.
- Íconos de los menús, en una tabla aparte (`menues_iconos`), sin cambiar la tabla `menues`:
  - `MenuIcono`, `MenuIconoDao`, `ServiceMenuIcono` y `MenuIconoController` (`portales/menu-iconos`; solo un administrador puede guardar);
  - en el frontend, `newMenu.html`, `editMenu.html` y `listadoMenuCtrl.js`;
  - el script de la tabla está en `sql/menues_iconos.sql`.

Al publicar una versión nueva del frontend, cambie `eqVersion` en `live/app/scripts/equipe.js` y el mismo valor en `live/app/index.html`. Así el navegador no usa copias viejas.
