<?php

class Fotos extends Model
{
    public $timestamps = false;

    protected $primaryKey = 'id';

    protected $table = 'fotos';

    protected $connection = 'novedadespasos';

}
