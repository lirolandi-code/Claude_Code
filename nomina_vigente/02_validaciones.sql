-- =============================================================================
--  Consultas de control para nomina_vigente
--  Correrlas después de la primera carga y cada vez que algo se vea raro.
-- =============================================================================
USE milegajo;

-- 1. Últimas corridas
SELECT * FROM nomina_vigente_log ORDER BY id DESC LIMIT 10;

-- 2. Códigos de vínculo de qrydatosbi SIN equivalencia en nv_map_vinculo.
--    Mientras no se den de alta se cargan con empleabilidad OTROS y
--    vinculacion = IDDVIN.
SELECT TRIM(q.IDCVIN) AS idcvin, MAX(TRIM(q.IDDVIN)) AS iddvin, COUNT(*) AS agentes
  FROM qrydatosbi q
  LEFT JOIN nv_map_vinculo m ON m.codigo = TRIM(q.IDCVIN)
 WHERE m.codigo IS NULL
 GROUP BY TRIM(q.IDCVIN)
 ORDER BY agentes DESC;

-- 2b. Plantilla para darlos de alta (completar empleabilidad / vinculacion /
--     tipo_designacion con los valores del Excel antes de ejecutarla):
-- INSERT INTO nv_map_vinculo (codigo, descripcion_sv, empleabilidad, vinculacion, tipo_designacion, dtpp, pnp)
-- SELECT DISTINCT TRIM(q.IDCVIN), TRIM(q.IDDVIN), 'OTROS', TRIM(q.IDDVIN), '', 'NO', 'NO'
--   FROM qrydatosbi q LEFT JOIN nv_map_vinculo m ON m.codigo = TRIM(q.IDCVIN)
--  WHERE m.codigo IS NULL;

-- 3. Todos los códigos de vínculo en uso, con su equivalencia actual
SELECT TRIM(q.IDCVIN) AS idcvin, MAX(TRIM(q.IDDVIN)) AS iddvin, COUNT(*) AS agentes,
       m.empleabilidad, m.vinculacion, m.tipo_designacion, m.dtpp, m.pnp
  FROM qrydatosbi q
  LEFT JOIN nv_map_vinculo m ON m.codigo = TRIM(q.IDCVIN)
 GROUP BY TRIM(q.IDCVIN), m.empleabilidad, m.vinculacion, m.tipo_designacion, m.dtpp, m.pnp
 ORDER BY agentes DESC;

-- 4. Personas con más de un legajo en qrydatosbi (solo se carga uno por numdoc)
SELECT q.IDDOCU, COUNT(*) AS legajos, GROUP_CONCAT(q.IDLEGA) AS lista
  FROM qrydatosbi q
 GROUP BY q.IDDOCU
HAVING COUNT(*) > 1;

-- 5. Situación de cargo: códigos de qrydatosbi y cómo se describen
SELECT TRIM(q.IDSICA) AS idsica, t.TABNOM, COUNT(*) AS agentes
  FROM qrydatosbi q
  LEFT JOIN nr_infinite_tabpdat2 t
    ON t.TABCOD = 'CAR'
   AND TRIM(LEADING '0' FROM TRIM(t.TABITE)) = TRIM(LEADING '0' FROM TRIM(q.IDSICA))
 GROUP BY TRIM(q.IDSICA), t.TABNOM;

-- 6. Actos administrativos (sv_usrpp06.P06U80) y su descripción en
--    tabpdat2 'ASU'. Una descripción NULL indica un código sin alta en ASU.
SELECT TRIM(p.P06U80) AS p06u80, t.TABNOM, COUNT(*) AS registros
  FROM sv_usrpp06 p
  LEFT JOIN nr_infinite_tabpdat2 t
    ON t.TABCOD = 'ASU'
   AND TRIM(LEADING '0' FROM TRIM(t.TABITE)) = TRIM(LEADING '0' FROM TRIM(p.P06U80))
 WHERE p.P06D08 <> 0
 GROUP BY TRIM(p.P06U80), t.TABNOM
 ORDER BY registros DESC;

