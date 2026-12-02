-- Equipe · íconos de los menús
-- Base: la misma de las tablas menues y portales (novedadespasos).
-- Tabla aparte: no modifica la tabla menues ni nada de lo que la usa.
-- Un menú sin fila en esta tabla usa el ícono que Equipe elige por su nombre.

CREATE TABLE IF NOT EXISTS menues_iconos (
  id_menu INT NOT NULL,            -- menues.id
  icono   VARCHAR(40) NOT NULL,    -- nombre del ícono de Equipe (folder, users, clock, ...)
  PRIMARY KEY (id_menu)
) DEFAULT CHARSET=utf8;

-- Opcional, solo si menues y menues_iconos son InnoDB: borra el ícono al borrar el menú.
-- ALTER TABLE menues_iconos
--   ADD CONSTRAINT fk_menues_iconos_menu FOREIGN KEY (id_menu) REFERENCES menues (id) ON DELETE CASCADE;

-- Para ver los íconos cargados:
-- SELECT m.id, m.nombre, i.icono FROM menues m LEFT JOIN menues_iconos i ON i.id_menu = m.id ORDER BY m.nombre;

-- Para volver al ícono automático de un menú:
-- DELETE FROM menues_iconos WHERE id_menu = <id del menú>;
