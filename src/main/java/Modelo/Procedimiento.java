package Modelo;

public class Procedimiento {
    private final int idProcedimiento;
    private String categoria;
    private String detallesProcedimiento;

    public Procedimiento(int idProcedimiento, String categoria, String detallesProcedimiento) {
        this.idProcedimiento = idProcedimiento;
        this.categoria = categoria;
        this.detallesProcedimiento = detallesProcedimiento;
    }

    public int getIdProcedimiento() { return idProcedimiento; }
    public String getCategoria() { return categoria; }
    public String getDetallesProcedimiento() { return detallesProcedimiento; }

    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setDetallesProcedimiento(String detallesProcedimiento) { this.detallesProcedimiento = detallesProcedimiento; }

    @Override
    public String toString() { return categoria; }
}
