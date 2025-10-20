package aplicacion;

import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.util.Scanner;

// --- CAMBIO: imports para DAO y JDBC/colecciones
import java.sql.SQLException;
import java.util.List;

import entidades.Administrativo;
import entidades.Alumno;
import entidades.Director;
import entidades.Dni;
import entidades.Persona;
import entidades.Profesor;
import estructuras.Cola;
import estructuras.Pila;
import estructuras.ListaSimple;
import estructuras.Secuencia;

// --- CAMBIO: imports del DAO
import persistencia.PersonaDAO;
import persistencia.PersonaDAOImpl;

/**
 * Esta clase es la ejecutable y permite cargar usuarios en una estructura elegida
 * con persistencia en MySQL vía DAO.
 * @author Universitas
 */
public class App {

    enum Destino { COLA, PILA, LISTA, SECUENCIA }

    public static void main(String[] args) {
        try (Scanner teclado = new Scanner(System.in)) {

            // 1) Elegir destino una sola vez
            Destino destino = elegirDestino(teclado);

            // 2) Instanciar estructura
            Cola<Persona> cola = null;
            Pila<Persona> pila = null;
            ListaSimple<Persona> lista = null;
            Secuencia<Persona> secuencia = null;

            switch (destino) {
                case COLA:
                    cola = new Cola<>();
                    break;
                case PILA:
                    pila = new Pila<>();
                    break;
                case LISTA:
                    lista = new ListaSimple<>();
                    break;
                case SECUENCIA:
                    secuencia = new Secuencia<>();
                    break;
            }

            // --- CAMBIO: crear DAO para persistir
            PersonaDAO dao = new PersonaDAOImpl();

            // 3) Cargar hasta que el usuario diga "n"
            while (true) {
                Persona p = crearPersonaInteractiva(teclado);

                // Inserción en la estructura elegida
                switch (destino) {
                    case COLA:
                        cola.enqueue(p);
                        break;
                    case PILA:
                        pila.push(p);
                        break;
                    case LISTA:
                        lista.insertarAlFinal(p);
                        break;
                    case SECUENCIA:
                        secuencia.agregar(p);
                        break;
                }

                // --- CAMBIO: Persistir inmediatamente en la BD
                try {
                    long idGenerado = dao.insert(p);
                    System.out.println("✓ Persona persistida con id=" + idGenerado);
                } catch (SQLException ex) {
                    System.out.println("⚠ No se pudo persistir la persona: " + ex.getMessage());
                }

                System.out.print("¿Cargar otra persona? (s/n): ");
                String seguir = teclado.nextLine().trim();
                if (seguir.equalsIgnoreCase("n")) break;
            }

            // --- CAMBIO: Recargar desde la BD y volcar a la estructura elegida
            List<Persona> desdeBD;
            try {
                desdeBD = dao.findAll();
            } catch (SQLException ex) {
                System.out.println("⚠ No se pudo leer desde la BD: " + ex.getMessage());
                // Si falla la BD, mostramos lo que ya estaba en memoria y salimos
                mostrarEstructura(destino, cola, pila, lista, secuencia);
                return;
            }

            // Para evitar mezclar lo interactivo con lo que viene de BD, reinstanciamos la estructura
            switch (destino) {
                case COLA:
                    cola = new Cola<>();
                    for (Persona px : desdeBD) cola.enqueue(px);
                    break;
                case PILA:
                    pila = new Pila<>();
                    for (Persona px : desdeBD) pila.push(px);
                    break;
                case LISTA:
                    lista = new ListaSimple<>();
                    for (Persona px : desdeBD) lista.insertarAlFinal(px);
                    break;
                case SECUENCIA:
                    secuencia = new Secuencia<>();
                    for (Persona px : desdeBD) secuencia.agregar(px);
                    break;
            }

            // 4) Mostrar la estructura resultante (datos desde BD)
            System.out.println();
            mostrarEstructura(destino, cola, pila, lista, secuencia);

            // --- (OPCIONAL) Ordenar por apellido si querés verlo ordenado ---
            // Si la estructura fue Secuencia, podés copiarla a array y ordenar:
            /*
            if (destino == Destino.SECUENCIA) {
                Persona[] arr = copiarAArray(secuencia);
                ordenarBurbujaPorApellido(arr);
                System.out.println("--- Lista Ordenada por Apellido ---");
                for (Persona persona : arr) {
                    System.out.println(persona);
                    System.out.println(persona.mostrarTipoPersona());
                }
            }
            */
        }
    }

