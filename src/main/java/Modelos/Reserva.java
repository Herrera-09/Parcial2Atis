/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelos;

import Interfaces.validable;
import java.time.LocalDate;
import java.time.LocalTime;
/**
 *
 * @author Mauricio
 */
public abstract class Reserva implements validable {
    protected String id;
    protected Aula aula;
    protected LocalDate fecha;
    protected LocalTime horaInicio;
    protected LocalTime horaFin;
    protected String responsable;
    protected String estado;

    public Reserva(String id, Aula aula, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String responsable) {
        this.id = id;
        this.aula = aula;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.responsable = responsable;
        this.estado = "Activa";
    }

    public String getId() { return id; }
    public Aula getAula() { return aula; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public String getResponsable() { return responsable; }
    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }
    
    public boolean solapaCon(Reserva otra) {
        if (!this.fecha.equals(otra.fecha) || !this.aula.getId().equals(otra.aula.getId()))
            return false;
        return this.horaInicio.isBefore(otra.horaFin) && otra.horaInicio.isBefore(this.horaFin);
    }

    @Override
    public abstract boolean esValido();

    @Override
    public String toString() {
        return "Reserva{" +
                "ID='" + id + '\'' +
                ", Aula=" + aula.getNombre() +
                ", Fecha=" + fecha +
                ", HoraInicio=" + horaInicio +
                ", HoraFin=" + horaFin +
                ", Responsable='" + responsable + '\'' +
                ", Estado='" + estado + '\'' +
                '}';
    }
}

