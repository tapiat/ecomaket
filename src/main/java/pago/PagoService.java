package com.ecomarket.pago;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;

    public List<Pago> obtenerTodos() {
        return pagoRepository.findAll();
    }

    public Optional<Pago> obtenerPorId(Long id) {
        return pagoRepository.findById(id);
    }

    public Optional<Pago> obtenerPorPedido(Long pedidoId) {
        return pagoRepository.findByPedidoId(pedidoId);
    }

    public List<Pago> obtenerPorUsuario(Long usuarioId) {
        return pagoRepository.findByUsuarioId(usuarioId);
    }

    public Pago procesarPago(Pago pago) {
        if (pagoRepository.findByPedidoId(pago.getPedido().getId()).isPresent()) {
            throw new RuntimeException("Ya existe un pago para este pedido");
        }
        pago.setEstado(Pago.EstadoPago.PROCESANDO);
        boolean aprobado = simularPasarela();
        if (aprobado) {
            pago.setEstado(Pago.EstadoPago.APROBADO);
            pago.setReferenciaTransaccion("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        } else {
            pago.setEstado(Pago.EstadoPago.RECHAZADO);
        }
        return pagoRepository.save(pago);
    }

    private boolean simularPasarela() {
        return Math.random() > 0.1;
    }
}