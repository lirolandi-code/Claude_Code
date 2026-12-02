<?php

class User //extends Model
{
    public $username;
    public $password;

    protected $rememberTokenName = 'token';


    public function __construct($datos)
    {
        $this->username = $datos['username'];
        $this->password = $datos['password'];
    }

    public function __set($name, $value)
    {
        $name = str_replace('"', '', $name);
        $this->$name = $value;
    }


    public function getAuthPassword()
    {
        return $this->password;
    }

    public function getRememberTokenName()
    {
        return $this->rememberTokenName;
    }

    public function save()
    {
        $_SESSION['reposv_personal_token'] = $this->token;
    }

    public function unsetAttribute($attribute)
    {
        $this->$attribute = null;
    }

    public function getAuthIdentifier()
    {
        return $this;
    }

    /* public function isAdmin() : Attribute
    {
        return new Attribute(
            get: fn() => $this->roles->pluck('name')->contains('Administrador')
        );
    } */

    /* public function getImageAttribute() 
    {
        if (Storage::exists('users/'.$this->username.'.jpg'))
            return asset('storage/users/' . $this->username . '.jpg');

        return asset('storage/users/default.png');
    } */

    /* public function roles()
    {
        return $this->belongsToMany(Role::class);
    } */
}
