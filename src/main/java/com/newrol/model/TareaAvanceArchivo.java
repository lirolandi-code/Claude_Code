package com.newrol.model;

import javax.persistence.*;

@Entity
@Table(name = "tarea_avance_archivo")
public class TareaAvanceArchivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "avance_id", nullable = false)
    private Long avanceId;

    @Column(name = "archivo_nombre", nullable = false)
    private String archivoNombre;

    @Column(name = "archivo_ruta", nullable = false, length = 1000)
    private String archivoRuta;

    @Column(name = "documento_id")
    private Integer documentoId;

    public Integer getDocumentoId() {
        return documentoId;
    }

    public void setDocumentoId(Integer documentoId) {
        this.documentoId = documentoId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAvanceId() {
        return avanceId;
    }

    public void setAvanceId(Long avanceId) {
        this.avanceId = avanceId;
    }

    public String getArchivoNombre() {
        return archivoNombre;
    }

    public void setArchivoNombre(String archivoNombre) {
        this.archivoNombre = archivoNombre;
    }

    public String getArchivoRuta() {
        return archivoRuta;
    }

    public void setArchivoRuta(String archivoRuta) {
        this.archivoRuta = archivoRuta;
    }
}
