<?php

# Define extra libraries, they must be inside 'vendor' folder

return array(

    //'PHPExcel' => 'PHPExcel/Classes/PHPExcel.php'
    'fpdf' => 'vendor/fpdf/fpdf.php',

    # Administrador de Conceptos de Cálculo. Van en vendor (y no en app) para que el conversor
    # de sintaxis de Baradur no las modifique: ya son compatibles con PHP 5.1.6 y el conversor
    # rompe las expresiones regulares (toma los [...] como arrays).
    'Cc' => 'vendor/conceptos/Cc.php',
    'ConceptosCatalogo' => 'vendor/conceptos/ConceptosCatalogo.php',
    'OperadorCodec' => 'vendor/conceptos/OperadorCodec.php',
    'FormulaValidador' => 'vendor/conceptos/FormulaValidador.php',
    'ConceptosRepositorio' => 'vendor/conceptos/ConceptosRepositorio.php',
    'ConceptosServicio' => 'vendor/conceptos/ConceptosServicio.php'

);
