<?php

class MensajeUsuario extends Mailable
{
    use Queueable, SerializesModels;

    public $datos;

    public function __construct($datos)
    {
        $this->datos = $datos;
    }

    public function envelope(): Envelope
    {
        $asunto = isset($this->datos['asunto']) ? $this->datos['asunto'] : 'Nuevo Mensaje';

        dd(new Envelope($asunto));

        return new Envelope($asunto);
    }

    public function content(): Content
    {
        return new Content('mail.mensaje');
    }
}