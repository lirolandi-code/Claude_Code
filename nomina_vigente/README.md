# Interfase `nomina_vigente`

Carga diaria de `milegajo.nomina_vigente` a partir de `milegajo.qrydatosbi` y tablas de SV3000 (MySQL 5.7).

| Archivo | Qué hace |
|---|---|
| `01_nomina_vigente_carga.sql` | Crea la tabla de equivalencias de vínculo, la bitácora, las funciones de conversión, el procedimiento `sp_carga_nomina_vigente` y el evento diario. Se puede volver a ejecutar sin perder datos. |
| `02_validaciones.sql` | Consultas de control: códigos sin mapear, duplicados, distribución de valores, altas y bajas del día. |

## Puesta en marcha

```sql
SOURCE 01_nomina_vigente_carga.sql;
CALL milegajo.sp_carga_nomina_vigente();     -- primera carga manual
SELECT * FROM milegajo.nomina_vigente_log ORDER BY id DESC;
SET GLOBAL event_scheduler = ON;             -- y event_scheduler=ON en my.cnf
```

## Cómo funciona

1. Arma tablas temporales con **una fila por legajo** para cada fuente secundaria, así los `JOIN` no duplican agentes.
2. Carga todo en `nomina_vigente_nueva`.
3. Controla que haya registros y que no sean menos del 80 % de la carga anterior. Si falla algún control, aborta, registra el error en `nomina_vigente_log` y **deja intacta** la tabla vigente.
4. Hace un `RENAME TABLE` atómico: `nomina_vigente` pasa a ser `nomina_vigente_anterior` y la nueva ocupa su lugar. El sistema externo nunca ve la tabla vacía.

Filas que se cargan: todas las de `qrydatosbi` que tienen documento y no tienen baja pasada (`sv_usrpa01.A01A41` nula o mayor o igual a hoy). Si un documento aparece con más de un legajo, se queda con el de situación activa y legajo mayor.

## Mapeo de campos

| Campo destino | Origen |
|---|---|
| codigo/descrip dep_presu, dep_fisica, _dirgen, _subsec, _sec | `IDCDEP/IDDDEP`, `IDCDES/IDDDES`, `IDCDGS/IDDDGS`, `IDCSSS/IDDSSS`, `IDCSES/IDDSES` |
| legajo | `IDLEGA` |
| empleabilidad, vinculacion, tipo_designacion, dtpp, pnp | `IDCVIN` traducido con la tabla **`nv_map_vinculo`**. Si el código no está en la tabla: empleabilidad `OTROS` y vinculacion = `IDDVIN` (descripción del vínculo) |
| tipo_doc | fijo `DNI` |
| numdoc, cuil | `IDDOCU`, `IDCUIL` (sin guiones) |
| apellido / nombre | `IDAPNO` separado por la coma |
| fecha_nacimiento, edad, sexo | `IDFNAC`, `IDEDAD`, `IDSEXO` |
| febaja | `sv_usrpa01.A01A41` (join `A01A01 = IDLEGA`) |
| nivel, grado, agrupamiento, tramo | `IDNIVE`, `IDGRAD`, `IDDAGR`, `IDDTRA` |
| compensacion | `sv_usrpr16.R16F61`, con formato `7,5` / `10` / `20` |
| jurisdiccion, saf | fijos `50`, `357` |
| programa, actividad | `IDPROG`, `IDACTI` |
| info_cargo, funcion_ejecutiva | `sv_usrpq20.Q20Z89` |
| nivel_fe | `sv_usrpo10.O10O16` (en números romanos) |
| estado_fe, desde_fe | último `sv_usrpp06` (`MAX(P06U47)`, `P06D08<>0`); `P06U80` descripto con `nr_infinite_tabpdat2` |
| adscripcion / comision / licencia | `sip400_bronovp182` vigente hoy: `Adde` / `Coms` / cualquier otra novedad |
| escalafon | `sv_escalafones.escalafon` |
| proyd | fijo `NO` |
| descrip_titulo, descrip_nivel, fecha_titulo_mayor | `IDTIMY`, `IDNIMY` (fuera de lista → `X`), `IDTFEC` |
| estado, tipo_financiamiento, auditoria | fijos `DEFINITIVO`, `INTERNO`, `PRUEBA` |
| antiguedad, rango_antiguedad | `IDANTI`; `IDRANT` si ya trae el texto esperado, si no se calcula |
| antiguedad_anos/meses_mecon, anos_de_aporte, fecha_de_ingreso | `IDAAME`, `IDMMME`, `IDAPOR`, `IDFING` |
| situacion_cargo | `nr_infinite_tabpdat2.TABNOM` con `TABCOD='CAR' AND TABITE=IDSICA` (sin descripción → `SIN_DATOS`) |
| funcion_contratado | `sv_usrps08.S08J07` vigente hoy |
| clave, origen, origen_info | fijos `SV3000`, `SV3000`, `A000000000` |
| mail_laboral | `IDMAIL` (en mayúsculas) |
| horario_oficial_entrada / salida | `IDHODE:IDMIDE` / `IDHOHA:IDMIHA` |
| fecha_minima_nivel, fecha_minima_nivel_grado, fevig | `NULL` (sin origen definido) |
| jefatura | `''` (sin origen definido) |

## Pendientes a confirmar (marcados `>>> VALIDAR` en el script)

1. **`TABCOD` del estado de FE**: en el procedimiento figura `c_tabcod_estado_fe = 'COMPLETAR'`. La consulta 6 de `02_validaciones.sql` ayuda a encontrarlo.
2. **`fevig`, `jefatura`, `fecha_minima_nivel*`**: el Excel no indica origen. En los ejemplos, `fevig` de Ley Marco es `2026-01-01` (inicio de contrato).
3. **`info_cargo` y `funcion_ejecutiva`** tienen la misma fuente en el Excel, pero en los ejemplos son datos distintos.
4. **`nv_map_vinculo`**: revisar la equivalencia de cada código `IDCVIN`. La consulta 2 de `02_validaciones.sql` lista los códigos sin equivalencia con su `IDDVIN`, y la 2b es una plantilla para darlos de alta. Hay valores de `tipo_designacion` que no salen solo de `IDCVIN` (*por concurso*, *de otro organismo / SAF*, *asignación de funciones transitorias*).
5. **Columna de legajo de `sv_usrpp06`**: se asumió `P06A01`.
6. **Licencia**: hoy cuenta cualquier novedad vigente que no sea `Adde`/`Coms`. Puede hacer falta excluir códigos como las salidas `Ato`/`ATP`.
7. **Filtro de activos**: no se filtra por `IDSICA` porque los ejemplos incluyen licencias y `SIN_DATOS`. Si hiciera falta, la línea está comentada en el `WHERE`.
8. **Horario del evento**: 06:00. Tiene que correr después de que se actualice `qrydatosbi`.
