import java.util.Scanner;

class NodoLlamada {
    String nombreRutina;
    String tipoRetorno;
    NodoLlamada siguiente;

    public NodoLlamada(String nombreRutina, String tipoRetorno) {
        this.nombreRutina = nombreRutina;
        this.tipoRetorno = tipoRetorno;
        this.siguiente = null;
    }

    public String etiqueta() {
        return nombreRutina + "():" + tipoRetorno;
    }
}

class PilaLlamadas {
    private NodoLlamada tope;
    private int size;

    public PilaLlamadas() {
        this.tope = null;
        this.size = 0;
    }

    public boolean estaVacia() {
        return tope == null;
    }

    public int size() {
        return size;
    }

    // PUSH: entra a una rutina
    public void pushCall(String nombreRutina, String tipoRetorno) {
        NodoLlamada nuevo = new NodoLlamada(nombreRutina, tipoRetorno);
        nuevo.siguiente = tope;
        tope = nuevo;
        size++;
    }

    // PEEK: rutina actual (la que "está ejecutándose")
    public NodoLlamada currentRoutine() {
        return tope;
    }

    // POP: retorna de una rutina
    public NodoLlamada returnFromCall() {
        if (estaVacia()) return null;
        NodoLlamada salida = tope;
        tope = tope.siguiente;
        salida.siguiente = null;
        size--;
        return salida;
    }

    public void clear() {
        while (!estaVacia()) {
            returnFromCall();
        }
    }

    // Imprime como un "stack trace" simple (tope primero)
    public void printStack() {
        if (estaVacia()) {
            System.out.println("Pila vacía (no hay rutinas activas).");
            return;
        }
        System.out.println("=== PILA DE LLAMADAS (TOP -> BOTTOM) ===");
        NodoLlamada aux = tope;
        int i = 1;
        while (aux != null) {
            System.out.println(i + ". " + aux.etiqueta());
            aux = aux.siguiente;
            i++;
        }
        System.out.println("========================================");
    }
}

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        PilaLlamadas pila = new PilaLlamadas();

        // Simulación típica: el programa inicia en main()
        pila.pushCall("main", "void");

        int opcion;
        do {
            menu();
            opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1 -> entrarRutina(pila);
                case 2 -> retornarRutina(pila);
                case 3 -> verRutinaActual(pila);
                case 4 -> pila.printStack();
                case 5 -> simularCadena(pila);
                case 6 -> vaciarPila(pila);
                case 0 -> salir(pila);
                default -> System.out.println("Opción inválida.");
            }

        } while (opcion != 0);
    }

    private static void menu() {
        System.out.println("\n========= MENÚ - PILA DE LLAMADAS =========");
        System.out.println("1) Entrar a rutina (PUSH)");
        System.out.println("2) Retornar de rutina (POP)");
        System.out.println("3) Ver rutina actual (PEEK)");
        System.out.println("4) Mostrar pila completa (stack trace)");
        System.out.println("5) Simular cadena A->B->C y retorno");
        System.out.println("6) Vaciar pila (CLEAR) [deja main]");
        System.out.println("0) Salir");
        System.out.println("==========================================");
    }

    private static void entrarRutina(PilaLlamadas pila) {
        System.out.println("\n--- Entrar a rutina (PUSH) ---");
        String nombre = leerTexto("Nombre de la rutina (sin paréntesis): ");
        String retorno = leerTexto("Tipo de retorno (ej: void, int, boolean, String): ");
        pila.pushCall(nombre, retorno);
        System.out.println("Se apiló: " + nombre + "():" + retorno);
    }

    private static void retornarRutina(PilaLlamadas pila) {
        System.out.println("\n--- Retornar de rutina (POP) ---");
        NodoLlamada actual = pila.currentRoutine();
        if (actual == null) {
            System.out.println("No hay rutinas activas.");
            return;
        }
        if ("main".equals(actual.nombreRutina) && pila.size() == 1) {
            System.out.println("No puede retornar de main mientras el programa está activo.");
            return;
        }

        NodoLlamada salida = pila.returnFromCall();
        System.out.println("Retornó de: " + salida.etiqueta());

        NodoLlamada nuevoActual = pila.currentRoutine();
        if (nuevoActual != null) {
            System.out.println("Ahora se reanuda: " + nuevoActual.etiqueta());
        }
    }

    private static void verRutinaActual(PilaLlamadas pila) {
        System.out.println("\n--- Rutina actual (PEEK) ---");
        NodoLlamada actual = pila.currentRoutine();
        if (actual == null) {
            System.out.println("Pila vacía.");
        } else {
            System.out.println("Rutina en ejecución: " + actual.etiqueta());
        }
    }

    private static void simularCadena(PilaLlamadas pila) {
        System.out.println("\n--- Simulación A->B->C y retorno ---");
        pila.pushCall("A", "void");
        pila.pushCall("B", "int");
        pila.pushCall("C", "boolean");
        System.out.println("Se apilaron A, B, C.");
        pila.printStack();

        System.out.println("\nRetornando...");
        System.out.println(pila.returnFromCall().etiqueta());
        System.out.println(pila.returnFromCall().etiqueta());
        System.out.println(pila.returnFromCall().etiqueta());

        System.out.println("\nEstado final:");
        pila.printStack();
    }

    private static void vaciarPila(PilaLlamadas pila) {
        System.out.println("\n--- Vaciar pila (CLEAR) ---");
        while (pila.size() > 1) {
            pila.returnFromCall();
        }
        System.out.println("Pila vaciada (se mantiene main).");
        pila.printStack();
    }

    private static void salir(PilaLlamadas pila) {
        System.out.println("\n--- Saliendo ---");
        pila.clear();
        System.out.println("Programa finalizado.");
    }

    // ==================== Helpers de entrada ====================

    private static int leerEntero(String msg) {
        while (true) {
            System.out.print(msg);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número entero.");
            }
        }
    }

    private static String leerTexto(String msg) {
        while (true) {
            System.out.print(msg);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("No puede estar vacío.");
        }
    }
}