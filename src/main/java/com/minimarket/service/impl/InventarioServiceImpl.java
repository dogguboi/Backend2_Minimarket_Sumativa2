package com.minimarket.service.impl;

import com.minimarket.entity.Inventario;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.service.InventarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventarioServiceImpl implements InventarioService {

    /**
     * Valores permitidos para {@link Inventario#getTipoMovimiento()}.
     * Se comparan ignorando mayúsculas/minúsculas.
     */
    private static final List<String> TIPOS_MOVIMIENTO_VALIDOS = List.of("Entrada", "Salida");

    @Autowired
    private InventarioRepository inventarioRepository;

    @Override
    public List<Inventario> findAll() {
        return inventarioRepository.findAll();
    }

    @Override
    public Inventario findById(Long id) {
        return inventarioRepository.findById(id).orElse(null);
    }

    @Override
    public Inventario save(Inventario inventario) {
        validarMovimiento(inventario);
        return inventarioRepository.save(inventario);
    }

    @Override
    public void deleteById(Long id) {
        inventarioRepository.deleteById(id);
    }

    @Override
    public List<Inventario> findByProductoId(Long productoId) {
        return inventarioRepository.findByProductoId(productoId);
    }

    /**
     * Valida que un movimiento de inventario esté correctamente formado antes
     * de registrarlo, de modo que solo se persistan movimientos de entrada o
     * salida válidos y correctamente asociados a un producto, tal como exige
     * el caso "Minimarket Plus".
     *
     * @throws IllegalArgumentException si el movimiento no es válido.
     */
    private void validarMovimiento(Inventario inventario) {
        if (inventario.getProducto() == null || inventario.getProducto().getId() == null) {
            throw new IllegalArgumentException(
                    "El movimiento de inventario debe estar asociado a un producto existente.");
        }
        if (inventario.getCantidad() == null || inventario.getCantidad() <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad del movimiento de inventario debe ser un número mayor a cero.");
        }
        String tipo = inventario.getTipoMovimiento();
        boolean tipoValido = tipo != null && TIPOS_MOVIMIENTO_VALIDOS.stream()
                .anyMatch(valido -> valido.equalsIgnoreCase(tipo.trim()));
        if (!tipoValido) {
            throw new IllegalArgumentException(
                    "El tipo de movimiento debe ser 'Entrada' o 'Salida'.");
        }
    }
}
