<?php

class Seccion extends Model
{
    public $timestamps = false;

    protected $primaryKey = 'id';

    protected $table = 'seccionesnovedad';

    protected $connection = 'novedadespasos';
}
