package Modelo;

public class EstadoCuerpo {
    private final int idEstado;
    private String nombreEstado;
    private String descripcionEstado;

    public EstadoCuerpo(int idEstado, String nombreEstado, String descripcionEstado) {
        this.idEstado = idEstado;
        this.nombreEstado = nombreEstado;
        this.descripcionEstado = descripcionEstado;
    }

    public int getIdEstado() { return idEstado; }
    public String getNombreEstado() { return nombreEstado; }
    public String getDescripcionEstado() { return descripcionEstado; }

    public void setNombreEstado(String nombreEstado) { this.nombreEstado = nombreEstado; }
    public void setDescripcionEstado(String descripcionEstado) { this.descripcionEstado = descripcionEstado; }

    @Override
    public String toString() { return nombreEstado; }
}