    // ------------------- Mostrar estructura (extraído a método) -------------------
    // --- CAMBIO: helper para reducir duplicación
    private static void mostrarEstructura(Destino destino,
                                          Cola<Persona> cola,
                                          Pila<Persona> pila,
                                          ListaSimple<Persona> lista,
                                          Secuencia<Persona> secuencia) {
        switch (destino) {
            case COLA:
                System.out.println("---- Personas en la Cola (desde BD) ----");
                cola.mostrar();
                break;
            case PILA:
                System.out.println("---- Personas en la Pila (desde BD) ----");
                pila.mostrar();
                break;
            case LISTA:
                System.out.println("---- Personas en la Lista Simple (desde BD) ----");
                lista.mostrar();
                break;
            case SECUENCIA:
                System.out.println("---- Personas en la Secuencia (desde BD) ----");
                secuencia.mostrar();
                break;
        }
    }

    // ------------------- Métodos de apoyo -------------------

    private static Destino elegirDestino(Scanner teclado) {
        while (true) {
            System.out.println("¿A qué estructura querés cargar?");
            System.out.println("1 - Cola");
            System.out.println("2 - Pila");
            System.out.println("3 - Lista Simple");
            System.out.println("4 - Secuencia");
            String op = teclado.nextLine().trim();
            switch (op) {
                case "1": return Destino.COLA;
                case "2": return Destino.PILA;
                case "3": return Destino.LISTA;
                case "4": return Destino.SECUENCIA;
                default:
                    System.out.println("Opción inválida. Intentá de nuevo.");
            }
        }
    }

