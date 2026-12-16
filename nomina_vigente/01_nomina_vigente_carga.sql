-- =============================================================================
--  CARGA DIARIA DE milegajo.nomina_vigente  (interfase con sistema externo)
-- -----------------------------------------------------------------------------
--  Motor objetivo : MySQL 5.7.18 (sin CTE ni funciones de ventana)
--  Fuente principal: milegajo.qrydatosbi  (columnas ID*)
--  Fuentes extra   : sv_usrpa01, sv_usrpr16, sv_usrpq20, sv_usrpo10, sv_usrpp06,
--                    sv_usrps08, sv_escalafones, sip400_bronovp182,
--                    nr_infinite_tabpdat2
--
--  Qué crea este script (se puede ejecutar varias veces, es idempotente):
--    1. nv_map_vinculo         -> equivalencia IDCVIN -> empleabilidad /
--                                 vinculacion / tipo_designacion / dtpp / pnp
--    2. nomina_vigente_log     -> bitácora de cada corrida
--    3. fn_nv_fecha / fn_nv_entero / fn_nv_hora  -> helpers de conversión
--    4. sp_carga_nomina_vigente -> procedimiento que regenera la tabla
--    5. (comentado) evento para automatizar la carga; por ahora es manual
--
--  Estrategia de carga: se arma la tabla completa en nomina_vigente_nueva y
--  recién al final se hace un RENAME atómico. El sistema externo nunca ve la
--  tabla vacía o a medio cargar, y queda la foto del día anterior en
--  nomina_vigente_anterior por si hay que volver atrás.
--
--  Las líneas marcadas con  >>> VALIDAR  son supuestos que hay que confirmar.
-- =============================================================================

USE milegajo;

-- Las rutinas guardan el sql_mode con el que se crean. Se crean sin modo
-- estricto para que una fecha o número mal cargado en el origen termine en
-- NULL en lugar de abortar la carga completa.
SET @OLD_SQL_MODE = @@SQL_MODE;
SET SQL_MODE = 'NO_ENGINE_SUBSTITUTION';


