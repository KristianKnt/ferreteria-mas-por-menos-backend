
package com.ferreteria.api.entity;

import com.ferreteria.api.enums.EstadoPedido;
import com.ferreteria.api.enums.MetodoPago;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "pedidos")
public class Pedido {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, unique = true, length = 50)
  private String referencia;

  @Column(name = "cliente_nombre", nullable = false, length = 150)
  private String clienteNombre;

  @Column(name = "cliente_email", nullable = false, length = 150)
  private String clienteEmail;

  @Column(name = "cliente_telefono", nullable = false, length = 30)
  private String clienteTelefono;

  @Column(name = "direccion_envio", nullable = false, length = 250)
  private String direccionEnvio;

  @Column(nullable = false, length = 100)
  private String ciudad;

  @Column(length = 100)
  private String departamento;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal total;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private EstadoPedido estado = EstadoPedido.PENDIENTE_PAGO;

  @Enumerated(EnumType.STRING)
  @Column(name = "metodo_pago", nullable = false, length = 30)
  private MetodoPago metodoPago = MetodoPago.TRANSFERENCIA;

  @Column(name = "fecha_creacion", nullable = false)
  private OffsetDateTime fechaCreacion;

  @Column(name = "fecha_pago")
  private OffsetDateTime fechaPago;

  @OneToMany(
      mappedBy = "pedido",
      cascade = CascadeType.ALL,
      orphanRemoval = true
  )
  private List<DetallePedido> detalles = new ArrayList<>();

  public Pedido() {
  }

  // Getters y setters
  public UUID getId() { return id; }
  public void setId(UUID id) { this.id = id; }

  public String getReferencia() { return referencia; }
  public void setReferencia(String referencia) { this.referencia = referencia; }

  public String getClienteNombre() { return clienteNombre; }
  public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

  public String getClienteEmail() { return clienteEmail; }
  public void setClienteEmail(String clienteEmail) { this.clienteEmail = clienteEmail; }

  public String getClienteTelefono() { return clienteTelefono; }
  public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }

  public String getDireccionEnvio() { return direccionEnvio; }
  public void setDireccionEnvio(String direccionEnvio) { this.direccionEnvio = direccionEnvio; }

  public String getCiudad() { return ciudad; }
  public void setCiudad(String ciudad) { this.ciudad = ciudad; }

  public String getDepartamento() { return departamento; }
  public void setDepartamento(String departamento) { this.departamento = departamento; }

  public BigDecimal getTotal() { return total; }
  public void setTotal(BigDecimal total) { this.total = total; }

  public EstadoPedido getEstado() { return estado; }
  public void setEstado(EstadoPedido estado) { this.estado = estado; }

  public MetodoPago getMetodoPago() { return metodoPago; }
  public void setMetodoPago(MetodoPago metodoPago) { this.metodoPago = metodoPago; }

  public OffsetDateTime getFechaCreacion() { return fechaCreacion; }
  public void setFechaCreacion(OffsetDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

  public OffsetDateTime getFechaPago() { return fechaPago; }
  public void setFechaPago(OffsetDateTime fechaPago) { this.fechaPago = fechaPago; }

  public List<DetallePedido> getDetalles() { return detalles; }
  public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }
}
