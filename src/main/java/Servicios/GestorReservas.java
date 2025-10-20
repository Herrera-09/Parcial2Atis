/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Servicios;

import Excepciones.ReservasolapadaException;
import Modelos.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * @author Mauricio
 */
public class GestorReservas {
    private final List<Aula> aulas = new ArrayList<>();
    private final List<Reserva> reservas = new ArrayList<>();

    
    public void agregarAula(Aula aula) {
        aulas.add(aula);
    }

    public List<Aula> listarAulas() {
        return new ArrayList<>(aulas);
    }

    public boolean modificarAula(String id, Aula aulaActualizada) {
        for (int i = 0; i < aulas.size(); i++) {
            if (aulas.get(i).getId().equals(id)) {
                aulas.set(i, aulaActualizada);
                return true;
            }
        }
        return false;
    }

    private boolean haySolapamiento(Reserva nueva) {
        return reservas.stream()
                .filter(r -> "Activa".equals(r.getEstado()))
                .anyMatch(r -> r.solapaCon(nueva));
    }

    public void registrarReserva(Reserva reserva) throws ReservasolapadaException {
        if (!reserva.esValido()) {
            throw new IllegalArgumentException("Esta reserva no cumple las reglas del negocio.");
        }
        if (haySolapamiento(reserva)) {
            throw new ReservasolapadaException("Ya existe una reserva activa con este horario para la misma aula.");
        }
        reservas.add(reserva);
    }

    public List<Reserva> buscarPorResponsable(String texto) {
        if (texto == null || texto.trim().isEmpty()) return new ArrayList<>();
        return reservas.stream()
                .filter(r -> r.getResponsable().toLowerCase().contains(texto.toLowerCase()))
                .collect(Collectors.toList());
    }

    public boolean cancelarReserva(String id) {
        return reservas.stream()
                .filter(r -> id.equals(r.getId()) && "Activa".equals(r.getEstado()))
                .findFirst()
                .map(r -> {
                    r.setEstado("Cancelada");
                    return true;
                })
                .orElse(false);
    }

    public List<Aula> top3AulasMasUsadas() {
        return reservas.stream()
                .filter(r -> "Activa".equals(r.getEstado()))
                .collect(Collectors.groupingBy(
                        Reserva::getAula,
                        Collectors.summingLong(r ->
                                java.time.Duration.between(r.getHoraInicio(), r.getHoraFin()).toHours()
                        )
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<Aula, Long>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public Map<Enums.TipoAula, Long> ocupacionPorTipoAula() {
        return reservas.stream()
                .filter(r -> "Activa".equals(r.getEstado()))
                .collect(Collectors.groupingBy(
                        r -> r.getAula().getTipo(),
                        Collectors.counting()
                ));
    }

    public Map<String, Long> distribucionPorTipoReserva() {
        return reservas.stream()
                .filter(r -> "Activa".equals(r.getEstado()))
                .collect(Collectors.groupingBy(
                        r -> r.getClass().getSimpleName(),
                        Collectors.counting()
                ));
    }

    public List<Reserva> getReservas() {
        return new ArrayList<>(reservas);
    }

    public List<Aula> getAulas() {
        return new ArrayList<>(aulas);
    }
}

