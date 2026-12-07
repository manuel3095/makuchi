package co.makuchi.jdbc.modelo;

import java.math.BigDecimal;
import java.util.Locale;

/** Cliente de la tienda (tabla cliente). */
public class Cliente {

    private Integer idCliente;
    private String nombre;
    private String apodo;
    private String telefono;
    private String direccion;
    private BigDecimal cupo;
    private BigDecimal saldo = BigDecimal.ZERO;
    private boolean activo = true;

    public Cliente() {
    }

    public Cliente(String nombre, String apodo, String telefono, String direccion, BigDecimal cupo) {
        this.nombre = nombre;
        this.apodo = apodo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.cupo = cupo;
    }

    /** @return cupo menos saldo */
    public BigDecimal getDisponible() {
        return cupo.subtract(saldo);
    }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApodo() { return apodo; }
    public void setApodo(String apodo) { this.apodo = apodo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public BigDecimal getCupo() { return cupo; }
    public void setCupo(BigDecimal cupo) { this.cupo = cupo; }
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return String.format(Locale.forLanguageTag("es-CO"), "%-4d %-22s %-12s %-11s cupo %,12.0f  saldo %,12.0f%s", idCliente, nombre,
                apodo == null ? "" : apodo, telefono == null ? "" : telefono, cupo, saldo, activo ? "" : "  (inactivo)");
    }
}
