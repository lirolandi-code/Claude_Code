-- nomina_vigente - paso 1 de 3: tablas auxiliares
-- Generado desde 01_nomina_vigente_carga.sql: no editar a mano.
-- phpMyAdmin: dejar el campo "Delimitador" en  ;

USE milegajo;

CREATE TABLE IF NOT EXISTS nv_map_vinculo (
  codigo            varchar(10)  NOT NULL,
  descripcion_sv    varchar(250) DEFAULT NULL,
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

CREATE TABLE IF NOT EXISTS nomina_vigente_log (
  id            int(11)      NOT NULL AUTO_INCREMENT,
  inicio        datetime     NOT NULL,
  fin           datetime     DEFAULT NULL,
  estado        varchar(10)  NOT NULL,
  registros     int(11)      DEFAULT NULL,
  origen        int(11)      DEFAULT NULL,
  descartados   int(11)      DEFAULT NULL,
  sin_mapeo_vin int(11)      DEFAULT NULL,
  mensaje       varchar(500) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;