    /**
     * Crea una Persona (Alumno/Director/Profesor/Administrativo) reutilizando
     * tu misma lógica de preguntas/validaciones.
     */
    private static Persona crearPersonaInteractiva(Scanner teclado) {
        int tipoPersona = 0;
        while (true) {
            System.out.println("Ingreso tipo de Persona:");
            System.out.println("1 - Alumno.");
            System.out.println("2 - Director.");
            System.out.println("3 - Profesor.");
            System.out.println("4 - Administrativo.");
            String numeroAux = teclado.nextLine().trim();
            if (numeroAux.equals("1") || numeroAux.equals("2") || numeroAux.equals("3") || numeroAux.equals("4")) {
                tipoPersona = Integer.parseInt(numeroAux);
                break;
            } else {
                System.out.println("Opción inválida. Intente nuevamente.");
            }
        }

        System.out.print("Ingresá el nombre: ");
        String nombre = teclado.nextLine();

        System.out.print("Ingresá el apellido: ");
        String apellido = teclado.nextLine();

        String tipoDoc = "";
        int codTipoDocumento = 0;
        while (true) {
            System.out.print("Ingresa el tipo de documento (1-DNI, 2-LC, 3-LE): ");
            String s = teclado.nextLine().trim();
            if (s.equals("1") || s.equals("2") || s.equals("3")) {
                codTipoDocumento = Integer.parseInt(s);
                break;
            } else {
                System.out.println("Opción inválida, intente nuevamente.");
            }
        }

        switch (codTipoDocumento) {
            case 1: tipoDoc = "DNI"; break;
            case 2: tipoDoc = "LC";  break;
            case 3: tipoDoc = "LE";  break;
        }

        int dniNumero = 0;
        while (true) {
            try {
                System.out.print("Ingresar el número de documento: ");
                dniNumero = Integer.parseInt(teclado.nextLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, ingrese un número válido...");
            }
        }

        System.out.println("Ingrese la Fecha de Nacimiento: ");
        LocalDate fechaNacimiento = obtenerFecha(teclado);
        int edad = calcularEdad(fechaNacimiento);

        switch (tipoPersona) {
            case 1: { // Alumno
                int cantidadCursos = 0;
                while (true) {
                    try {
                        System.out.print("Ingrese la cantidad de cursos: ");
                        cantidadCursos = Integer.parseInt(teclado.nextLine());
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Entrada inválida. Por favor, ingrese un número válido...");
                    }
                }
                String[] cursos = agregarCursos(cantidadCursos, teclado);
                return new Alumno(nombre, apellido, new Dni(tipoDoc, dniNumero), edad, cursos);
            }
            case 2: { // Director
                System.out.println("Ingrese la Fecha de inicio del Cargo: ");
                LocalDate fechaCargoDirector = obtenerFecha(teclado);

                System.out.print("Ingrese la Carrera encargada: ");
                String carrera = teclado.nextLine();

                float sueldoDir = 0f;
                while (true) {
                    try {
                        System.out.print("Ingrese el Sueldo: ");
                        sueldoDir = Float.parseFloat(teclado.nextLine());
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Entrada inválida. Por favor, ingrese un número válido...");
                    }
                }

                return new Director(nombre, apellido, new Dni(tipoDoc, dniNumero), edad, fechaCargoDirector, sueldoDir, carrera);
            }
            case 3: { // Profesor
                System.out.println("Ingrese la Fecha de inicio del Cargo: ");
                LocalDate fechaCargoProf = obtenerFecha(teclado);

                float sueldoProf = 0f;
                while (true) {
                    try {
                        System.out.print("Ingrese el Sueldo: ");
                        sueldoProf = Float.parseFloat(teclado.nextLine());
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Entrada inválida. Por favor, ingrese un número válido...");
                    }
                }

                int cantidadCursosProf = 0;
                while (true) {
                    try {
                        System.out.print("Ingrese la cantidad de cursos: ");
                        cantidadCursosProf = Integer.parseInt(teclado.nextLine());
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Entrada inválida. Por favor, ingrese un número válido...");
                    }
                }
                String[] cursosProf = agregarCursos(cantidadCursosProf, teclado);
                return new Profesor(nombre, apellido, new Dni(tipoDoc, dniNumero), edad, fechaCargoProf, sueldoProf, cursosProf);
            }
            case 4: { // Administrativo
                System.out.println("Ingrese la Fecha de inicio del Cargo: ");
                LocalDate fechaCargoAdmin = obtenerFecha(teclado);

                float sueldoAdmin = 0f;
                while (true) {
                    try {
                        System.out.print("Ingrese el Sueldo: ");
                        sueldoAdmin = Float.parseFloat(teclado.nextLine());
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Entrada inválida. Por favor, ingrese un número válido...");
                    }
                }

                return new Administrativo(nombre, apellido, new Dni(tipoDoc, dniNumero), edad, fechaCargoAdmin, sueldoAdmin);
            }
        }

        // No debería llegar acá
        throw new IllegalStateException("Tipo de persona inválido");
    }

    // --------- (Tus) utilitarios existentes ---------

    private static void ordenarBurbujaPorApellido(Persona[] personas) {
        int n = personas.length;
        boolean huboIntercambio;
        do {
            huboIntercambio = false;
            for (int i = 0; i < n - 1; i++) {
                String a1 = personas[i].getApellido();
                String a2 = personas[i + 1].getApellido();
                if (a1.compareToIgnoreCase(a2) > 0) {
                    Persona aux = personas[i];
                    personas[i] = personas[i + 1];
                    personas[i + 1] = aux;
                    huboIntercambio = true;
                }
            }
            n--; // el mayor "flota" al final en cada pasada
        } while (huboIntercambio);
    }

    private static LocalDate obtenerFecha(Scanner teclado) {
        int anio, mes, dia;
        int anioActual = LocalDate.now().getYear();

        while (true) {
            try {
                System.out.print("Ingrese el año (1900-" + anioActual + "): ");
                anio = Integer.parseInt(teclado.nextLine());
                if (anio < 1900 || anio > anioActual) {
                    System.out.println("Año inválido. Debe estar entre 1900 y " + anioActual + ".");
                    continue;
                }

                System.out.print("Ingrese el mes en número (1-12, ej: 1 para enero): ");
                mes = Integer.parseInt(teclado.nextLine());
                if (mes < 1 || mes > 12) {
                    System.out.println("Mes inválido. Debe estar entre 1 y 12.");
                    continue;
                }

                YearMonth yearMonthObject = YearMonth.of(anio, mes);
                int diasEnMes = yearMonthObject.lengthOfMonth();

                System.out.print("Ingrese el día: ");
                dia = Integer.parseInt(teclado.nextLine());
                if (dia < 1 || dia > diasEnMes) {
                    System.out.println("Día inválido para el mes y año seleccionados. El día debe estar entre 1 y " + diasEnMes + ".");
                    continue;
                }

                return LocalDate.of(anio, mes, dia);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, ingrese un número válido...");
            } catch (Exception e) {
                System.out.println("Fecha inválida. Por favor, ingrese los datos correctamente.");
            }
        }
    }

    private static int calcularEdad(LocalDate fechaNacimiento) {
        LocalDate fechaActual = LocalDate.now();
        Period periodo = Period.between(fechaNacimiento, fechaActual);
        return periodo.getYears();
    }

    private static String[] agregarCursos(int cantidad, Scanner teclado) {
        String[] cursos = new String[cantidad];
        for (int i = 0; i < cursos.length; i++) {
            System.out.print("Ingrese el curso [" + (i + 1) + "]: ");
            cursos[i] = teclado.nextLine();
        }
        return cursos;
    }

    // Si querés ordenar lo cargado en Secuencia:
    private static Persona[] copiarAArray(Secuencia<Persona> secuencia) {
        Persona[] array = new Persona[secuencia.size()];
        for (int i = 0; i < secuencia.size(); i++) {
            array[i] = secuencia.obtener(i);
        }
        return array;
    }
}
