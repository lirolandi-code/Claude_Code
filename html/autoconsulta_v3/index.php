<?php

#session_destroy();

# Application core (mandatory)
require_once('../../autoconsulta_v3/vendor/baradur/Core.php');

#ini_set('display_errors', true);
#error_reporting(E_ALL + E_NOTICE);

try {
    session_start();
} catch (MissingClassException $e) {
    // Omitimos la clase, posiblemente sea de otra app
}

# Start the Application
App::start();