-- 7. Distribución de los campos con valores de lista, para comparar contra
--    los valores admitidos del Excel
SELECT 'empleabilidad' campo, empleabilidad valor, COUNT(*) n FROM nomina_vigente GROUP BY empleabilidad
UNION ALL SELECT 'vinculacion', vinculacion, COUNT(*) FROM nomina_vigente GROUP BY vinculacion
UNION ALL SELECT 'tipo_designacion', tipo_designacion, COUNT(*) FROM nomina_vigente GROUP BY tipo_designacion
UNION ALL SELECT 'situacion_cargo', situacion_cargo, COUNT(*) FROM nomina_vigente GROUP BY situacion_cargo
UNION ALL SELECT 'nivel_fe', nivel_fe, COUNT(*) FROM nomina_vigente GROUP BY nivel_fe
UNION ALL SELECT 'estado_fe', estado_fe, COUNT(*) FROM nomina_vigente GROUP BY estado_fe
UNION ALL SELECT 'compensacion', compensacion, COUNT(*) FROM nomina_vigente GROUP BY compensacion
UNION ALL SELECT 'escalafon', escalafon, COUNT(*) FROM nomina_vigente GROUP BY escalafon
UNION ALL SELECT 'descrip_nivel', descrip_nivel, COUNT(*) FROM nomina_vigente GROUP BY descrip_nivel
UNION ALL SELECT 'rango_antiguedad', rango_antiguedad, COUNT(*) FROM nomina_vigente GROUP BY rango_antiguedad
UNION ALL SELECT 'adscripcion', adscripcion, COUNT(*) FROM nomina_vigente GROUP BY adscripcion
UNION ALL SELECT 'comision', comision, COUNT(*) FROM nomina_vigente GROUP BY comision
UNION ALL SELECT 'licencia', licencia, COUNT(*) FROM nomina_vigente GROUP BY licencia
ORDER BY campo, n DESC;

-- 8. Campos obligatorios vacíos o con formato incorrecto
SELECT
  SUM(cuil IS NULL OR LENGTH(cuil) <> 11)          AS cuil_mal,
  SUM(apellido IS NULL OR apellido = '')           AS sin_apellido,
  SUM(nombre IS NULL OR nombre = '')               AS sin_nombre,
  SUM(fecha_nacimiento IS NULL)                    AS sin_fnac,
  SUM(codigo_dep_fisica IS NULL OR codigo_dep_fisica = '') AS sin_dependencia,
  SUM(horario_oficial_entrada IS NULL)             AS sin_horario,
  SUM(mail_laboral IS NULL OR mail_laboral = '')   AS sin_mail
  FROM nomina_vigente;

-- 9. Comparación con la carga anterior: altas y bajas del día
SELECT 'ALTA' AS mov, n.numdoc, n.apellido, n.nombre, n.vinculacion
  FROM nomina_vigente n
  LEFT JOIN nomina_vigente_anterior a ON a.numdoc = n.numdoc
 WHERE a.numdoc IS NULL
UNION ALL
SELECT 'BAJA', a.numdoc, a.apellido, a.nombre, a.vinculacion
  FROM nomina_vigente_anterior a
  LEFT JOIN nomina_vigente n ON n.numdoc = a.numdoc
 WHERE n.numdoc IS NULL;

-- 10. Apellido / nombre a revisar: nombres de 3 palabras o más cuyo mail no
--     confirma el corte (mail distinto de inicial del nombre + apellido).
--     En estos casos el corte se decidió por partículas o por el primer
--     apellido y puede estar mal (p. ej. apellidos dobles sin mail).
SELECT n.legajo, n.apellido, n.nombre, n.mail_laboral
  FROM nomina_vigente n
 WHERE CHAR_LENGTH(CONCAT(n.apellido, ' ', n.nombre))
     - CHAR_LENGTH(REPLACE(CONCAT(n.apellido, ' ', n.nombre), ' ', '')) >= 2
   AND SUBSTRING_INDEX(n.mail_laboral, '@', 1) NOT LIKE
       CONCAT(LEFT(n.nombre, 1), REPLACE(n.apellido, ' ', ''), '%')
 ORDER BY n.apellido, n.nombre;
