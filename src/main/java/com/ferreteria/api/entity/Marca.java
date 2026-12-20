package com.ferreteria.api.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "marcas")
public class Marca {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, unique = true, length = 100)
  private String nombre;

  public Marca() {
  }

  public UUID getId() {
    return id;
  }

  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }
}
