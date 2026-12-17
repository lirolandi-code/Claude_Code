-- nomina_vigente - paso 2 de 3: funciones
-- Generado desde 01_nomina_vigente_carga.sql: no editar a mano.
-- phpMyAdmin: escribir  //  en el campo "Delimitador" antes de ejecutar.

USE milegajo//

SET SQL_MODE = 'NO_ENGINE_SUBSTITUTION'//

DROP FUNCTION IF EXISTS fn_nv_fecha//

DROP FUNCTION IF EXISTS fn_nv_entero//

DROP FUNCTION IF EXISTS fn_nv_hora//

DROP FUNCTION IF EXISTS fn_nv_apnom_norm//

DROP FUNCTION IF EXISTS fn_nv_apellido//

DROP FUNCTION IF EXISTS fn_nv_nombre//

CREATE FUNCTION fn_nv_fecha(p VARCHAR(30)) RETURNS DATE
DETERMINISTIC NO SQL
BEGIN
  DECLARE v VARCHAR(30);
  DECLARE d DATE;
  SET v = TRIM(p);
  IF CHAR_LENGTH(v) = 7 AND LEFT(v, 1) IN ('1', '2') AND v REGEXP '^[0-9]+$' THEN
    SET d = STR_TO_DATE(CONCAT(18 + LEFT(v, 1), SUBSTRING(v, 2)), '%Y%m%d');
    IF d IS NOT NULL THEN RETURN d; END IF;
  END IF;
  IF v IS NULL OR v = '' OR v REGEXP '^[0 /:.-]+$' THEN
    RETURN NULL;
  END IF;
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
END//

CREATE FUNCTION fn_nv_entero(p VARCHAR(30)) RETURNS INT
DETERMINISTIC NO SQL
BEGIN
  DECLARE v VARCHAR(30);
  SET v = TRIM(p);
  IF v IS NULL OR v = '' OR v NOT REGEXP '^-?[0-9]+([.,][0-9]+)?$' THEN
    RETURN NULL;
  END IF;
  RETURN CAST(REPLACE(v, ',', '.') AS DECIMAL(12,2));
END//

CREATE FUNCTION fn_nv_hora(p_hora VARCHAR(10), p_min VARCHAR(10)) RETURNS TIME
DETERMINISTIC NO SQL
BEGIN
  DECLARE h INT;
  DECLARE m INT;
  SET h = fn_nv_entero(p_hora);
  SET m = IFNULL(fn_nv_entero(p_min), 0);
  IF h IS NULL OR h < 0 OR h > 24 OR m < 0 OR m > 59 OR (h = 24 AND m > 0) THEN
    RETURN NULL;
  END IF;
  RETURN MAKETIME(h, m, 0);
END//

CREATE FUNCTION fn_nv_apnom_norm(p VARCHAR(250)) RETURNS VARCHAR(250)
DETERMINISTIC NO SQL
BEGIN
  DECLARE v VARCHAR(250);
  SET v = UPPER(TRIM(IFNULL(p, '')));
  WHILE LOCATE('  ', v) > 0 DO
    SET v = REPLACE(v, '  ', ' ');
  END WHILE;
  RETURN v;
END//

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
END//

CREATE FUNCTION fn_nv_nombre(p_apnom VARCHAR(250), p_mail VARCHAR(250)) RETURNS VARCHAR(250)
DETERMINISTIC NO SQL
BEGIN
  DECLARE v VARCHAR(250);
  SET v = fn_nv_apnom_norm(p_apnom);
  IF LOCATE(',', v) > 0 THEN RETURN TRIM(SUBSTRING(v, LOCATE(',', v) + 1)); END IF;
  RETURN TRIM(SUBSTRING(v, CHAR_LENGTH(fn_nv_apellido(p_apnom, p_mail)) + 1));
END//

