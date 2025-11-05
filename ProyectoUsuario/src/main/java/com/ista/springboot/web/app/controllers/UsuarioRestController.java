package com.ista.springboot.web.app.controllers;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.ista.springboot.web.app.models.entity.Usuario;
import com.ista.springboot.web.app.models.services.IUsuarioService;
import com.ista.springboot.web.app.models.services.S3Service;

@CrossOrigin(origins = { "http://localhost:4200" })
@RestController
@RequestMapping("/api")
public class UsuarioRestController {

    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private S3Service s3Service;

    // Listar todos los usuarios
    @GetMapping("/usuarios")
    public List<Usuario> index() {
        return usuarioService.findAll();
    }

    // Buscar usuario por ID
    @GetMapping("/usuarios/{id}")
    public Usuario show(@PathVariable Long id) {
        Usuario usuario = usuarioService.findById(id);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        return usuario;
    }

    // Crear usuario con archivos
    @PostMapping(value = "/usuarios", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario create(
            @RequestParam("nombre") String nombre,
            @RequestParam("clave") String clave,
            @RequestParam("email") String email,
            @RequestParam("estado") boolean estado,
            @RequestParam(value = "foto", required = false) MultipartFile foto,
            @RequestParam(value = "cedula", required = false) MultipartFile cedula) throws IOException {


        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setClave(clave);
        usuario.setEmail(email);
        usuario.setEstado(estado);

        // Subir foto a S3
        if (foto != null && !foto.isEmpty()) {
            validarImagen(foto);
            String keyFoto = "fotos/" + System.currentTimeMillis() + "_" + foto.getOriginalFilename();
            File archivoFoto = convertir(foto);
            s3Service.uploadFile(keyFoto, archivoFoto);
            archivoFoto.delete();
            usuario.setFotoNombre(keyFoto);
        }

        // Subir cédula a S3
        if (cedula != null && !cedula.isEmpty()) {
            validarPDF(cedula);
            String keyCedula = "cedulas/" + System.currentTimeMillis() + "_" + cedula.getOriginalFilename();
            File archivoCedula = convertir(cedula);
            s3Service.uploadFile(keyCedula, archivoCedula);
            archivoCedula.delete();
            usuario.setCedulaNombre(keyCedula);
        }

        return usuarioService.save(usuario);
    }

    // Descargar foto desde S3
    @GetMapping("/usuarios/{id}/foto")
    public ResponseEntity<byte[]> descargarFoto(@PathVariable Long id) throws IOException {
        Usuario usuario = usuarioService.findById(id);
        if (usuario == null || usuario.getFotoNombre() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Foto no encontrada");
        }

        S3Object s3Object = s3Service.downloadFile(usuario.getFotoNombre());
        S3ObjectInputStream inputStream = s3Object.getObjectContent();
        byte[] contenido = inputStream.readAllBytes();
        inputStream.close();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        headers.setContentDispositionFormData("attachment", usuario.getFotoNombre());

        return new ResponseEntity<>(contenido, headers, HttpStatus.OK);
    }

    // Descargar cédula desde S3
    @GetMapping("/usuarios/{id}/cedula")
    public ResponseEntity<byte[]> descargarCedula(@PathVariable Long id) throws IOException {
        Usuario usuario = usuarioService.findById(id);
        if (usuario == null || usuario.getCedulaNombre() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cédula no encontrada");
        }

        S3Object s3Object = s3Service.downloadFile(usuario.getCedulaNombre());
        S3ObjectInputStream inputStream = s3Object.getObjectContent();
        byte[] contenido = inputStream.readAllBytes();
        inputStream.close();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", usuario.getCedulaNombre());

        return new ResponseEntity<>(contenido, headers, HttpStatus.OK);
    }

    // Desactivar usuario
    @PutMapping("/usuarios/{id}/desactivar")
    @ResponseStatus(HttpStatus.OK)
    public Usuario desactivarUsuario(@PathVariable Long id) {
        Usuario usuario = usuarioService.findById(id);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        usuario.setEstado(false);
        return usuarioService.save(usuario);
    }

    // Eliminar usuario y archivos de S3
    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        Usuario usuario = usuarioService.findById(id);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }

        if (usuario.getFotoNombre() != null)
            s3Service.deleteFile(usuario.getFotoNombre());
        if (usuario.getCedulaNombre() != null)
            s3Service.deleteFile(usuario.getCedulaNombre());

        usuarioService.delete(id);
    }

    // Validaciones
    private void validarImagen(MultipartFile file) {
        if (!"image/jpeg".equals(file.getContentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo se permiten imágenes JPG");
        }
    }

    private void validarPDF(MultipartFile file) {
        if (!"application/pdf".equals(file.getContentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo se permiten archivos PDF");
        }
    }

    // Convertir MultipartFile a File temporal
    private File convertir(MultipartFile file) throws IOException {
        File convFile = File.createTempFile("upload", null);
        try (FileOutputStream fos = new FileOutputStream(convFile)) {
            fos.write(file.getBytes());
        }
        return convFile;
    }
}
