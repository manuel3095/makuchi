package co.makuchi.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Compra a crédito de un cliente (tabla fiado).
 */
@Entity
@Table(name = "fiado")
public class Fiado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fiado")
    private Integer idFiado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;

    @Column(name = "id_venta")
    private Integer idVenta;

    @Column(name = "fecha")
    private LocalDateTime fecha;

    @Column(name = "valor")
    private BigDecimal valor;

    @Column(name = "autorizado_sobre_cupo")
    private Boolean autorizadoSobreCupo;

    @Column(name = "id_autorizador")
    private Integer idAutorizador;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoFiado estado;

    @Column(name = "motivo_anulacion")
    private String motivoAnulacion;

    @Column(name = "id_usuario")
    private Integer idUsuario;

    public Integer getIdFiado() {
        return idFiado;
    }

    public void setIdFiado(Integer idFiado) {
        this.idFiado = idFiado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Integer getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(Integer idVenta) {
        this.idVenta = idVenta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public Boolean getAutorizadoSobreCupo() {
        return autorizadoSobreCupo;
    }

    public void setAutorizadoSobreCupo(Boolean autorizadoSobreCupo) {
        this.autorizadoSobreCupo = autorizadoSobreCupo;
    }

    public Integer getIdAutorizador() {
        return idAutorizador;
    }

    public void setIdAutorizador(Integer idAutorizador) {
        this.idAutorizador = idAutorizador;
    }

    public EstadoFiado getEstado() {
        return estado;
    }

    public void setEstado(EstadoFiado estado) {
        this.estado = estado;
    }

    public String getMotivoAnulacion() {
        return motivoAnulacion;
    }

    public void setMotivoAnulacion(String motivoAnulacion) {
        this.motivoAnulacion = motivoAnulacion;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }
}
