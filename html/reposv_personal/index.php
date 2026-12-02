<?php

#session_destroy();

# Application core (mandatory)
require_once('../../reposv_personal/vendor/baradur/Core.php');

try {
    session_start();
} catch (MissingClassException $e) {
    // Omitimos la clase, posiblemente sea de otra app
}

#ini_set('display_errors', 1);
#ini_set('display_startup_errors', 1);
#error_reporting(E_ALL);


# Start the Application
App::start();


