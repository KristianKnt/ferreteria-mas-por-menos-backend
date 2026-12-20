package com.ferreteria.api.service;

import com.ferreteria.api.dto.request.ProductoRequest;
import com.ferreteria.api.dto.response.ProductoResponse;
import com.ferreteria.api.entity.Categoria;
import com.ferreteria.api.entity.Marca;
import com.ferreteria.api.entity.Producto;
import com.ferreteria.api.exception.ResourceAlreadyExistsException;
import com.ferreteria.api.exception.ResourceNotFoundException;
import com.ferreteria.api.repository.CategoriaRepository;
import com.ferreteria.api.repository.MarcaRepository;
import com.ferreteria.api.repository.ProductoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ProductoService {

  private final ProductoRepository productoRepository;
  private final CategoriaRepository categoriaRepository;
  private final MarcaRepository marcaRepository;

  public ProductoService(
      ProductoRepository productoRepository,
      CategoriaRepository categoriaRepository,
      MarcaRepository marcaRepository) {

    this.productoRepository = productoRepository;
    this.categoriaRepository = categoriaRepository;
    this.marcaRepository = marcaRepository;
  }

  // Registrar producto
  @Transactional
  public ProductoResponse crear(ProductoRequest request) {

    String sku = request.sku()
        .trim()
        .toUpperCase(Locale.ROOT);

    if (productoRepository.existsBySkuIgnoreCase(sku)) {
      throw new ResourceAlreadyExistsException(
          "Ya existe un producto con el SKU: " + sku
      );
    }

    Categoria categoria = categoriaRepository
        .findById(request.categoriaId())
        .orElseThrow(() ->
            new ResourceNotFoundException(
                "La categoría indicada no existe"
            )
        );

    Marca marca = marcaRepository
        .findById(request.marcaId())
        .orElseThrow(() ->
            new ResourceNotFoundException(
                "La marca indicada no existe"
            )
        );

    Producto producto = new Producto();

    producto.setSku(sku);
    producto.setNombre(request.nombre().trim());
    producto.setDescripcion(request.descripcion());
    producto.setPrecio(request.precio());
    producto.setStock(request.stock());
    producto.setImagenUrl(request.imagenUrl());
    producto.setEspecificaciones(request.especificaciones());
    producto.setCategoria(categoria);
    producto.setMarca(marca);

    Producto guardado = productoRepository.save(producto);

    return convertirResponse(guardado);
  }

  // Consultar todos los productos
  @Transactional(readOnly = true)
  public List<ProductoResponse> listar() {

    return productoRepository.findAll()
        .stream()
        .map(this::convertirResponse)
        .toList();
  }

  // Consultar producto por ID
  @Transactional(readOnly = true)
  public ProductoResponse buscarPorId(UUID id) {

    Producto producto = productoRepository.findById(id)
        .orElseThrow(() ->
            new ResourceNotFoundException(
                "Producto no encontrado: " + id
            )
        );

    return convertirResponse(producto);
  }

  // Filtrar productos por categoría
  @Transactional(readOnly = true)
  public List<ProductoResponse> listarPorCategoria(UUID categoriaId) {

    if (!categoriaRepository.existsById(categoriaId)) {
      throw new ResourceNotFoundException(
          "La categoría indicada no existe"
      );
    }

    return productoRepository.findByCategoriaId(categoriaId)
        .stream()
        .map(this::convertirResponse)
        .toList();
  }

  // Filtrar productos por marca
  @Transactional(readOnly = true)
  public List<ProductoResponse> listarPorMarca(UUID marcaId) {

    if (!marcaRepository.existsById(marcaId)) {
      throw new ResourceNotFoundException(
          "La marca indicada no existe"
      );
    }

    return productoRepository.findByMarcaId(marcaId)
        .stream()
        .map(this::convertirResponse)
        .toList();
  }

  // Convertir entidad a DTO de respuesta
  private ProductoResponse convertirResponse(Producto producto) {

    return new ProductoResponse(
        producto.getId(),
        producto.getSku(),
        producto.getNombre(),
        producto.getDescripcion(),
        producto.getPrecio(),
        producto.getStock(),
        producto.getImagenUrl(),
        producto.getEspecificaciones(),

        producto.getCategoria().getId(),
        producto.getCategoria().getNombre(),

        producto.getMarca().getId(),
        producto.getMarca().getNombre()
    );
  }
}
