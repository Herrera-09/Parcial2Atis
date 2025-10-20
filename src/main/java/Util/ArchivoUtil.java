/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Util;

import Modelos.*;
import Enums.TipoAula;
import Enums.TipoEvento;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 *
 * @author Mauricio
 */
public class ArchivoUtil {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public static void guardarAulas(List<Aula> aulas, String archivo) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {
            pw.println("ID,nombre,tipo,capacidad");
            for (Aula a : aulas) {
                pw.printf("%s,%s,%s,%d%n", a.getId(), a.getNombre(), a.getTipo(), a.getCapacidad());
            }
        } catch (IOException e) {
            System.err.println("Hay un error al guardar las aulas: " + e.getMessage());
        }
    }

    public static void guardarReservas(List<Reserva> reservas, String archivo) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {
            pw.println("ID,tipo_reserva,aula_ID,fecha,hora_inicio,hora_fin,responsable,estado,tipo_evento");
            for (Reserva r : reservas) {
                String tipoReserva = r.getClass().getSimpleName();
                String tipoEvento = (r instanceof ReservaEvento) ? ((ReservaEvento) r).getTipoEvento().name() : "";
                pw.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
                        r.getId(),
                        tipoReserva,
                        r.getAula().getId(),
                        r.getFecha().format(DATE_FORMAT),
                        r.getHoraInicio().format(TIME_FORMAT),
                        r.getHoraFin().format(TIME_FORMAT),
                        r.getResponsable(),
                        r.getEstado(),
                        tipoEvento
                );
            }
        } catch (IOException e) {
            System.err.println("Hay un error al guardar las reservas: " + e.getMessage());
        }
    }

    public static void exportarReporte(String nombreArchivo, String contenido) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo))) {
            pw.println("=== El REPORTE FUE GENERADO ===");
            pw.println("Fecha: " + LocalDate.now());
            pw.println();
            pw.println(contenido);
        } catch (IOException e) {
            System.err.println("Hay un error al exportar reporte: " + e.getMessage());
        }
    }

    private ArchivoUtil() {
    }
}

