# Interfase `nomina_vigente`

Carga diaria de `milegajo.nomina_vigente` a partir de `milegajo.qrydatosbi` y tablas de SV3000 (MySQL 5.7).

| Archivo | Qué hace |
|---|---|
| `01_nomina_vigente_carga.sql` | Crea la tabla de equivalencias de vínculo, la bitácora, las funciones de conversión y el procedimiento `sp_carga_nomina_vigente`. Se puede volver a ejecutar sin perder datos. |
| `phpmyadmin/1_tablas.sql`, `phpmyadmin/2_funciones.sql`, `phpmyadmin/3_procedimiento.sql` | La misma instalación partida en tres archivos chicos y sin comentarios, para phpMyAdmin. Se generan con `generar_version_phpmyadmin.py`; no editarlos a mano. |
| `02_validaciones.sql` | Consultas de control: códigos sin mapear, duplicados, distribución de valores, altas y bajas del día. |

## Puesta en marcha

1. **Instalar** `01_nomina_vigente_carga.sql` (una vez, o cada vez que cambie). Todas sus sentencias terminan en `$$` y no usa comandos `DELIMITER`:
   - **phpMyAdmin, solapa SQL**: ejecutar los tres archivos de la carpeta `phpmyadmin/`, **de a uno y en orden**, pegando cada uno por separado:
     1. `1_tablas.sql` con el campo **Delimitador** en `;`
     2. `2_funciones.sql` con **Delimitador** `//`
     3. `3_procedimiento.sql` con **Delimitador** `//`
     Con `;` en los pasos 2 y 3 da el error #1303.
   - **Línea de comandos**: `mysql --delimiter='$$' -u USUARIO -p milegajo < 01_nomina_vigente_carga.sql`
2. **Cargar** la tabla (cada vez que se quiera actualizar), con el delimitador normal `;`:

```sql
CALL milegajo.sp_carga_nomina_vigente();
SELECT * FROM milegajo.nomina_vigente_log ORDER BY id DESC LIMIT 5;
```

## Cómo funciona

1. Arma tablas temporales con **una fila por legajo** para cada fuente secundaria, así los `JOIN` no duplican agentes.
2. Carga todo en `nomina_vigente_nueva`.
3. Controla que haya registros y que no sean menos del 80 % de la carga anterior. Si falla algún control, aborta, registra el error en `nomina_vigente_log` y **deja intacta** la tabla vigente.
4. Hace un `RENAME TABLE` atómico: `nomina_vigente` pasa a ser `nomina_vigente_anterior` y la nueva ocupa su lugar. El sistema externo nunca ve la tabla vacía.

Filas que se cargan: las de `qrydatosbi` con `IDSICA > 0 AND IDSICA < 7`, con documento y sin baja pasada (`sv_usrpa01.A01A41` nula o mayor o igual a hoy). Si un documento aparece con más de un legajo activo, se queda con el legajo mayor.

## Mapeo de campos

