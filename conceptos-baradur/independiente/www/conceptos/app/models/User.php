<?php

/**
 * Usuario con sesión. El ingreso valida contra el Active Directory (igual que la autogestión)
 * y guarda en la sesión un User "virtual" con Usuarios, dni, nombre y email.
 */
class User extends Authenticatable
{
    use HasFeatures, Notifiable;

    protected $table = 'Usuariosweb';

    protected $primaryKey = 'Usuarios';

    public $timestamps = false;

    protected $hidden = array('Contrasena');

    public function getAuthPassword()
    {
        return $this->Contrasena;
    }
}
