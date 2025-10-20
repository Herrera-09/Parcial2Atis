/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelos;

import Enums.TipoEvento;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author Mauricio
 */
public class ReservaEvento extends Reserva {
    private final TipoEvento tipoEvento;

    public ReservaEvento(String id, Aula aula, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
                         String responsable, TipoEvento tipoEvento) {
        super(id, aula, fecha, horaInicio, horaFin, responsable);
        this.tipoEvento = tipoEvento;
    }

    public TipoEvento getTipoEvento() { return tipoEvento; }

    @Override
    public boolean esValido() {
        
        boolean tipoValido = aula.getTipo() == Enums.TipoAula.AUDITORIO ||
                             aula.getTipo() == Enums.TipoAula.TEORICA;
        
        boolean horarioValido = !horaInicio.isBefore(LocalTime.of(8, 0)) &&
                                !horaFin.isAfter(LocalTime.of(22, 0));
        return tipoValido && horarioValido && horaInicio.isBefore(horaFin);
    }

    @Override
    public String toString() {
        return super.toString() + ", TipoEvento=" + tipoEvento;
    }
}

