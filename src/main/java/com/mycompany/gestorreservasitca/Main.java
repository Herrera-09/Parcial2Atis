/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.gestorreservasitca;

import Enums.TipoAula;
import Enums.TipoEvento;
import Excepciones.ReservasolapadaException;
import Modelos.*;
import Servicios.GestorReservas;
import Util.ArchivoUtil;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner; 

/**
 *
 * @author Mauricio
 */
public class Main {
    private static final GestorReservas gestor = new GestorReservas();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        try (sc) {
            boolean salir = false;
            while (!salir) {
                System.out.println("\n" + "=".repeat(50));
                System.out.println("        Gestor de reservas aula - ITCA");
                System.out.println("=".repeat(50));
                System.out.println("1. Registre el aula");
                System.out.println("2. Registre la reserva");
                System.out.println("3. Busque reservas por responsable");
                System.out.println("4. Cancelar la reserva");
                System.out.println("5. Generar y exportar reportes");
                System.out.println("6. Salir");
                System.out.print("Seleccionar una opcion: ");
                
                int opcion;
                try {
                    opcion = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Opcion invalida. Ingrese un numero.");
                    continue;
                }

                switch (opcion) {
                    case 1 -> registrarAula();
                    case 2 -> registrarReserva();
                    case 3 -> buscarPorResponsable();
                    case 4 -> cancelarReserva();
                    case 5 -> generarReportes();
                    case 6 -> {
                        System.out.println("los datos se estan guardando...");
                        ArchivoUtil.guardarAulas(gestor.getAulas(), "aulas.csv");
                        ArchivoUtil.guardarReservas(gestor.getReservas(), "reservas.csv");
                        System.out.println("Los datos se guardaron en 'aulas.csv' y 'reservas.csv'");
                        System.out.println("¡Gracias por usar este sistema!");
                        salir = true;
                    }
                    default -> System.out.println("Opcion no valida. Por favor Intentelo de nuevo.");
                }
            }
        }
    }

    private static void registrarAula() {
        try {
            System.out.print("ID del aula: ");
            String id = sc.nextLine().trim();
            if (id.isEmpty()) throw new IllegalArgumentException("Este ID no puede estar vacio.");

            System.out.print("Ingrese el nombre del aula: ");
            String nombre = sc.nextLine().trim();
            if (nombre.isEmpty()) throw new IllegalArgumentException("Nombre no puede estar vacio.");

            System.out.print("Tipo (TEORICA / LABORATORIO / AUDITORIO): ");
            TipoAula tipo = TipoAula.valueOf(sc.nextLine().trim().toUpperCase());

            System.out.print("Capacidad (numero entero): ");
            int capacidad = Integer.parseInt(sc.nextLine().trim());
            if (capacidad <= 0) throw new IllegalArgumentException("Capacidad debe ser mayor a 0.");

            gestor.agregarAula(new Aula(id, nombre, tipo, capacidad));
            System.out.println("El aula se registro exitosamente.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error al registrar aula: " + e.getMessage());
        }
    }

    private static void registrarReserva() throws Exception {
        try {
            System.out.print("ID de la reserva: ");
            String id = sc.nextLine().trim();
            if (id.isEmpty()) throw new IllegalArgumentException("El ID de reserva es obligatorio.");

            System.out.print("ID del aula: ");
            String aulaId = sc.nextLine().trim();
            var aula = gestor.listarAulas().stream()
                    .filter(a -> a.getId().equals(aulaId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No se encontro el aula"));

            System.out.print("Fecha (yyyy-MM-dd): ");
            LocalDate fecha = LocalDate.parse(sc.nextLine().trim());

            System.out.print("Hora de inicio (HH:mm): ");
            LocalTime inicio = LocalTime.parse(sc.nextLine().trim());

            System.out.print("Hora de fin (HH:mm): ");
            LocalTime fin = LocalTime.parse(sc.nextLine().trim());

            if (!inicio.isBefore(fin)) {
                throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora de fin.");
            }

            System.out.print("Responsable: ");
            String responsable = sc.nextLine().trim();
            if (responsable.isEmpty()) throw new IllegalArgumentException("Responsable es obligatorio.");

            System.out.println("Tipo de reserva:");
            System.out.println("  1 → Clase");
            System.out.println("  2 → Practica");
            System.out.println("  3 → Evento");
            System.out.print("Seleccione: ");
            int tipo = Integer.parseInt(sc.nextLine().trim());

            Reserva reserva;
            switch (tipo) {
                case 1 -> reserva = new ReservaClase(id, aula, fecha, inicio, fin, responsable);
                case 2 -> reserva = new ReservaPractica(id, aula, fecha, inicio, fin, responsable);
                case 3 -> {
                    System.out.print("Tipo de evento (CONFERENCIA / TALLER / REUNION): ");
                    TipoEvento te = TipoEvento.valueOf(sc.nextLine().trim().toUpperCase());
                    reserva = new ReservaEvento(id, aula, fecha, inicio, fin, responsable, te);
                }
                default -> throw new IllegalArgumentException("Tipo de reserva invalido.");
            }

            gestor.registrarReserva(reserva);
            System.out.println("La reserva se registro exitosamente.");
        } catch (ReservasolapadaException e) {
            System.out.println("Conflicto de horario: " + e.getMessage());
        } catch (DateTimeParseException e) {
            System.out.println("Formato de fecha u hora invalido. Use yyyy-MM-dd y HH:mm.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error al registrar reserva: " + e.getMessage());
        }
    }

    private static void buscarPorResponsable() {
        System.out.print("Ingrese el nombre del responsable: ");
        String texto = sc.nextLine().trim();
        List<Reserva> resultados = gestor.buscarPorResponsable(texto);
        if (resultados.isEmpty()) {
            System.out.println("No se encontraron reservas para ese responsable.");
        } else {
            System.out.println("\n--- RESULTADOS ---");
            resultados.forEach(System.out::println);
        }
    }

    private static void cancelarReserva() {
        System.out.print("ID de la reserva a cancelar: ");
        String id = sc.nextLine().trim();
        if (gestor.cancelarReserva(id)) {
            System.out.println("Reserva cancelada correctamente.");
        } else {
            System.out.println("No se encontro una reserva activa con ese ID.");
        }
    }

    private static void generarReportes() {
        StringBuilder reporte = new StringBuilder();

        
        reporte.append("=== TOP 3 AULAS MAS USADAS (por horas reservadas) ===\n");
        List<Aula> topAulas = gestor.top3AulasMasUsadas();
        if (topAulas.isEmpty()) {
            reporte.append("No hay reservas activas.\n");
        } else {
            for (int i = 0; i < topAulas.size(); i++) {
                reporte.append((i + 1)).append(". ").append(topAulas.get(i)).append("\n");
            }
        }

        
        reporte.append("\n=== OCUPACION POR TIPO DE AULA ===\n");
        var ocupacion = gestor.ocupacionPorTipoAula();
        if (ocupacion.isEmpty()) {
            reporte.append("No hay reservas activas.\n");
        } else {
            ocupacion.forEach((tipo, cant) -> 
                reporte.append(tipo).append(": ").append(cant).append(" reservas\n"));
        }

        
        reporte.append("\n=== DISTRIBUCION POR TIPO DE RESERVA ===\n");
        var distribucion = gestor.distribucionPorTipoReserva();
        if (distribucion.isEmpty()) {
            reporte.append("No hay reservas activas.\n");
        } else {
            distribucion.forEach((tipo, cant) -> 
                reporte.append(tipo).append(": ").append(cant).append(" reservas\n"));
        }

        
        System.out.println("\n" + reporte);

        
        ArchivoUtil.exportarReporte("reporte_reservas.txt", reporte.toString());
        System.out.println("Reporte exportado a 'reporte_reservas.txt'");
    }
}

