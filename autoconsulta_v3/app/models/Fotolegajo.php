<?php

class Fotolegajo extends Model
{
    public $timestamps = false;

    protected $primaryKey = 'id';

    protected $table = 'legajofotos';

    protected $connection = 'novedadespasos';


    public function fotos()
    {
        return $this->hasOne(Fotos::class, 'Id', 'IdFoto');
    }
}
