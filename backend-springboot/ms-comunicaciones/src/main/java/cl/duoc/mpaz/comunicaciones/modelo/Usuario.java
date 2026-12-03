package cl.duoc.mpaz.comunicaciones.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Usuario emisor (Inspectoría General o Profesor/a Jefe). La clave se guarda como hash SHA-256 con sal. */
@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    private String id;
    private String nombre;
    private String usuario;
    private String claveHash;
    /** INSPECTORIA_GENERAL o PROFESOR_JEFE */
    private String perfil;
    private String cursoAsignado;

    protected Usuario() {
    }

    public Usuario(String id, String nombre, String usuario, String claveHash, String perfil, String cursoAsignado) {
        this.id = id;
        this.nombre = nombre;
        this.usuario = usuario;
        this.claveHash = claveHash;
        this.perfil = perfil;
        this.cursoAsignado = cursoAsignado;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getUsuario() { return usuario; }
    public String getClaveHash() { return claveHash; }
    public String getPerfil() { return perfil; }
    public String getCursoAsignado() { return cursoAsignado; }

    public boolean esInspectoria() { return "INSPECTORIA_GENERAL".equals(perfil); }
}
