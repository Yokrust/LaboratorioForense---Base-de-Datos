package Modelo;

public class PuestoTrabajo {
    private final int idTrabajo;
    private String nombreTrabajo;
    private String descripcionTrabajo;

    public PuestoTrabajo(int idTrabajo, String nombreTrabajo, String descripcionTrabajo) {
        this.idTrabajo = idTrabajo;
        this.nombreTrabajo = nombreTrabajo;
        this.descripcionTrabajo = descripcionTrabajo;
    }

    public int getIdTrabajo() { return idTrabajo; }
    public String getNombreTrabajo() { return nombreTrabajo; }
    public String getDescripcionTrabajo() { return descripcionTrabajo; }

    public void setNombreTrabajo(String nombreTrabajo) { this.nombreTrabajo = nombreTrabajo; }
    public void setDescripcionTrabajo(String descripcionTrabajo) { this.descripcionTrabajo = descripcionTrabajo; }

    @Override
    public String toString() { return nombreTrabajo; }
}
