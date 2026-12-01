package com.newrol.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.newrol.model.Documento;
import com.newrol.utils.ArchivoGuardado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ArchivoService {

    @Autowired
    private ServiceDocumento documentoService;


    public ArchivoGuardado guardarArchivo(
            MultipartFile file,
            String directorio,
            String descripcion)
            throws IOException {

        String fileName =
                file.getOriginalFilename();


        /*
         * 1. Creamos el Documento.
         */
        Documento documento =
                new Documento();

        documento.setNombre(
                fileName
        );

        documento.setDescripcion(
                descripcion
        );

        documento.setUbicacion(
                directorio
        );

        documentoService.saveOrUpdate(
                documento
        );


        /*
         * 2. Construimos la ruta física.
         */
        String rutaArchivo =
                directorio
                        + "\\"
                        + documento.getId()
                        + fileName;


        /*
         * 3. Guardamos el archivo.
         */
        Path path =
                Paths.get(
                        rutaArchivo
                );

        Files.write(
                path,
                file.getBytes()
        );


        /*
         * 4. Devolvemos los datos necesarios.
         */
        ArchivoGuardado resultado =
                new ArchivoGuardado();

        resultado.setDocumentoId(
                documento.getId()
        );

        resultado.setNombre(
                fileName
        );

        resultado.setRuta(
                rutaArchivo
        );


        return resultado;
    }
}
