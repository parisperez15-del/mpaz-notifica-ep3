package cl.duoc.mpaz.comunicaciones.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Apoderado: destinatario final, no opera la app. Su canal preferente es lo único que se actualiza (RF-13). */
@Entity
@Table(name = "apoderados")
public class Apoderado {
    @Id
    private String id;
    private String nombreCompleto;
    private String correo;
    private String telefono;
    /** EMAIL, SMS o WHATSAPP */
    private String canalPreferente;

    protected Apoderado() {
    }

    public Apoderado(String id, String nombreCompleto, String correo, String telefono, String canalPreferente) {
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.telefono = telefono;
        this.canalPreferente = canalPreferente;
    }

    public String getId() { return id; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getCanalPreferente() { return canalPreferente; }

    public void setCanalPreferente(String canalPreferente) { this.canalPreferente = canalPreferente; }
}
