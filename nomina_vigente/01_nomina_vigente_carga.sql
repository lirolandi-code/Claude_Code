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
--
--  CÓMO EJECUTARLO: todas las sentencias terminan en $$ (no hay comandos
--  DELIMITER, que phpMyAdmin 2.x no interpreta bien).
--    * phpMyAdmin, solapa SQL: pegar el script y poner $$ en el campo
--      "Delimitador" antes de ejecutar.
--    * Línea de comandos:  mysql --delimiter='$$' -u USUARIO -p milegajo < 01_nomina_vigente_carga.sql
-- =============================================================================

USE milegajo$$

-- Las rutinas guardan el sql_mode con el que se crean. Se crean sin modo
-- estricto para que una fecha o número mal cargado en el origen termine en
-- NULL en lugar de abortar la carga completa.
SET @OLD_SQL_MODE = @@SQL_MODE$$
SET SQL_MODE = 'NO_ENGINE_SUBSTITUTION'$$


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
) ENGINE=MyISAM DEFAULT CHARSET=latin1$$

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
  ('ADS','ADSCRIPTOS',                          'AGENTES EXTERNOS','AGENTES EXTERNOS','','NO','NO')$$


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
) ENGINE=MyISAM DEFAULT CHARSET=latin1$$


-- -----------------------------------------------------------------------------
-- 3. Funciones de conversión
-- -----------------------------------------------------------------------------
DROP FUNCTION IF EXISTS fn_nv_fecha$$
DROP FUNCTION IF EXISTS fn_nv_entero$$
DROP FUNCTION IF EXISTS fn_nv_hora$$
DROP FUNCTION IF EXISTS fn_nv_apnom_norm$$
DROP FUNCTION IF EXISTS fn_nv_apellido$$
DROP FUNCTION IF EXISTS fn_nv_nombre$$


