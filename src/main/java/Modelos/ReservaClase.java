/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelos;
import java.time.LocalDate;
import java.time.LocalTime;
/**
 *
 * @author Mauricio
 */
public class ReservaClase extends Reserva {
    public ReservaClase(String id, Aula aula, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String responsable) {
        super(id, aula, fecha, horaInicio, horaFin, responsable);
    }

    @Override
    public boolean esValido() {

        boolean tipoValido = aula.getTipo() == Enums.TipoAula.TEORICA ||
                             aula.getTipo() == Enums.TipoAula.LABORATORIO;

        boolean horarioValido = !horaInicio.isBefore(LocalTime.of(7, 0)) &&
                                !horaFin.isAfter(LocalTime.of(21, 0));
        return tipoValido && horarioValido && horaInicio.isBefore(horaFin);
    }
}

