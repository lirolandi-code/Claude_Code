<?php

/*
 * Punto de entrada del Administrador de Conceptos de Cálculo.
 * El proyecto está en /var/www/conceptos (dos niveles arriba de esta carpeta).
 */

# Sesión propia, separada de la autogestión: el ingreso a una no abre la otra.
session_name('CONCEPTOS');

# Application core (mandatory)
require_once(dirname(__FILE__) . '/../../conceptos/vendor/baradur/Core.php');

session_start();

# Start the Application
App::start();