-- Convierte a DATE los formatos de fecha que aparecen en SV3000 / AS400.
-- Vacío, cero o fecha inválida -> NULL. Formatos reconocidos:
--   DATE / DATETIME / 'AAAA-MM-DD' / 'AAAA/MM/DD' / 'AAAA.MM.DD'
--   'DD/MM/AAAA', 'DD-MM-AAAA', 'DD.MM.AAAA' (día y mes de 1 o 2 dígitos)
--   'DD/MM/AA' (AA > año actual -> 19AA)
--   8 dígitos: AAAAMMDD, o DDMMAAAA si no es una AAAAMMDD válida
--   7 dígitos: CAAMMDD de SV3000, siglo = 18 + C:
--                1 = 19xx (1650211 = 1965-02-11)
--                2 = 20xx (2260719 = 2026-07-19)
--              o DMMAAAA (DDMMAAAA que perdió el cero inicial)
--   6 dígitos: AAMMDD con siglo 19 (650211 = 1965-02-11)
--   Numéricos con decimales ('19650211.00') se toman sin la parte decimal.
CREATE FUNCTION fn_nv_fecha(p VARCHAR(30)) RETURNS DATE
DETERMINISTIC NO SQL
BEGIN
  DECLARE v VARCHAR(30);
  DECLARE d DATE;
  SET v = TRIM(p);
  -- Camino rápido para el formato habitual de SV3000: CYYMMDD (7 dígitos)
  IF CHAR_LENGTH(v) = 7 AND LEFT(v, 1) IN ('1', '2') AND v REGEXP '^[0-9]+$' THEN
    SET d = STR_TO_DATE(CONCAT(18 + LEFT(v, 1), SUBSTRING(v, 2)), '%Y%m%d');
    IF d IS NOT NULL THEN RETURN d; END IF;
  END IF;
  IF v IS NULL OR v = '' OR v REGEXP '^[0 /:.-]+$' THEN
    RETURN NULL;
  END IF;
  -- número con decimales en cero: 19650211.00 -> 19650211
  IF v REGEXP '^[0-9]+[.,]0+$' THEN
    SET v = SUBSTRING_INDEX(REPLACE(v, ',', '.'), '.', 1);
  END IF;

  IF v REGEXP '^[0-9]{4}[-/.][0-9]{1,2}[-/.][0-9]{1,2}' THEN
    SET d = STR_TO_DATE(REPLACE(REPLACE(SUBSTRING_INDEX(v, ' ', 1), '/', '-'), '.', '-'), '%Y-%m-%d');
  ELSEIF v REGEXP '^[0-9]{1,2}[-/.][0-9]{1,2}[-/.][0-9]{4}' THEN
    SET d = STR_TO_DATE(REPLACE(REPLACE(SUBSTRING_INDEX(v, ' ', 1), '-', '/'), '.', '/'), '%d/%m/%Y');
  ELSEIF v REGEXP '^[0-9]{1,2}[-/.][0-9]{1,2}[-/.][0-9]{2}$' THEN
    SET d = STR_TO_DATE(REPLACE(REPLACE(v, '-', '/'), '.', '/'), '%d/%m/%y');
    IF d > CURDATE() THEN SET d = d - INTERVAL 100 YEAR; END IF;
  ELSEIF v REGEXP '^[0-9]{8}$' THEN
    SET d = STR_TO_DATE(v, '%Y%m%d');
    IF d IS NULL OR YEAR(d) < 1850 THEN SET d = STR_TO_DATE(v, '%d%m%Y'); END IF;
  ELSEIF v REGEXP '^[12][0-9]{6}$' THEN
    SET d = STR_TO_DATE(CONCAT(18 + LEFT(v, 1), SUBSTRING(v, 2)), '%Y%m%d');
    IF d IS NULL THEN SET d = STR_TO_DATE(CONCAT('0', v), '%d%m%Y'); END IF;
  ELSEIF v REGEXP '^[0-9]{7}$' THEN
    SET d = STR_TO_DATE(CONCAT('0', v), '%d%m%Y');
  ELSEIF v REGEXP '^[0-9]{6}$' THEN
    SET d = STR_TO_DATE(CONCAT('19', v), '%Y%m%d');
  END IF;

  IF d IS NULL OR YEAR(d) < 1850 OR YEAR(d) > 2200 THEN
    RETURN NULL;
  END IF;
  RETURN d;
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


-- Normaliza "Apellido y Nombre": mayúsculas, sin espacios dobles.
CREATE FUNCTION fn_nv_apnom_norm(p VARCHAR(250)) RETURNS VARCHAR(250)
DETERMINISTIC NO SQL
BEGIN
  DECLARE v VARCHAR(250);
  SET v = UPPER(TRIM(IFNULL(p, '')));
  WHILE LOCATE('  ', v) > 0 DO
    SET v = REPLACE(v, '  ', ' ');
  END WHILE;
  RETURN v;
END$$

