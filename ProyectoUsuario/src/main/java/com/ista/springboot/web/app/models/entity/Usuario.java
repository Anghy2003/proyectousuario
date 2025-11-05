package com.ista.springboot.web.app.models.entity;
import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class Usuario implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String nombre;
    
    @Column(length = 100, nullable = false)
    private String clave;
    
    @Column(length = 100, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private boolean estado;
    
    // Nuevos campos para archivos
    @Lob
    @JsonIgnore  // No incluir en JSON para evitar problemas de tamaño
    @Column(name = "foto", columnDefinition = "MEDIUMBLOB")
    private byte[] foto;
    
    @Column(name = "foto_nombre")
    private String fotoNombre;
    
    @Lob
    @JsonIgnore  // No incluir en JSON para evitar problemas de tamaño
    @Column(name = "cedula", columnDefinition = "MEDIUMBLOB")
    private byte[] cedula;
    
    @Column(name = "cedula_nombre")
    private String cedulaNombre;
    
    // Getters y Setters existentes
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getClave() {
        return clave;
    }
    
    public void setClave(String clave) {
        this.clave = clave;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public boolean isEstado() { 
        return estado;
    }
    
    public void setEstado(boolean estado) {
        this.estado = estado;
    }
    
    // Nuevos Getters y Setters
    public byte[] getFoto() {
        return foto;
    }
    
    public void setFoto(byte[] foto) {
        this.foto = foto;
    }
    
    public String getFotoNombre() {
        return fotoNombre;
    }
    
    public void setFotoNombre(String fotoNombre) {
        this.fotoNombre = fotoNombre;
    }
    
    public byte[] getCedula() {
        return cedula;
    }
    
    public void setCedula(byte[] cedula) {
        this.cedula = cedula;
    }
    
    public String getCedulaNombre() {
        return cedulaNombre;
    }
    
    public void setCedulaNombre(String cedulaNombre) {
        this.cedulaNombre = cedulaNombre;
    }
    
    private static final long serialVersionUID = 1L;
}