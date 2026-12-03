package cl.duoc.mpaz.comunicaciones.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Comunicado emitido. INMUTABLE (RN-02): no tiene setters y el API responde 405 a PUT/PATCH/DELETE. */
@Entity
@Table(name = "comunicaciones")
public class Comunicacion {
    @Id
    private String id;
    private String asunto;
    @Column(length = 2000)
    private String cuerpo;
    private String tipo;
    private String alcance;
    private String destinoReferencia;
    private String adjuntoPdfNombre;
    private boolean requiereFirmaFisica;
    private String autorId;
    private String autorNombre;
    /** "AAAA-MM-DD HH:mm:ss": la fija el servidor (RF-11). */
    private String fechaHora;

    protected Comunicacion() {
    }

    public Comunicacion(String id, String asunto, String cuerpo, String tipo, String alcance, String destinoReferencia,
                        String adjuntoPdfNombre, boolean requiereFirmaFisica, String autorId, String autorNombre,
                        String fechaHora) {
        this.id = id;
        this.asunto = asunto;
        this.cuerpo = cuerpo;
        this.tipo = tipo;
        this.alcance = alcance;
        this.destinoReferencia = destinoReferencia;
        this.adjuntoPdfNombre = adjuntoPdfNombre;
        this.requiereFirmaFisica = requiereFirmaFisica;
        this.autorId = autorId;
        this.autorNombre = autorNombre;
        this.fechaHora = fechaHora;
    }

    public String getId() { return id; }
    public String getAsunto() { return asunto; }
    public String getCuerpo() { return cuerpo; }
    public String getTipo() { return tipo; }
    public String getAlcance() { return alcance; }
    public String getDestinoReferencia() { return destinoReferencia; }
    public String getAdjuntoPdfNombre() { return adjuntoPdfNombre; }
    public boolean isRequiereFirmaFisica() { return requiereFirmaFisica; }
    public String getAutorId() { return autorId; }
    public String getAutorNombre() { return autorNombre; }
    public String getFechaHora() { return fechaHora; }
}
