package com.ferreteria.api.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "categorias")
public class Categoria {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false, unique = true, length = 100)
  private String nombre;

  // Constructor vacío requerido por JPA
  public Categoria() {
  }

  // Getter ID
  public UUID getId() {
    return id;
  }

  // Getter nombre
  public String getNombre() {
    return nombre;
  }

  // Setter nombre
  public void setNombre(String nombre) {
    this.nombre = nombre;
  }
}