-- -----------------------------------------------------------------------------
-- 1. Tabla de equivalencias de vínculo (IDCVIN)
-- -----------------------------------------------------------------------------
--  empleabilidad / vinculacion salen de IDCVIN. tipo_designacion sale del
--  último acto administrativo (sv_usrpp06.P06U80) y el de esta tabla se usa
--  solo para agentes sin acto.
--  Los textos de destino son distintos a los de SV3000, por eso van en una
--  tabla editable en vez
--  de un CASE dentro del procedimiento. Si aparece un código nuevo basta con
--  insertarlo acá, sin tocar el procedimiento.
--  >>> VALIDAR: los valores iniciales están deducidos de los 1000 registros de
--      ejemplo y de la lista de códigos de tablero-v2 (relacion_tipo_planta).
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS nv_map_vinculo (
  codigo            varchar(10)  NOT NULL,          -- valor de qrydatosbi.IDCVIN
  descripcion_sv    varchar(250) DEFAULT NULL,      -- qrydatosbi.IDDVIN (informativo)
  empleabilidad     varchar(250) NOT NULL,
  vinculacion       varchar(250) NOT NULL,
  tipo_designacion  varchar(250) NOT NULL DEFAULT '',
  dtpp              char(2)      NOT NULL DEFAULT 'NO',
  pnp               char(2)      NOT NULL DEFAULT 'NO',
  PRIMARY KEY (codigo)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

INSERT IGNORE INTO nv_map_vinculo
  (codigo, descripcion_sv, empleabilidad, vinculacion, tipo_designacion, dtpp, pnp)
VALUES
  ('PER','PLANTA PERMANENTE',                   'SINEP','PLANTA PERMANENTE','PLANTA PERMANENTE','NO','NO'),
  ('PPD','PLANTA PERMANENTE EN DISPONIBILIDAD', 'SINEP','PLANTA PERMANENTE','PLANTA PERMANENTE','NO','NO'),
  ('PSE','P. PERMANENTE SIN ESTABILIDAD',       'SINEP','PLANTA PERMANENTE SIN ESTABILIDAD','PLANTA PERMANENTE SIN ESTABILIDAD','NO','NO'),
  ('PPT','PLANTA PERMANENTE TRANSITORIA',       'SINEP','DESIGNACION TRANSITORIA','DESIGNACION TRANSITORIA EN PLANTA PERMANENTE','SI','NO'),
  ('TRA','DESIGNACION TRANSITORIA',             'SINEP','DESIGNACION TRANSITORIA','DESIGNACION TRANSITORIA EN PLANTA PERMANENTE','SI','NO'),
  ('PNP','PLANTA NO PERMANENTE',                'SINEP','PLANTA NO PERMANENTE','PLANTA NO PERMANENTE','NO','SI'),
  ('CLM','CONTRATO LEY MARCO NRO 25.164',       'LEY MARCO','LEY MARCO','','NO','NO'),
  ('C09','CONTRATOS 1109',                      'DECRETO 1109','DECRETO 1109','','NO','NO'),
  ('AUT','AUTORIDADES',                         'AUTORIDADES','AUTORIDADES','--','NO','NO'),
  ('GAB','GABINETE',                            'ASESOR','ASESOR','','NO','NO'),
  ('EXT','EXTRA ESCALAFONARIO',                 'FUNCIONARIOS FUERA DE NIVEL','EXTRAESCALAFONARIOS','','NO','NO'),
  ('EMB','EMBARCADOS',                          'EMBARCADOS','EMBARCADOS','','NO','NO'),
  ('COM','COMISIONADOS',                        'AGENTES EXTERNOS','AGENTES EXTERNOS','','NO','NO'),
  ('ADS','ADSCRIPTOS',                          'AGENTES EXTERNOS','AGENTES EXTERNOS','','NO','NO');


-- -----------------------------------------------------------------------------
-- 2. Bitácora de corridas
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS nomina_vigente_log (
  id            int(11)      NOT NULL AUTO_INCREMENT,
  inicio        datetime     NOT NULL,
  fin           datetime     DEFAULT NULL,
  estado        varchar(10)  NOT NULL,           -- EN CURSO / OK / ERROR
  registros     int(11)      DEFAULT NULL,       -- filas cargadas
  origen        int(11)      DEFAULT NULL,       -- filas leídas de qrydatosbi
  descartados   int(11)      DEFAULT NULL,       -- duplicados de numdoc o sin documento
  sin_mapeo_vin int(11)      DEFAULT NULL,       -- filas con IDCVIN sin equivalencia
  mensaje       varchar(500) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;


-- -----------------------------------------------------------------------------
-- 3. Funciones de conversión
-- -----------------------------------------------------------------------------
DROP FUNCTION IF EXISTS fn_nv_fecha;
DROP FUNCTION IF EXISTS fn_nv_entero;
DROP FUNCTION IF EXISTS fn_nv_hora;

DELIMITER $$

-- Convierte a DATE cualquier formato habitual del origen:
-- DATE/DATETIME, 'YYYY-MM-DD', 'YYYYMMDD', 'DD/MM/YYYY'. Vacío o ceros -> NULL.
CREATE FUNCTION fn_nv_fecha(p VARCHAR(30)) RETURNS DATE
DETERMINISTIC NO SQL
BEGIN
  DECLARE v VARCHAR(30);
  SET v = TRIM(p);
  IF v IS NULL OR v = '' OR v REGEXP '^[0 /:-]+$' THEN
    RETURN NULL;
  ELSEIF v REGEXP '^[0-9]{4}-[0-9]{2}-[0-9]{2}' THEN
    RETURN STR_TO_DATE(LEFT(v, 10), '%Y-%m-%d');
  ELSEIF v REGEXP '^[0-9]{8}$' THEN
    RETURN STR_TO_DATE(v, '%Y%m%d');
  ELSEIF v REGEXP '^[0-9]{1,2}/[0-9]{1,2}/[0-9]{4}' THEN
    RETURN STR_TO_DATE(SUBSTRING_INDEX(v, ' ', 1), '%d/%m/%Y');
  END IF;
  RETURN NULL;
END$$

-- Número entero >= 0 o NULL si viene vacío / no numérico.
CREATE FUNCTION fn_nv_entero(p VARCHAR(30)) RETURNS INT
DETERMINISTIC NO SQL
BEGIN
  DECLARE v VARCHAR(30);
  SET v = TRIM(p);
  IF v IS NULL OR v = '' OR v NOT REGEXP '^-?[0-9]+([.,][0-9]+)?$' THEN
    RETURN NULL;
  END IF;
  RETURN CAST(REPLACE(v, ',', '.') AS DECIMAL(12,2));
END$$

-- Arma HH:MM:SS a partir de hora y minutos separados (IDHODE/IDMIDE).
CREATE FUNCTION fn_nv_hora(p_hora VARCHAR(10), p_min VARCHAR(10)) RETURNS TIME
DETERMINISTIC NO SQL
BEGIN
  DECLARE h INT;
  DECLARE m INT;
  SET h = fn_nv_entero(p_hora);
  SET m = IFNULL(fn_nv_entero(p_min), 0);
  -- 24:00 se acepta (aparece en los ejemplos como fin de jornada)
  IF h IS NULL OR h < 0 OR h > 24 OR m < 0 OR m > 59 OR (h = 24 AND m > 0) THEN
    RETURN NULL;
  END IF;
  RETURN MAKETIME(h, m, 0);
END$$

DELIMITER ;


-- -----------------------------------------------------------------------------
-- 4. Procedimiento de carga
-- -----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_carga_nomina_vigente;

DELIMITER $$

CREATE PROCEDURE sp_carga_nomina_vigente()
BEGIN
  -- ===== Parámetros ==========================================================
  -- TABCOD de nr_infinite_tabpdat2 con la descripción de situación de cargo
  -- (TABITE = qrydatosbi.IDSICA).
  DECLARE c_tabcod_sit_cargo VARCHAR(10) DEFAULT 'CAR';
  -- TABCOD de nr_infinite_tabpdat2 con la descripción del estado de la FE
  -- (TABITE = sv_usrpp06.P06J07).
  DECLARE c_tabcod_estado_fe VARCHAR(10) DEFAULT 'ASU';
  -- Si la carga nueva trae menos de este % de filas que la vigente, se aborta
  -- y se conserva la tabla anterior (protege ante un qrydatosbi incompleto).
  DECLARE c_min_ratio DECIMAL(4,2) DEFAULT 0.80;

  DECLARE v_log_id   INT;
  DECLARE v_origen   INT DEFAULT 0;
  DECLARE v_nuevos   INT DEFAULT 0;
  DECLARE v_actuales INT DEFAULT 0;
  DECLARE v_sin_map  INT DEFAULT 0;
  DECLARE v_msg      VARCHAR(500);

  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    GET DIAGNOSTICS CONDITION 1 v_msg = MESSAGE_TEXT;
    DROP TABLE IF EXISTS nomina_vigente_nueva;
    UPDATE nomina_vigente_log
       SET fin = NOW(), estado = 'ERROR', mensaje = LEFT(v_msg, 500)
     WHERE id = v_log_id;
    RESIGNAL;
  END;

  INSERT INTO nomina_vigente_log (inicio, estado) VALUES (NOW(), 'EN CURSO');
  SET v_log_id = LAST_INSERT_ID();

  -- ===== Tablas auxiliares: una fila por legajo ==============================
  -- Se pre-agregan para que el SELECT principal sea un LEFT JOIN 1 a 1 y no
  -- multiplique filas si alguna tabla tiene más de un registro por legajo.

  -- Compensación (sv_usrpr16.R16F61)
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_comp;
  CREATE TEMPORARY TABLE tmp_nv_comp (KEY (legajo)) ENGINE=MyISAM AS
    SELECT R16A01 AS legajo, MAX(R16F61) AS compensacion
      FROM sv_usrpr16
     GROUP BY R16A01;

  -- Info cargo / función ejecutiva (sv_usrpq20.Q20Z89): cargo vigente hoy.
  -- Q20D85 = fecha desde, Q20D86 = fecha hasta (vacía = sin vencimiento).
  -- Si hay más de un cargo vigente se toma el de fecha desde más reciente.
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_cargo_vig;
  CREATE TEMPORARY TABLE tmp_nv_cargo_vig (KEY (legajo, desde)) ENGINE=MyISAM AS
    SELECT Q20A01 AS legajo, fn_nv_fecha(Q20D85) AS desde, TRIM(Q20Z89) AS descripcion
      FROM sv_usrpq20
     WHERE TRIM(IFNULL(Q20Z89, '')) <> ''
       AND fn_nv_fecha(Q20D85) <= CURDATE()
       AND (fn_nv_fecha(Q20D86) IS NULL OR fn_nv_fecha(Q20D86) >= CURDATE());

  DROP TEMPORARY TABLE IF EXISTS tmp_nv_cargo_ult;
  CREATE TEMPORARY TABLE tmp_nv_cargo_ult (KEY (legajo, desde)) ENGINE=MyISAM AS
    SELECT legajo, MAX(desde) AS desde
      FROM tmp_nv_cargo_vig
     GROUP BY legajo;

  DROP TEMPORARY TABLE IF EXISTS tmp_nv_cargo;
  CREATE TEMPORARY TABLE tmp_nv_cargo (KEY (legajo)) ENGINE=MyISAM AS
    SELECT u.legajo, MAX(v.descripcion) AS descripcion
      FROM tmp_nv_cargo_ult u
      JOIN tmp_nv_cargo_vig v ON v.legajo = u.legajo AND v.desde = u.desde
     GROUP BY u.legajo;

  -- Nivel de la función ejecutiva (sv_usrpo10.O10O16)
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_nivfe;
  CREATE TEMPORARY TABLE tmp_nv_nivfe (KEY (legajo)) ENGINE=MyISAM AS
    SELECT O10A01 AS legajo, MAX(TRIM(O10O16)) AS nivel_fe
      FROM sv_usrpo10
     GROUP BY O10A01;

  -- Descripciones de nr_infinite_tabpdat2 que se usan (situación de cargo y
  -- estado de FE), con el código normalizado e indexado: evita recorrer las
  -- ~68.000 filas de tabpdat2 por cada agente.
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_tab_car;
  CREATE TEMPORARY TABLE tmp_nv_tab_car (KEY (cod)) ENGINE=MyISAM AS
    SELECT TRIM(LEADING '0' FROM TRIM(TABITE)) AS cod, MAX(TRIM(TABNOM)) AS descripcion
      FROM nr_infinite_tabpdat2
     WHERE TABCOD = c_tabcod_sit_cargo
     GROUP BY TRIM(LEADING '0' FROM TRIM(TABITE));

  DROP TEMPORARY TABLE IF EXISTS tmp_nv_tab_fe;
  CREATE TEMPORARY TABLE tmp_nv_tab_fe (KEY (cod)) ENGINE=MyISAM AS
    SELECT TRIM(LEADING '0' FROM TRIM(TABITE)) AS cod, MAX(TRIM(TABNOM)) AS descripcion
      FROM nr_infinite_tabpdat2
     WHERE TABCOD = c_tabcod_estado_fe
     GROUP BY TRIM(LEADING '0' FROM TRIM(TABITE));

  -- Estado y fecha desde de la FE: último registro (MAX(P06U47)) de
  -- sv_usrpp06 con P06D08 <> 0. Estado = P06J07 descripto con
  -- nr_infinite_tabpdat2 WHERE TABCOD='ASU' AND TABITE=P06J07.
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_fe_ult;
  CREATE TEMPORARY TABLE tmp_nv_fe_ult (KEY (legajo, desde)) ENGINE=MyISAM AS
    SELECT P06A01 AS legajo, MAX(P06U47) AS desde
      FROM sv_usrpp06
     WHERE P06D08 <> 0
     GROUP BY P06A01;

  -- Del mismo acto administrativo sale el tipo de designación:
  -- P06U80 descripto con nr_infinite_tabpdat2 WHERE TABCOD='ASU'.
  -- MySQL 5.7 no permite usar dos veces la misma tabla temporal en una
  -- consulta ("Can't reopen table"), por eso se usa una copia para P06U80.
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_tab_fe2;
  CREATE TEMPORARY TABLE tmp_nv_tab_fe2 LIKE tmp_nv_tab_fe;
  INSERT INTO tmp_nv_tab_fe2 SELECT * FROM tmp_nv_tab_fe;

  DROP TEMPORARY TABLE IF EXISTS tmp_nv_fe;
  CREATE TEMPORARY TABLE tmp_nv_fe (KEY (legajo)) ENGINE=MyISAM AS
    SELECT u.legajo,
           fn_nv_fecha(u.desde)                          AS desde_fe,
           MAX(COALESCE(t.descripcion, TRIM(p.P06J07)))  AS estado_fe,
           MAX(COALESCE(d.descripcion, TRIM(p.P06U80)))  AS tipo_designacion
      FROM tmp_nv_fe_ult u
      JOIN sv_usrpp06 p
        ON p.P06A01 = u.legajo AND p.P06U47 = u.desde AND p.P06D08 <> 0
      LEFT JOIN tmp_nv_tab_fe t
        ON t.cod = TRIM(LEADING '0' FROM TRIM(p.P06J07))
      LEFT JOIN tmp_nv_tab_fe2 d
        ON d.cod = TRIM(LEADING '0' FROM TRIM(p.P06U80))
     GROUP BY u.legajo, u.desde;

  -- Función del contratado vigente hoy (sv_usrps08.S08J07)
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_func;
  CREATE TEMPORARY TABLE tmp_nv_func (KEY (legajo)) ENGINE=MyISAM AS
    SELECT S08A01 AS legajo, MAX(TRIM(S08J07)) AS funcion
      FROM sv_usrps08
     WHERE S08Y18 <= NOW() AND S08Y19 >= CURDATE()
     GROUP BY S08A01;

  -- Escalafón
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_esc;
  CREATE TEMPORARY TABLE tmp_nv_esc (KEY (legajo)) ENGINE=MyISAM AS
    SELECT legajo, MAX(TRIM(escalafon)) AS escalafon
      FROM sv_escalafones
     GROUP BY legajo;

  -- Novedades vigentes hoy: adscripción, comisión y licencia
  -- (sip400_bronovp182, legajo = P18LEG)
  -- "licencia" = cualquier otra novedad vigente hoy, salvo adscripción,
  -- comisión y las ausencias temporales Ato / ATP.  Para excluir otros
  -- códigos, agregarlos a la lista NOT IN.
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_nov;
  CREATE TEMPORARY TABLE tmp_nv_nov (KEY (legajo)) ENGINE=MyISAM AS
    SELECT P18LEG AS legajo,
           MAX(UPPER(TRIM(P18CNO)) = 'ADDE')           AS adscripcion,
           MAX(UPPER(TRIM(P18CNO)) = 'COMS')           AS comision,
           MAX(UPPER(TRIM(P18CNO)) NOT IN ('ADDE', 'COMS', 'ATO', 'ATP')) AS licencia
      FROM sip400_bronovp182
     WHERE DATE(P18FDE) <= CURDATE()
       AND DATE(P18FHA) >= CURDATE()
     GROUP BY P18LEG;

  SELECT COUNT(*) INTO v_origen FROM qrydatosbi WHERE IDSICA > 0 AND IDSICA < 7;

  -- ===== Armado de la tabla nueva ============================================
  DROP TABLE IF EXISTS nomina_vigente_nueva;
  CREATE TABLE nomina_vigente_nueva LIKE nomina_vigente;

  -- INSERT IGNORE: la PK es numdoc; si una persona tiene más de un legajo
  -- activo se queda con el legajo mayor (ORDER BY).
  INSERT IGNORE INTO nomina_vigente_nueva (
    codigo_dep_presu, descrip_dep_presu,
    codigo_dep_fisica, descrip_dep_fisica,
    codigo_dep_fisica_dirgen, descrip_dep_fisica_dirgen,
    codigo_dep_fisica_subsec, descrip_dep_fisica_subsec,
    codigo_dep_fisica_sec, descrip_dep_fisica_sec,
    legajo, empleabilidad, vinculacion, tipo_doc, numdoc, cuil,
    apellido, nombre, fecha_nacimiento, edad, sexo,
    fevig, febaja, nivel, grado, agrupamiento, tramo, compensacion,
    tipo_designacion, jurisdiccion, saf, programa, actividad,
    info_cargo, funcion_ejecutiva, nivel_fe, estado_fe, desde_fe, jefatura,
    adscripcion, comision, licencia, dtpp, escalafon, pnp, proyd,
    descrip_titulo, descrip_nivel, fecha_titulo_mayor,
    estado, tipo_financiamiento, auditoria,
    antiguedad, rango_antiguedad, antiguedad_anos_mecon, antiguedad_meses_mecon,
    anos_de_aporte, fecha_de_ingreso, fecha_minima_nivel, fecha_minima_nivel_grado,
    situacion_cargo, funcion_contratado, clave, origen, mail_laboral,
    horario_oficial_entrada, horario_oficial_salida, origen_info
  )
  SELECT
    -- Dependencias (presupuestaria y física con sus niveles superiores)
    LEFT(TRIM(q.IDCDEP), 10),  TRIM(q.IDDDEP),
    LEFT(TRIM(q.IDCDES), 10),  TRIM(q.IDDDES),
    LEFT(TRIM(q.IDCDGS), 10),  TRIM(q.IDDDGS),
    LEFT(TRIM(q.IDCSSS), 10),  TRIM(q.IDDSSS),
    LEFT(TRIM(q.IDCSES), 10),  TRIM(q.IDDSES),

    LEFT(TRIM(q.IDLEGA), 10)                                   AS legajo,
    COALESCE(mv.empleabilidad, 'OTROS')                        AS empleabilidad,
    -- La vinculación de planta permanente se refina con el estado de la FE
    -- (patrón observado en los registros de ejemplo).  >>> VALIDAR
    CASE
      WHEN mv.vinculacion = 'PLANTA PERMANENTE'
           AND fe.estado_fe LIKE 'ASIGNACION DE FUNCIONES%'
        THEN 'ASIGNACION DE FUNCIONES'
      WHEN mv.vinculacion = 'PLANTA PERMANENTE'
           AND fe.estado_fe = 'SIN ESTABILIDAD'
        THEN 'DESIGNACION PERMANENTE CON RESERVA PP'
      -- Código sin equivalencia: se usa la descripción del vínculo (IDDVIN)
      ELSE LEFT(COALESCE(mv.vinculacion, NULLIF(TRIM(q.IDDVIN), ''), 'OTROS'), 250)
    END                                                        AS vinculacion,
    'DNI'                                                      AS tipo_doc,
    LEFT(CAST(fn_nv_entero(q.IDDOCU) AS CHAR), 8)              AS numdoc,
    LEFT(REPLACE(REPLACE(REPLACE(TRIM(q.IDCUIL), '-', ''), '/', ''), ' ', ''), 11) AS cuil,

    -- IDAPNO viene como "APELLIDO, NOMBRE". Sin coma va todo a apellido.
    TRIM(IF(LOCATE(',', q.IDAPNO) > 0, SUBSTRING_INDEX(q.IDAPNO, ',', 1), q.IDAPNO)) AS apellido,
    TRIM(IF(LOCATE(',', q.IDAPNO) > 0, SUBSTRING(q.IDAPNO, LOCATE(',', q.IDAPNO) + 1), '')) AS nombre,
    fn_nv_fecha(q.IDFNAC)                                      AS fecha_nacimiento,
    fn_nv_entero(q.IDEDAD)                                     AS edad,
    IF(UPPER(LEFT(TRIM(q.IDSEXO), 1)) IN ('F', 'M'),
       UPPER(LEFT(TRIM(q.IDSEXO), 1)), '')                     AS sexo,

    NULL                                                       AS fevig,      -- en blanco hasta definir origen
    fn_nv_fecha(pa.A01A41)                                     AS febaja,
    IFNULL(TRIM(q.IDNIVE), '')                                 AS nivel,
    fn_nv_entero(q.IDGRAD)                                     AS grado,
    IFNULL(TRIM(q.IDDAGR), '')                                 AS agrupamiento,
    IFNULL(TRIM(q.IDDTRA), '')                                 AS tramo,
    -- 7.50 -> '7,5' ; 20.00 -> '20' ; 0/NULL -> ''  (formato de los ejemplos)
    IF(IFNULL(cp.compensacion, 0) = 0, '',
       REPLACE(TRIM(TRAILING '.' FROM TRIM(TRAILING '0' FROM
               CAST(cp.compensacion AS DECIMAL(10,2)))), '.', ','))  AS compensacion,

    -- Tipo de designación del último acto administrativo (sv_usrpp06.P06U80).
    -- Sin acto, el valor por defecto del vínculo en nv_map_vinculo.
    COALESCE(NULLIF(fe.tipo_designacion, ''), mv.tipo_designacion, '') AS tipo_designacion,
    50                                                         AS jurisdiccion,
    357                                                        AS saf,
    fn_nv_entero(q.IDPROG)                                     AS programa,
    fn_nv_entero(q.IDACTI)                                     AS actividad,

    -- info_cargo y funcion_ejecutiva llevan el mismo dato (sv_usrpq20.Q20Z89)
    IFNULL(cg.descripcion, '')                                 AS info_cargo,
    IFNULL(cg.descripcion, '')                                 AS funcion_ejecutiva,
    -- Nivel FE en romanos (si viene 1..6 se convierte, si ya viene I..VI queda)
    IFNULL(CASE
      WHEN nf.nivel_fe REGEXP '^[0-9]+$'
        THEN ELT(CAST(nf.nivel_fe AS UNSIGNED), 'I','II','III','IV','V','VI')
      ELSE LEFT(UPPER(nf.nivel_fe), 3)
    END, '')                                                   AS nivel_fe,
    IFNULL(fe.estado_fe, '')                                   AS estado_fe,
    -- desde_fe solo cuando el acto tiene estado de FE (P06J07); un acto
    -- que solo informa el tipo de designación no lleva fecha de FE.
    IF(IFNULL(fe.estado_fe, '') <> '', fe.desde_fe, NULL)      AS desde_fe,
    ''                                                         AS jefatura,   -- en blanco hasta definir origen

    IF(IFNULL(nv.adscripcion, 0) = 1, 'SI', 'NO')              AS adscripcion,
    IF(IFNULL(nv.comision, 0)    = 1, 'SI', 'NO')              AS comision,
    IF(IFNULL(nv.licencia, 0)    = 1, 'SI', 'NO')              AS licencia,
    -- dtpp / pnp: SI si el tipo de designación lo indica o si el vínculo
    -- está marcado así en nv_map_vinculo.
    IF(COALESCE(NULLIF(fe.tipo_designacion, ''), mv.tipo_designacion)
         = 'DESIGNACION TRANSITORIA EN PLANTA PERMANENTE'
       OR mv.dtpp = 'SI', 'SI', 'NO')                          AS dtpp,
    LEFT(IFNULL(es.escalafon, ''), 10)                         AS escalafon,
    IF(COALESCE(NULLIF(fe.tipo_designacion, ''), mv.tipo_designacion)
         = 'PLANTA NO PERMANENTE'
       OR mv.pnp = 'SI', 'SI', 'NO')                           AS pnp,
    'NO'                                                       AS proyd,

    IFNULL(TRIM(q.IDTIMY), '')                                 AS descrip_titulo,
    CASE
      WHEN UPPER(LEFT(TRIM(q.IDNIMY), 1)) IN ('D','G','M','P','S','T','U')
        THEN UPPER(LEFT(TRIM(q.IDNIMY), 1))
      WHEN UPPER(LEFT(TRIM(q.IDNIMY), 1)) = 'V' THEN 'U'      -- V = UNIVERSITARIO en SV
      ELSE 'X'                                                 -- X = SIN DATOS
    END                                                        AS descrip_nivel,
    fn_nv_fecha(q.IDTFEC)                                      AS fecha_titulo_mayor,

    'DEFINITIVO'                                               AS estado,
    'INTERNO'                                                  AS tipo_financiamiento,
    'PRUEBA'                                                   AS auditoria,

    fn_nv_entero(q.IDANTI)                                     AS antiguedad,
    -- Si IDRANT ya trae el texto esperado se usa; si no, se calcula de IDANTI
    CASE
      WHEN TRIM(q.IDRANT) IN ('ENTRE 0 Y 5','ENTRE 6 Y 10','ENTRE 11 Y 20',
                              'ENTRE 21 Y 30','MAS DE 30') THEN TRIM(q.IDRANT)
      WHEN fn_nv_entero(q.IDANTI) IS NULL THEN ''
      WHEN fn_nv_entero(q.IDANTI) <= 5  THEN 'ENTRE 0 Y 5'
      WHEN fn_nv_entero(q.IDANTI) <= 10 THEN 'ENTRE 6 Y 10'
      WHEN fn_nv_entero(q.IDANTI) <= 20 THEN 'ENTRE 11 Y 20'
      WHEN fn_nv_entero(q.IDANTI) <= 30 THEN 'ENTRE 21 Y 30'
      ELSE 'MAS DE 30'
    END                                                        AS rango_antiguedad,
    fn_nv_entero(q.IDAAME)                                     AS antiguedad_anos_mecon,
    fn_nv_entero(q.IDMMME)                                     AS antiguedad_meses_mecon,
    fn_nv_entero(q.IDAPOR)                                     AS anos_de_aporte,
    fn_nv_fecha(q.IDFING)                                      AS fecha_de_ingreso,
    NULL                                                       AS fecha_minima_nivel,       -- en blanco hasta definir origen
    NULL                                                       AS fecha_minima_nivel_grado, -- en blanco hasta definir origen

    -- nr_infinite_tabpdat2 WHERE TABCOD='CAR' AND TABITE=IDSICA
    -- (se ignoran ceros a la izquierda: '01' = 1). Sin descripción -> SIN_DATOS.
    COALESCE(sc.descripcion, 'SIN_DATOS')                      AS situacion_cargo,
    IFNULL(fc.funcion, '')                                     AS funcion_contratado,
    'SV3000'                                                   AS clave,
    'SV3000'                                                   AS origen,
    UPPER(TRIM(q.IDMAIL))                                      AS mail_laboral,
    fn_nv_hora(q.IDHODE, q.IDMIDE)                             AS horario_oficial_entrada,
    fn_nv_hora(q.IDHOHA, q.IDMIHA)                             AS horario_oficial_salida,
    'A000000000'                                               AS origen_info

  FROM qrydatosbi q
  LEFT JOIN nv_map_vinculo        mv ON mv.codigo  = TRIM(q.IDCVIN)
  LEFT JOIN sv_usrpa01            pa ON pa.A01A01  = q.IDLEGA
  LEFT JOIN tmp_nv_comp           cp ON cp.legajo  = q.IDLEGA
  LEFT JOIN tmp_nv_cargo          cg ON cg.legajo  = q.IDLEGA
  LEFT JOIN tmp_nv_nivfe          nf ON nf.legajo  = q.IDLEGA
  LEFT JOIN tmp_nv_fe             fe ON fe.legajo  = q.IDLEGA
  LEFT JOIN tmp_nv_func           fc ON fc.legajo  = q.IDLEGA
  LEFT JOIN tmp_nv_esc            es ON es.legajo  = q.IDLEGA
  LEFT JOIN tmp_nv_nov            nv ON nv.legajo  = q.IDLEGA
  LEFT JOIN tmp_nv_tab_car        sc ON sc.cod     = TRIM(LEADING '0' FROM TRIM(q.IDSICA))
  WHERE fn_nv_entero(q.IDDOCU) > 0                                   -- con documento
    AND (fn_nv_fecha(pa.A01A41) IS NULL                              -- sin baja o
         OR fn_nv_fecha(pa.A01A41) >= CURDATE())                     -- baja futura
    AND q.IDSICA > 0 AND q.IDSICA < 7                                -- situación de cargo activa
  ORDER BY q.IDLEGA DESC;

  SELECT COUNT(*) INTO v_nuevos   FROM nomina_vigente_nueva;
  SELECT COUNT(*) INTO v_actuales FROM nomina_vigente;
  SELECT COUNT(*) INTO v_sin_map
    FROM qrydatosbi q
    LEFT JOIN nv_map_vinculo mv ON mv.codigo = TRIM(q.IDCVIN)
   WHERE mv.codigo IS NULL
     AND q.IDSICA > 0 AND q.IDSICA < 7;

  -- ===== Controles antes de publicar ========================================
  IF v_nuevos = 0 THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'La carga no generó registros; se conserva la tabla vigente.';
  END IF;

  IF v_actuales > 0 AND v_nuevos < v_actuales * c_min_ratio THEN
    SET v_msg = CONCAT('La carga trae ', v_nuevos, ' registros contra ', v_actuales,
                       ' vigentes (menos del ', c_min_ratio * 100,
                       '%). Se conserva la tabla vigente.');
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
  END IF;

  -- ===== Publicación atómica =================================================
  DROP TABLE IF EXISTS nomina_vigente_anterior;
  RENAME TABLE nomina_vigente       TO nomina_vigente_anterior,
               nomina_vigente_nueva TO nomina_vigente;

  UPDATE nomina_vigente_log
     SET fin = NOW(), estado = 'OK',
         registros = v_nuevos, origen = v_origen,
         descartados = v_origen - v_nuevos,
         sin_mapeo_vin = v_sin_map,
         mensaje = IF(v_sin_map > 0,
                      CONCAT(v_sin_map, ' filas con IDCVIN sin equivalencia en nv_map_vinculo (empleabilidad OTROS, vinculacion = IDDVIN)'),
                      NULL)
   WHERE id = v_log_id;

  DROP TEMPORARY TABLE IF EXISTS tmp_nv_comp, tmp_nv_cargo_vig, tmp_nv_cargo_ult,
       tmp_nv_cargo, tmp_nv_nivfe,
       tmp_nv_tab_car, tmp_nv_tab_fe, tmp_nv_tab_fe2, tmp_nv_fe_ult, tmp_nv_fe, tmp_nv_func, tmp_nv_esc, tmp_nv_nov;
END$$

DELIMITER ;


-- -----------------------------------------------------------------------------
-- 5. Ejecución automática (DESACTIVADA: por ahora la carga es manual)
-- -----------------------------------------------------------------------------
--  Cuando se defina el horario, descomentar. Requiere event_scheduler = ON
--  (SET GLOBAL event_scheduler = ON; y event_scheduler=ON en my.cnf).
--  Debe correr después de que se actualice qrydatosbi y antes de que el
--  sistema externo lea la tabla.
--
-- CREATE EVENT ev_carga_nomina_vigente
--   ON SCHEDULE EVERY 1 DAY
--   STARTS TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '06:00:00')
--   ON COMPLETION PRESERVE
--   ENABLE
--   COMMENT 'Regenera milegajo.nomina_vigente para la interfase'
--   DO CALL sp_carga_nomina_vigente();

SET SQL_MODE = @OLD_SQL_MODE;

-- Ejecución manual:
--   CALL milegajo.sp_carga_nomina_vigente();
--   SELECT * FROM milegajo.nomina_vigente_log ORDER BY id DESC LIMIT 5;