-- Devuelve el APELLIDO de un "Apellido y Nombre" guardado en un solo campo
-- (sv_usrpa01.A01A02). Criterios, en orden:
--   1. Si tiene coma: lo que está antes de la coma.
--   2. Mail laboral: el usuario del mail es la inicial del nombre + el
--      apellido sin espacios (VCASTRO@ -> CASTRO). Se prueba cortando el
--      texto en cada espacio hasta encontrar el corte que coincide, lo que
--      resuelve apellidos compuestos (GARCIA LOPEZ JUAN con mail JGARCIALOPEZ
--      o JGARCIA).
--   3. Sin coincidencia: la primera palabra, sumando las partículas
--      DE / DEL / LA / LOS / DI / VAN ... (DE LA FUENTE JUAN -> DE LA FUENTE).
--   Siempre deja al menos una palabra para el nombre.
CREATE FUNCTION fn_nv_apellido(p_apnom VARCHAR(250), p_mail VARCHAR(250)) RETURNS VARCHAR(250)
DETERMINISTIC NO SQL
BEGIN
  DECLARE v    VARCHAR(250);
  DECLARE usr  VARCHAR(250);
  DECLARE ap   VARCHAR(250);
  DECLARE nom  VARCHAR(250);
  DECLARE w    VARCHAR(100);
  DECLARE n    INT;
  DECLARE k    INT;

  SET v = fn_nv_apnom_norm(p_apnom);
  IF v = '' THEN RETURN ''; END IF;
  IF LOCATE(',', v) > 0 THEN RETURN TRIM(SUBSTRING_INDEX(v, ',', 1)); END IF;

  SET n = CHAR_LENGTH(v) - CHAR_LENGTH(REPLACE(v, ' ', '')) + 1;
  IF n = 1 THEN RETURN v; END IF;

  -- 2. Por mail (se ignoran números finales: JPEREZ2@ -> JPEREZ)
  SET usr = UPPER(TRIM(SUBSTRING_INDEX(IFNULL(p_mail, ''), '@', 1)));
  WHILE usr <> '' AND RIGHT(usr, 1) REGEXP '[0-9]' DO
    SET usr = LEFT(usr, CHAR_LENGTH(usr) - 1);
  END WHILE;
  SET usr = REPLACE(REPLACE(REPLACE(usr, '.', ''), '_', ''), '-', '');
  IF usr <> '' THEN
    SET k = 1;
    WHILE k < n DO
      SET ap  = SUBSTRING_INDEX(v, ' ', k);
      SET nom = TRIM(SUBSTRING(v, CHAR_LENGTH(ap) + 2));
      IF usr = REPLACE(REPLACE(REPLACE(CONCAT(LEFT(nom, 1), ap), ' ', ''), '''', ''), 'Ñ', 'N') THEN
        RETURN ap;
      END IF;
      SET k = k + 1;
    END WHILE;
    -- 2b. Mail armado solo con el primer apellido (JGARCIA@ para
    --     GARCIA LOPEZ JUAN): se busca el corte donde el nombre empieza con
    --     la inicial del mail.
    SET k = 2;
    WHILE k < n DO
      SET ap  = SUBSTRING_INDEX(v, ' ', k);
      SET nom = TRIM(SUBSTRING(v, CHAR_LENGTH(ap) + 2));
      IF usr = REPLACE(REPLACE(CONCAT(LEFT(nom, 1), SUBSTRING_INDEX(ap, ' ', 1)), '''', ''), 'Ñ', 'N') THEN
        RETURN ap;
      END IF;
      SET k = k + 1;
    END WHILE;
  END IF;

  -- 3. Primera palabra + partículas
  SET k  = 1;
  SET ap = SUBSTRING_INDEX(v, ' ', 1);
  SET w  = ap;
  WHILE k < n - 1 AND w IN ('DE','DEL','LA','LAS','LOS','DI','DA','DAL','DOS','DU',
                            'VAN','VON','MAC','MC','SAN','SANTA','DELLA','DALLA','LE','LO') DO
    SET k  = k + 1;
    SET w  = SUBSTRING_INDEX(SUBSTRING_INDEX(v, ' ', k), ' ', -1);
    SET ap = CONCAT(ap, ' ', w);
  END WHILE;
  RETURN ap;
END$$

-- Devuelve el NOMBRE: lo que queda después del apellido.
CREATE FUNCTION fn_nv_nombre(p_apnom VARCHAR(250), p_mail VARCHAR(250)) RETURNS VARCHAR(250)
DETERMINISTIC NO SQL
BEGIN
  DECLARE v VARCHAR(250);
  SET v = fn_nv_apnom_norm(p_apnom);
  IF LOCATE(',', v) > 0 THEN RETURN TRIM(SUBSTRING(v, LOCATE(',', v) + 1)); END IF;
  RETURN TRIM(SUBSTRING(v, CHAR_LENGTH(fn_nv_apellido(p_apnom, p_mail)) + 1));
END$$



-- -----------------------------------------------------------------------------
-- 4. Procedimiento de carga
-- -----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_carga_nomina_vigente$$


CREATE PROCEDURE sp_carga_nomina_vigente()
BEGIN
  -- ===== Parámetros ==========================================================
  -- TABCOD de nr_infinite_tabpdat2 con la descripción de situación de cargo
  -- (TABITE = qrydatosbi.IDSICA).
  DECLARE c_tabcod_sit_cargo VARCHAR(10) DEFAULT 'CAR';
  -- TABCOD con la descripción del cargo (TABITE = sv_usrpq20.Q20Z89).
  DECLARE c_tabcod_cargo VARCHAR(10) DEFAULT 'CCA';
  -- TABCOD de nr_infinite_tabpdat2 con la descripción del acto
  -- administrativo (TABITE = sv_usrpp06.P06U80).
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

  -- Compensación (sv_usrpr16.R16F61): código de nivel (U = 20, T = 10)
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_comp;
  CREATE TEMPORARY TABLE tmp_nv_comp (KEY (legajo)) ENGINE=MyISAM AS
    SELECT R16A01 AS legajo, MAX(UPPER(TRIM(R16F61))) AS codigo
      FROM sv_usrpr16
     GROUP BY R16A01;

  -- Info cargo / función ejecutiva: cargo vigente hoy en sv_usrpq20.
  -- Q20Z89 es el código del cargo; la descripción está en
  -- nr_infinite_tabpdat2 WHERE TABCOD='CCA' AND TABITE=Q20Z89.
  -- Cargo vigente = sin fecha hasta (Q20D86 vacía o en cero).
  -- Si hay más de uno abierto se toma el de fecha desde (Q20D85) más reciente.
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_tab_cca;
  CREATE TEMPORARY TABLE tmp_nv_tab_cca (KEY (cod)) ENGINE=MyISAM AS
    SELECT TRIM(LEADING '0' FROM TRIM(TABITE)) AS cod, MAX(TRIM(TABNOM)) AS descripcion
      FROM nr_infinite_tabpdat2
     WHERE TABCOD = c_tabcod_cargo
     GROUP BY TRIM(LEADING '0' FROM TRIM(TABITE));

  DROP TEMPORARY TABLE IF EXISTS tmp_nv_cargo_vig;
  CREATE TEMPORARY TABLE tmp_nv_cargo_vig (KEY (legajo, desde)) ENGINE=MyISAM AS
    SELECT c.Q20A01 AS legajo, fn_nv_fecha(c.Q20D85) AS desde, t.descripcion
      FROM sv_usrpq20 c
      JOIN tmp_nv_tab_cca t ON t.cod = TRIM(LEADING '0' FROM TRIM(c.Q20Z89))
     WHERE TRIM(IFNULL(c.Q20Z89, '')) NOT IN ('', '0')
       AND TRIM(IFNULL(c.Q20D86, '')) REGEXP '^[0 /:.-]*$';

  DROP TEMPORARY TABLE IF EXISTS tmp_nv_cargo_ult;
  CREATE TEMPORARY TABLE tmp_nv_cargo_ult (KEY (legajo, desde)) ENGINE=MyISAM AS
    SELECT legajo, MAX(desde) AS desde
      FROM tmp_nv_cargo_vig
     GROUP BY legajo;

  DROP TEMPORARY TABLE IF EXISTS tmp_nv_cargo;
  CREATE TEMPORARY TABLE tmp_nv_cargo (KEY (legajo)) ENGINE=MyISAM AS
    SELECT u.legajo, MAX(v.descripcion) AS descripcion
      FROM tmp_nv_cargo_ult u
      JOIN tmp_nv_cargo_vig v ON v.legajo = u.legajo AND v.desde <=> u.desde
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

  -- Último acto administrativo de cada legajo: registro de sv_usrpp06 con
  -- P06D08 <> 0 y la fecha P06U47 más reciente. Su código P06U80 se describe
  -- con nr_infinite_tabpdat2 WHERE TABCOD='ASU' AND TABITE=P06U80.
  -- De este acto salen estado_fe, desde_fe (= P06U47) y tipo_designacion.
  -- El último acto se elige por el valor original de P06U47: en el formato
  -- CYYMMDD de SV3000 (7 dígitos, siglo adelante) el orden del valor es el
  -- mismo que el de la fecha, y así se usa el índice sin convertir cada
  -- fila. Solo se convierte a DATE la fecha del acto elegido.
  DROP TEMPORARY TABLE IF EXISTS tmp_nv_fe_ult;
  CREATE TEMPORARY TABLE tmp_nv_fe_ult (KEY (legajo, desde_raw)) ENGINE=MyISAM AS
    SELECT P06A01 AS legajo, MAX(P06U47) AS desde_raw
      FROM sv_usrpp06
     WHERE P06D08 <> 0
     GROUP BY P06A01;

  DROP TEMPORARY TABLE IF EXISTS tmp_nv_fe;
  CREATE TEMPORARY TABLE tmp_nv_fe (KEY (legajo)) ENGINE=MyISAM AS
    SELECT u.legajo,
           fn_nv_fecha(u.desde_raw)                      AS desde_fe,
           MAX(COALESCE(t.descripcion, TRIM(p.P06U80)))  AS descripcion
      FROM tmp_nv_fe_ult u
      JOIN sv_usrpp06 p
        ON p.P06A01 = u.legajo AND p.P06U47 = u.desde_raw AND p.P06D08 <> 0
      LEFT JOIN tmp_nv_tab_fe t
        ON t.cod = TRIM(LEADING '0' FROM TRIM(p.P06U80))
     GROUP BY u.legajo, u.desde_raw;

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
    -- Sin dependencia presupuestaria se informa la física
    LEFT(COALESCE(NULLIF(TRIM(q.IDCDEP), ''), TRIM(q.IDCDES)), 10),
    IF(IFNULL(TRIM(q.IDCDEP), '') = '', TRIM(q.IDDDES), TRIM(q.IDDDEP)),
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
           AND IFNULL(TRIM(nf.nivel_fe), '') NOT IN ('', '0')
           AND fe.descripcion LIKE 'ASIGNACION DE FUNCIONES%'
        THEN 'ASIGNACION DE FUNCIONES'
      WHEN mv.vinculacion = 'PLANTA PERMANENTE'
           AND IFNULL(TRIM(nf.nivel_fe), '') NOT IN ('', '0')
           AND fe.descripcion = 'SIN ESTABILIDAD'
        THEN 'DESIGNACION PERMANENTE CON RESERVA PP'
      -- Código sin equivalencia: se usa la descripción del vínculo (IDDVIN)
      ELSE LEFT(COALESCE(mv.vinculacion, NULLIF(TRIM(q.IDDVIN), ''), 'OTROS'), 250)
    END                                                        AS vinculacion,
    'DNI'                                                      AS tipo_doc,
    LEFT(CAST(fn_nv_entero(q.IDDOCU) AS CHAR), 8)              AS numdoc,
    LEFT(REPLACE(REPLACE(REPLACE(TRIM(q.IDCUIL), '-', ''), '/', ''), ' ', ''), 11) AS cuil,

    -- sv_usrpa01.A01A02 guarda "Apellido y Nombre" junto; se separa con el
    -- mail laboral como guía (ver fn_nv_apellido). Sin A01A02 se usa IDAPNO.
    fn_nv_apellido(COALESCE(NULLIF(TRIM(pa.A01A02), ''), q.IDAPNO), q.IDMAIL) AS apellido,
    fn_nv_nombre  (COALESCE(NULLIF(TRIM(pa.A01A02), ''), q.IDAPNO), q.IDMAIL) AS nombre,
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
    -- R16F61: U = 20, T = 10. Ley Marco sin compensación cargada cobra 7,5.
    CASE cp.codigo
      WHEN 'U' THEN '20'
      WHEN 'T' THEN '10'
      ELSE IF(mv.empleabilidad = 'LEY MARCO', '7,5', '')
    END                                                        AS compensacion,

    -- Tipo de designación del último acto administrativo (sv_usrpp06.P06U80).
    -- Sin acto, el valor por defecto del vínculo en nv_map_vinculo.
    COALESCE(NULLIF(fe.descripcion, ''), mv.tipo_designacion, '') AS tipo_designacion,
    50                                                         AS jurisdiccion,
    357                                                        AS saf,
    fn_nv_entero(q.IDPROG)                                     AS programa,
    fn_nv_entero(q.IDACTI)                                     AS actividad,

    -- info_cargo y funcion_ejecutiva llevan el mismo dato: descripción (CCA)
    -- del cargo vigente de sv_usrpq20
    IFNULL(cg.descripcion, '')                                 AS info_cargo,
    IFNULL(cg.descripcion, '')                                 AS funcion_ejecutiva,
    -- Nivel FE en romanos (si viene 1..6 se convierte, si ya viene I..VI queda)
    IFNULL(CASE
      WHEN nf.nivel_fe REGEXP '^[0-9]+$'
        THEN ELT(CAST(nf.nivel_fe AS UNSIGNED), 'I','II','III','IV','V','VI')
      ELSE LEFT(UPPER(nf.nivel_fe), 3)
    END, '')                                                   AS nivel_fe,
    -- estado_fe / desde_fe solo para agentes con función ejecutiva
    -- (nivel_fe informado), como en los registros de ejemplo.
    IF(IFNULL(TRIM(nf.nivel_fe), '') NOT IN ('', '0'),
       IFNULL(fe.descripcion, ''), '')                         AS estado_fe,
    IF(IFNULL(TRIM(nf.nivel_fe), '') NOT IN ('', '0'),
       fe.desde_fe, NULL)                                      AS desde_fe,
    ''                                                         AS jefatura,   -- en blanco hasta definir origen

    IF(IFNULL(nv.adscripcion, 0) = 1, 'SI', 'NO')              AS adscripcion,
    IF(IFNULL(nv.comision, 0)    = 1, 'SI', 'NO')              AS comision,
    IF(IFNULL(nv.licencia, 0)    = 1, 'SI', 'NO')              AS licencia,
    -- dtpp / pnp: SI si el tipo de designación lo indica o si el vínculo
    -- está marcado así en nv_map_vinculo.
    IF(COALESCE(NULLIF(fe.descripcion, ''), mv.tipo_designacion)
         = 'DESIGNACION TRANSITORIA EN PLANTA PERMANENTE'
       OR mv.dtpp = 'SI', 'SI', 'NO')                          AS dtpp,
    LEFT(IFNULL(es.escalafon, ''), 10)                         AS escalafon,
    IF(COALESCE(NULLIF(fe.descripcion, ''), mv.tipo_designacion)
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
    -- El sistema destino llama ACTIVO a lo que en SV3000 es NORMAL.
    COALESCE(REPLACE(sc.descripcion, 'NORMAL', 'ACTIVO'), 'SIN_DATOS') AS situacion_cargo,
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

  DROP TEMPORARY TABLE IF EXISTS tmp_nv_comp, tmp_nv_tab_cca, tmp_nv_cargo_vig, tmp_nv_cargo_ult,
       tmp_nv_cargo, tmp_nv_nivfe,
       tmp_nv_tab_car, tmp_nv_tab_fe, tmp_nv_fe_ult, tmp_nv_fe, tmp_nv_func, tmp_nv_esc, tmp_nv_nov;
END$$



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

SET SQL_MODE = @OLD_SQL_MODE$$

-- Ejecución manual:
--   CALL milegajo.sp_carga_nomina_vigente();
--   SELECT * FROM milegajo.nomina_vigente_log ORDER BY id DESC LIMIT 5;