| Campo destino | Origen |
|---|---|
| codigo/descrip dep_presu, dep_fisica, _dirgen, _subsec, _sec | `IDCDEP/IDDDEP` (si `IDCDEP` está vacío, se usa la física `IDCDES/IDDDES`), `IDCDES/IDDDES`, `IDCDGS/IDDDGS`, `IDCSSS/IDDSSS`, `IDCSES/IDDSES` |
| legajo | `IDLEGA` |
| empleabilidad, vinculacion | `IDCVIN` traducido con la tabla **`nv_map_vinculo`**. Si el código no está en la tabla: empleabilidad `OTROS` y vinculacion = `IDDVIN` (descripción del vínculo) |
| tipo_designacion | último acto administrativo de `sv_usrpp06` (`P06D08<>0`, mayor `P06U47`): `nr_infinite_tabpdat2.TABNOM` con `TABCOD='ASU' AND TABITE=P06U80`. Sin acto: el valor por defecto del vínculo en `nv_map_vinculo` |
| dtpp, pnp | `SI` si tipo_designacion es *DESIGNACION TRANSITORIA EN PLANTA PERMANENTE* / *PLANTA NO PERMANENTE*, o si el vínculo está marcado así en `nv_map_vinculo` |
| tipo_doc | fijo `DNI` |
| numdoc, cuil | `IDDOCU`, `IDCUIL` (sin guiones) |
| apellido / nombre | `sv_usrpa01.A01A02` (Apellido y Nombre juntos; si está vacío, `IDAPNO`) separado con `fn_nv_apellido` / `fn_nv_nombre`: 1) por la coma si la hay; 2) por el mail laboral (inicial del nombre + apellido, también con solo el primer apellido); 3) primera palabra más partículas (DE, DEL, LA…). La consulta 10 de validaciones lista los casos dudosos |
| fecha_nacimiento, edad, sexo | `IDFNAC`, `IDEDAD`, `IDSEXO` |
| febaja | `sv_usrpa01.A01A41` (join `A01A01 = IDLEGA`) |
| nivel, grado, agrupamiento, tramo | `IDNIVE`, `IDGRAD`, `IDDAGR`, `IDDTRA` |
| compensacion | `sv_usrpr16.R16F61`: `U` = `20`, `T` = `10`. Ley Marco sin compensación cargada = `7,5`. Resto vacío |
| jurisdiccion, saf | fijos `50`, `357` |
| programa, actividad | `IDPROG`, `IDACTI` |
| info_cargo, funcion_ejecutiva | descripción en `nr_infinite_tabpdat2` (`TABCOD='CCA' AND TABITE=Q20Z89`) del cargo vigente en `sv_usrpq20`: sin fecha hasta (`Q20D86` vacía o en cero); si hay varios, el de `Q20D85` más reciente |
| nivel_fe | `sv_usrpo10.O10O16` (en números romanos) |
| estado_fe, desde_fe | último acto de `sv_usrpp06` (`P06D08<>0`, mayor `P06U47`): estado = `nr_infinite_tabpdat2.TABNOM` con `TABCOD='ASU' AND TABITE=P06U80`; desde = `P06U47`. Solo para agentes con función ejecutiva (`nivel_fe` informado) |
| adscripcion / comision / licencia | `sip400_bronovp182` vigente hoy: `Adde` / `Coms` / cualquier otra novedad salvo `Ato` y `ATP` |
| escalafon | `sv_escalafones.escalafon` |
| proyd | fijo `NO` |
| descrip_titulo, descrip_nivel, fecha_titulo_mayor | `IDTIMY`, `IDNIMY` (fuera de lista → `X`), `IDTFEC` |
| estado, tipo_financiamiento, auditoria | fijos `DEFINITIVO`, `INTERNO`, `PRUEBA` |
| antiguedad, rango_antiguedad | `IDANTI`; `IDRANT` si ya trae el texto esperado, si no se calcula |
| antiguedad_anos/meses_mecon, anos_de_aporte, fecha_de_ingreso | `IDAAME`, `IDMMME`, `IDAPOR`, `IDFING` |
| situacion_cargo | `nr_infinite_tabpdat2.TABNOM` con `TABCOD='CAR' AND TABITE=IDSICA`, reemplazando NORMAL por ACTIVO (sin descripción → `SIN_DATOS`) |
| funcion_contratado | `sv_usrps08.S08J07` vigente hoy |
| clave, origen, origen_info | fijos `SV3000`, `SV3000`, `A000000000` |
| mail_laboral | `IDMAIL` (en mayúsculas) |
| horario_oficial_entrada / salida | `IDHODE:IDMIDE` / `IDHOHA:IDMIHA` |
| fecha_minima_nivel, fecha_minima_nivel_grado, fevig | `NULL` (sin origen definido) |
| jefatura | `''` (sin origen definido) |

## Definiciones tomadas

- `fevig`, `jefatura`, `fecha_minima_nivel` y `fecha_minima_nivel_grado` quedan en blanco hasta definir su origen.
- `info_cargo` y `funcion_ejecutiva` llevan el mismo dato (`sv_usrpq20.Q20Z89`) del cargo vigente.
- La columna de legajo de `sv_usrpp06` es `P06A01`.
- `tipo_designacion` y `estado_fe` son el mismo dato: `P06U80` del último acto de `sv_usrpp06`, descripto con `TABCOD='ASU'`. `estado_fe` y `desde_fe` se informan solo para agentes con función ejecutiva.
- `licencia` = novedad vigente hoy en `sip400_bronovp182` que no sea `Adde`, `Coms`, `Ato` ni `ATP` (estas dos son ausencias temporales).
- Solo se cargan agentes con `IDSICA > 0 AND IDSICA < 7`.
- La carga es manual (`CALL milegajo.sp_carga_nomina_vigente();`). El evento diario quedó comentado al final del script para cuando se defina el horario.

## Pendiente

- **`nv_map_vinculo`**: revisar la equivalencia de cada código `IDCVIN`. La consulta 2 de `02_validaciones.sql` lista los códigos sin equivalencia con su `IDDVIN`, y la 2b es una plantilla para darlos de alta.

## Fechas

Todas las fechas pasan por `fn_nv_fecha`, que reconoce: `AAAA-MM-DD` (y con `/` o `.`), `DD/MM/AAAA`, `DD-MM-AAAA`, `DD/MM/AA`, `AAAAMMDD`, `DDMMAAAA`, el formato `CYYMMDD` de SV3000, con siglo = 18 + C (`1650211` = 1965-02-11, `2260719` = 2026-07-19) y números con decimales en cero. Si una fecha no se puede convertir queda en `NULL`; la consulta 11 de `02_validaciones.sql` lista esos casos con el valor original.
