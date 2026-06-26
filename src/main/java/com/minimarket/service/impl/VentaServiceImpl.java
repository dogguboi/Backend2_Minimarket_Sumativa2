package com.minimarket.service.impl;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Venta;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Override
    public List<Venta> findAll() {
        return ventaRepository.findAll();
    }

    @Override
    public Venta findById(Long id) {
        return ventaRepository.findById(id).orElse(null);
    }

    @Override
    public Venta save(Venta venta) {
        validarVenta(venta);
        // Se asegura la relación bidireccional Venta <-> DetalleVenta antes de
        // persistir, de modo que cada detalle quede correctamente asociado a
        // esta venta (campo venta_id, no nulo) y la venta refleje fielmente
        // los productos vendidos.
        for (DetalleVenta detalle : venta.getDetalles()) {
            detalle.setVenta(venta);
        }
        return ventaRepository.save(venta);
    }

    @Override
    public List<Venta> findByUsuarioId(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Valida que una venta tenga al menos un producto vendido y que cada
     * detalle esté correctamente formado (producto, cantidad y precio
     * válidos), de modo que la venta refleje correctamente los productos
     * vendidos, tal como exige el caso "Minimarket Plus".
     *
     * @throws IllegalArgumentException si la venta no es válida.
     */
    private void validarVenta(Venta venta) {
        if (venta.getDetalles() == null || venta.getDetalles().isEmpty()) {
            throw new IllegalArgumentException(
                    "La venta debe incluir al menos un producto vendido.");
        }
        for (DetalleVenta detalle : venta.getDetalles()) {
            if (detalle.getProducto() == null || detalle.getProducto().getId() == null) {
                throw new IllegalArgumentException(
                        "Cada producto vendido debe estar asociado a un producto existente.");
            }
            if (detalle.getCantidad() == null || detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad vendida de cada producto debe ser mayor a cero.");
            }
            if (detalle.getPrecio() == null || detalle.getPrecio() < 0) {
                throw new IllegalArgumentException(
                        "El precio de cada producto vendido no puede ser negativo.");
            }
        }
    }
}
