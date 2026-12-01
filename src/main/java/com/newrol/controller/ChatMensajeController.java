package com.newrol.controller;

import com.newrol.form.ChatDifusionForm;
import com.newrol.form.VariablesEnum;
import com.newrol.model.ChatMensaje;
import com.newrol.services.ChatMensajeService;
import com.newrol.services.ServiceDocumento;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.newrol.model.Documento;
import com.newrol.manager.VariablesManager;
import com.newrol.form.VariableForm;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.Iterator;
import java.util.Date;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/chat")
public class ChatMensajeController {

    @Autowired
    private ChatMensajeService chatMensajeService;
    @Autowired
    private ServiceDocumento documentoService;

    @Autowired
    private VariablesManager variablesManager;

    @RequestMapping(value = "/mensaje", method = RequestMethod.POST)
    public @ResponseBody ChatMensaje guardarMensaje(@RequestBody ChatMensaje chatMensaje) {

        chatMensaje.setFechaHora(new Date());
        chatMensaje.setLeido(0);
        chatMensaje.setEsDifusion(0);
        chatMensaje.setIdEquipo(null);
        chatMensajeService.guardar(chatMensaje);

        return chatMensaje;
    }

    @RequestMapping(value = "/mensajes/{emisor}/{receptor}", method = RequestMethod.GET)
    public @ResponseBody List<ChatMensaje> getMensajes(
            @PathVariable("emisor") Long emisor,
            @PathVariable("receptor") Long receptor) {

        return chatMensajeService.getMensajesEntreUsuarios(emisor, receptor);
    }

    @RequestMapping(value = "/difusion/mensajes/{idEquipo}/{receptor}", method = RequestMethod.GET)
    public @ResponseBody List<ChatMensaje> getMensajesDifusion(
            @PathVariable("idEquipo") Integer idEquipo,
            @PathVariable("receptor") Long receptor) {

        return chatMensajeService.getMensajesPorEquipo(
                idEquipo,
                receptor
        );
    }
    @RequestMapping(
            value = "/difusion/no-leidos/{receptor}",
            method = RequestMethod.GET
    )
    public @ResponseBody List<Object[]> getNoLeidosDifusion(
            @PathVariable("receptor") Long receptor) {

        return chatMensajeService.getCantidadNoLeidosPorEquipo(receptor);
    }

    @RequestMapping(value = "/adjunto", method = RequestMethod.POST)
    public @ResponseBody Documento uploadAdjunto(
            MultipartHttpServletRequest request) throws IOException {

        Iterator<String> itr = request.getFileNames();

        MultipartFile file = request.getFile(itr.next());

        VariableForm variable =
                variablesManager.getByCodigo(
                        VariablesEnum.DIR_GRABACION_CHAT_DOCUMENTOS.getMessage()
                );

        String fileName = file.getOriginalFilename();

        Documento documento = new Documento();
        documento.setNombre(fileName);
        documento.setDescripcion("Adjunto Chat");
        documento.setUbicacion(variable.getValor());

        documentoService.saveOrUpdate(documento);

        Path path = Paths.get(
                variable.getValor() + "/" +
                        documento.getId() +
                        fileName
        );

        Files.write(path, file.getBytes());

        return documento;
    }

    @RequestMapping(value = "/adjunto/download/{idDocumento}", method = RequestMethod.GET)
    public ResponseEntity<byte[]> downloadAdjunto(@PathVariable("idDocumento") int idDocumento) throws IOException {

        Documento documento = documentoService.findById(idDocumento);

        String filePath = documento.getUbicacion() + "/" + documento.getId() + documento.getNombre();

        Path path = Paths.get(filePath);

        byte[] archivo = Files.readAllBytes(path);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDispositionFormData("attachment", documento.getNombre());
        headers.setContentLength(archivo.length);

        return new ResponseEntity<byte[]>(archivo, headers, HttpStatus.OK);
    }
    @RequestMapping(value = "/mensajes/marcar-leidos/{emisor}/{receptor}", method = RequestMethod.POST)
    public @ResponseBody String marcarMensajesLeidos(
            @PathVariable("emisor") Long emisor,
            @PathVariable("receptor") Long receptor) {

        chatMensajeService.marcarMensajesLeidos(emisor, receptor);

        return "OK";
    }

    @RequestMapping(value = "/difusion", method = RequestMethod.POST)
    public @ResponseBody String enviarDifusion(@RequestBody ChatDifusionForm form) {

        chatMensajeService.enviarDifusion(
                form.getEmisorIdUsuario(),
                form.getIdEquipo(),
                form.getMensaje()
        );

        return "{\"estado\":\"OK\"}";
    }
    @RequestMapping(
            value = "/difusion/marcar-leidos/{idEquipo}/{receptor}",
            method = RequestMethod.POST
    )
    public @ResponseBody String marcarDifusionLeida(
            @PathVariable("idEquipo") Integer idEquipo,
            @PathVariable("receptor") Long receptor) {

        chatMensajeService.marcarDifusionLeida(idEquipo, receptor);

        return "OK";
    }

}