package cl.duoc.mpaz.comunicaciones.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "talleres")
public class Taller {
    @Id
    private String id;
    private String nombre;

    protected Taller() {
    }

    public Taller(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
}
