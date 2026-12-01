package Modelo;

public class Equipo {
    private final int idEquipo;
    private String detalles;
    private String estado;
    private int cantidadDisponible;

    public Equipo(int idEquipo, String detalles, String estado, int cantidadDisponible) {

        this.idEquipo = idEquipo;
        this.detalles = detalles;
        this.estado = estado;
        this.cantidadDisponible = cantidadDisponible;

    }

    public  int getIdEquipo() {return idEquipo; }
    public String getDetalles() { return detalles; }
    public String getEstado() { return estado; }
    public int getcantidadDisponible() { return cantidadDisponible; }

    public void setDetalles (String detalles) { this.detalles = detalles; }
    public void setEstado (String estado) { this.estado = estado; }
    public void setCantidadDisponible (int cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    @Override
    public String toString() { return  detalles;}

}