package cl.duoc.mpaz.comunicaciones.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Resultado del despacho a UN apoderado (RF-08): canal empleado y estado DESPACHADO / FALLIDO. */
@Entity
@Table(name = "envios")
public class Envio {
    @Id
    private String id;
    private String comunicacionId;
    private String apoderadoId;
    private String canal;
    private String estado;
    private String detalle;

    protected Envio() {
    }

    public Envio(String id, String comunicacionId, String apoderadoId, String canal, String estado, String detalle) {
        this.id = id;
        this.comunicacionId = comunicacionId;
        this.apoderadoId = apoderadoId;
        this.canal = canal;
        this.estado = estado;
        this.detalle = detalle;
    }

    public String getId() { return id; }
    public String getComunicacionId() { return comunicacionId; }
    public String getApoderadoId() { return apoderadoId; }
    public String getCanal() { return canal; }
    public String getEstado() { return estado; }
    public String getDetalle() { return detalle; }
}
