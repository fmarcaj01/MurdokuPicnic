import java.util.Scanner;

public class MurdokuPicnic {

    // Dimensiones del tablero
    static final int TAM = 7;

    // Constantes de elementos del escenario
    static final int VACIO = 0;
    static final int SILLA = 1;
    static final int ALFOMBRA = 2;
    static final int ARBOL = 3;
    static final int FLORES = 4;
    static final int PIEDRA = 5;
    static final int MESA = 6;

    // Constantes de zonas
    static final int PICNIC = 1;
    static final int JARDIN = 2;
    static final int ESTANQUE = 3;
    static final int CENADOR = 4;

    // Arrays paralelos de personajes
    static final char[] LETRAS = {'A', 'B', 'C', 'D', 'E', 'F', 'V'};
    static final String[] NOMBRES = {
        "Avery", "Bruno", "Christian", "Daphne", "Ethan", "Fabian", "Vicky"
    };
    static final String[] PISTAS = {
        "Estaba sobre una alfombra.",
        "Estaba sentado en una silla en el Cenador.",
        "Estaba en la Zona de picnic.",
        "Estaba junto a unas flores y junto a un árbol.",
        "Estaba sentado en una silla.",
        "Estaba en el Estanque. Estaba al norte de Ethan.",
        "Era la víctima. Estaba sola con el asesino."
    };

    // Solución definida en el código fuente (índices 0..6 paralelos a LETRAS)
    static final int[] SOLUCION_FILAS = {1, 6, 0, 2, 4, 3, 5};
    static final int[] SOLUCION_COLS  = {1, 4, 3, 6, 0, 2, 5};
    static final char ASESINO_SOLUCION = 'B';

    // Matriz de zonas (7x7)
    static final int[][] ZONAS = {
        {1, 1, 1, 1, 2, 2, 2},
        {1, 1, 1, 1, 2, 2, 2},
        {1, 1, 1, 3, 2, 2, 2},
        {1, 1, 3, 3, 3, 2, 2},
        {1, 1, 3, 3, 4, 4, 4},
        {1, 1, 1, 3, 4, 4, 4},
        {1, 1, 1, 1, 4, 4, 4}
    };

    // Matriz de elementos fijos del escenario (7x7)
    static final int[][] ELEMENTOS = {
        {0, 1, 1, 0, 4, 0, 4},
        {3, 2, 2, 0, 0, 0, 4},
        {0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 5, 0, 0, 3},
        {1, 0, 0, 0, 0, 0, 1},
        {0, 0, 0, 0, 0, 0, 1},
        {2, 2, 1, 0, 1, 6, 0}
    };

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        char[][] personajesTablero = new char[TAM][TAM];
        boolean[] colocados = new boolean[LETRAS.length];
        boolean partidaTerminada = false;

        System.out.println("=== MURDOKU: EL CASO DEL PICNIC ===");

        while (!partidaTerminada) {
            mostrarTablero(personajesTablero);
            mostrarEstadoPersonajes(personajesTablero, colocados);

            System.out.println("\n--- MENÚ DE ACCIONES ---");
            System.out.println("1. Colocar personaje");
            System.out.println("2. Retirar personaje");
            System.out.println("3. Resolver caso");
            System.out.println("0. Salir");

            int opcion = leerEntero(sc, "Elige una opción: ");

            switch (opcion) {
                case 1:
                    colocarPersonaje(sc, personajesTablero, colocados);
                    break;
                case 2:
                    retirarPersonaje(sc, personajesTablero, colocados);
                    break;
                case 3:
                    if (intentarResolverCaso(personajesTablero, colocados)) {
                        mostrarTablero(personajesTablero);
                        partidaTerminada = true;
                    }
                    break;
                case 0:
                    System.out.println("Has salido de la partida.");
                    partidaTerminada = true;
                    break;
                default:
                    System.out.println("Opción no válida. Introduce 1, 2, 3 o 0.");
            }
        }

        sc.close();
    }

    static void mostrarTablero(char[][] pTablero) {
        boolean[] filaOcupada = new boolean[TAM];
        boolean[] colOcupada = new boolean[TAM];

        for (int f = 0; f < TAM; f++) {
            for (int c = 0; c < TAM; c++) {
                if (pTablero[f][c] != '\0') {
                    filaOcupada[f] = true;
                    colOcupada[c] = true;
                }
            }
        }

        System.out.println("\n    1   2   3   4   5   6   7");
        imprimirBordeSuperior();

        for (int f = 0; f < TAM; f++) {
            System.out.print((f + 1) + " #");
            for (int c = 0; c < TAM; c++) {
                char simbolo = obtenerSimboloCasilla(f, c, pTablero, filaOcupada[f], colOcupada[c]);
                String separadorVertical;
                if (c == TAM - 1) {
                    separadorVertical = "#";
                } else if (ZONAS[f][c] != ZONAS[f][c + 1]) {
                    separadorVertical = "#";
                } else {
                    separadorVertical = "|";
                }
                System.out.print(" " + simbolo + " " + separadorVertical);
            }
            System.out.println();

            if (f < TAM - 1) {
                imprimirSeparadorHorizontal(f);
            } else {
                imprimirBordeSuperior();
            }
        }

        System.out.println("Leyenda: [S] Silla | [=] Alfombra | [T] Árbol | [*] Flores | [P] Piedra | [M] Mesa | [X] Fila/Col ocupada");
        System.out.println("Muros de zona: [#] y [===] delimitan Picnic (sup-izq), Jardín (sup-der), Estanque (centro) y Cenador (inf-der).");
    }

    static void imprimirBordeSuperior() {
        System.out.println("  +===+===+===+===+===+===+===+");
    }

    static void imprimirSeparadorHorizontal(int filaActual) {
        System.out.print("  +");
        for (int c = 0; c < TAM; c++) {
            if (ZONAS[filaActual][c] != ZONAS[filaActual + 1][c]) {
                System.out.print("===+");
            } else {
                System.out.print("---+");
            }
        }
        System.out.println();
    }

    static char obtenerSimboloCasilla(int f, int c, char[][] pTablero, boolean fOcup, boolean cOcup) {
        if (pTablero[f][c] != '\0') {
            return pTablero[f][c];
        }
        switch (ELEMENTOS[f][c]) {
            case SILLA:
                return 'S';
            case ALFOMBRA:
                return '=';
            case ARBOL:
                return 'T';
            case FLORES:
                return '*';
            case PIEDRA:
                return 'P';
            case MESA:
                return 'M';
            default:
                return (fOcup || cOcup) ? 'X' : ' ';
        }
    }

    static void mostrarEstadoPersonajes(char[][] pTablero, boolean[] colocados) {
        System.out.println("\n--- PERSONAJES PENDIENTES ---");
        boolean hayPendientes = false;
        for (int i = 0; i < LETRAS.length; i++) {
            if (!colocados[i]) {
                hayPendientes = true;
                System.out.println("  [" + LETRAS[i] + "] " + NOMBRES[i] + " -> " + PISTAS[i]);
            }
        }
        if (!hayPendientes) {
            System.out.println("  Todos los personajes están colocados. Ya puedes intentar resolver el caso.");
        }

        boolean hayColocados = false;
        for (boolean c : colocados) {
            if (c) {
                hayColocados = true;
                break;
            }
        }
        if (hayColocados) {
            System.out.println("\n--- PERSONAJES COLOCADOS ---");
            for (int i = 0; i < LETRAS.length; i++) {
                if (colocados[i]) {
                    int[] pos = buscarPosicionPersonaje(LETRAS[i], pTablero);
                    System.out.println("  [" + LETRAS[i] + "] " + NOMBRES[i]
                            + " en (" + (pos[0] + 1) + ", " + (pos[1] + 1) + ") - "
                            + obtenerNombreZona(ZONAS[pos[0]][pos[1]]));
                }
            }
        }
    }

    static String obtenerNombreZona(int idZona) {
        switch (idZona) {
            case PICNIC:
                return "Zona de picnic";
            case JARDIN:
                return "Jardín";
            case ESTANQUE:
                return "Estanque";
            case CENADOR:
                return "Cenador";
            default:
                return "Desconocida";
        }
    }

    static void colocarPersonaje(Scanner sc, char[][] pTablero, boolean[] colocados) {
        char letra = leerLetraPersonaje(sc, "Introduce la letra del personaje a colocar: ");
        int idx = buscarIndicePersonaje(letra);

        if (idx == -1) {
            System.out.println("Error: No existe ningún personaje con la letra '" + letra + "'.");
            return;
        }
        if (colocados[idx]) {
            System.out.println("Error: " + NOMBRES[idx] + " ya está colocado en el tablero.");
            return;
        }

        int filaUsuario = leerEntero(sc, "Introduce la fila (1-7): ");
        int colUsuario = leerEntero(sc, "Introduce la columna (1-7): ");

        // 1. Comprobar límites del tablero
        if (filaUsuario < 1 || filaUsuario > TAM || colUsuario < 1 || colUsuario > TAM) {
            System.out.println("Error: Coordenadas fuera de los límites del tablero (deben estar entre 1 y 7).");
            return;
        }

        int f = filaUsuario - 1;
        int c = colUsuario - 1;

        // 2. Comprobar que la casilla no contenga otro personaje
        if (pTablero[f][c] != '\0') {
            System.out.println("Error: La casilla (" + filaUsuario + ", " + colUsuario + ") ya está ocupada por otro personaje.");
            return;
        }

        // 3. Comprobar que la casilla sea transitable (Vacío, Silla o Alfombra)
        if (!esTransitable(ELEMENTOS[f][c])) {
            System.out.println("Error: La casilla no es transitable (contiene un obstáculo).");
            return;
        }

        // 4 y 5. Comprobar que no haya otro personaje en la misma fila o columna
        for (int i = 0; i < TAM; i++) {
            if (pTablero[f][i] != '\0') {
                System.out.println("Error: Ya hay otro personaje en la fila " + filaUsuario + ".");
                return;
            }
            if (pTablero[i][c] != '\0') {
                System.out.println("Error: Ya hay otro personaje en la columna " + colUsuario + ".");
                return;
            }
        }

        // 7. Comprobar condiciones particulares del personaje
        if (!cumplePista(letra, f, c, pTablero)) {
            return;
        }

        // Movimiento válido
        pTablero[f][c] = letra;
        colocados[idx] = true;
        System.out.println("OK: " + NOMBRES[idx] + " colocado en (" + filaUsuario + ", " + colUsuario + ").");
    }

    static boolean esTransitable(int elemento) {
        return elemento == VACIO || elemento == SILLA || elemento == ALFOMBRA;
    }

    static boolean cumplePista(char letra, int f, int c, char[][] pTablero) {
        switch (letra) {
            case 'A':
                if (ELEMENTOS[f][c] != ALFOMBRA) {
                    System.out.println("Error de pista: Avery debe estar sobre una alfombra (=).");
                    return false;
                }
                break;

            case 'B':
                if (ELEMENTOS[f][c] != SILLA || ZONAS[f][c] != CENADOR) {
                    System.out.println("Error de pista: Bruno debe estar sentado en una silla (S) en el Cenador.");
                    return false;
                }
                break;

            case 'C':
                if (ZONAS[f][c] != PICNIC) {
                    System.out.println("Error de pista: Christian debe estar en la Zona de picnic.");
                    return false;
                }
                break;

            case 'D':
                if (!tieneElementoAdyacenteMismaZona(f, c, FLORES) || !tieneElementoAdyacenteMismaZona(f, c, ARBOL)) {
                    System.out.println("Error de pista: Daphne debe estar junto a unas flores (*) y junto a un árbol (T) en su misma zona.");
                    return false;
                }
                break;

            case 'E':
                if (ELEMENTOS[f][c] != SILLA) {
                    System.out.println("Error de pista: Ethan debe estar sentado en una silla (S).");
                    return false;
                }
                if (f == 0) {
                    System.out.println("Error de pista: Si Ethan está en la fila 1, Fabian no podrá situarse al norte de él.");
                    return false;
                }
                int[] posF = buscarPosicionPersonaje('F', pTablero);
                if (posF[0] != -1 && posF[0] >= f) {
                    System.out.println("Error de pista: Fabian debe estar al norte de Ethan (en una fila superior).");
                    return false;
                }
                break;

            case 'F':
                if (ZONAS[f][c] != ESTANQUE) {
                    System.out.println("Error de pista: Fabian debe estar en el Estanque.");
                    return false;
                }
                if (f == TAM - 1) {
                    System.out.println("Error de pista: Si Fabian está en la fila 7, Ethan no podrá situarse al sur de él.");
                    return false;
                }
                int[] posE = buscarPosicionPersonaje('E', pTablero);
                if (posE[0] != -1 && f >= posE[0]) {
                    System.out.println("Error de pista: Fabian debe estar al norte de Ethan (en una fila superior).");
                    return false;
                }
                break;

            case 'V':
                // La condición de Vicky se evalúa al completar todos los personajes
                break;
        }
        return true;
    }

    static boolean tieneElementoAdyacenteMismaZona(int f, int c, int elementoObjetivo) {
        int[] df = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        for (int i = 0; i < 4; i++) {
            int nf = f + df[i];
            int nc = c + dc[i];
            if (nf >= 0 && nf < TAM && nc >= 0 && nc < TAM) {
                if (ZONAS[nf][nc] == ZONAS[f][c] && ELEMENTOS[nf][nc] == elementoObjetivo) {
                    return true;
                }
            }
        }
        return false;
    }

    static void retirarPersonaje(Scanner sc, char[][] pTablero, boolean[] colocados) {
        char letra = leerLetraPersonaje(sc, "Introduce la letra del personaje a retirar: ");
        int idx = buscarIndicePersonaje(letra);

        if (idx == -1) {
            System.out.println("Error: No existe ningún personaje con la letra '" + letra + "'.");
            return;
        }
        if (!colocados[idx]) {
            System.out.println("Error: " + NOMBRES[idx] + " no está colocado en el tablero.");
            return;
        }

        int[] pos = buscarPosicionPersonaje(letra, pTablero);
        if (pos[0] != -1) {
            pTablero[pos[0]][pos[1]] = '\0';
            colocados[idx] = false;
            System.out.println("OK: " + NOMBRES[idx] + " ha sido retirado del tablero.");
        }
    }

    static boolean intentarResolverCaso(char[][] pTablero, boolean[] colocados) {
        // Verificar que los 7 personajes estén colocados
        int faltan = 0;
        for (boolean c : colocados) {
            if (!c) {
                faltan++;
            }
        }
        if (faltan > 0) {
            System.out.println("No se puede resolver todavía: faltan " + faltan + " personaje(s) por colocar.");
            return false;
        }

        // Verificar que todas las pistas individuales se cumplan
        for (int i = 0; i < LETRAS.length; i++) {
            int[] pos = buscarPosicionPersonaje(LETRAS[i], pTablero);
            if (!cumplePista(LETRAS[i], pos[0], pos[1], pTablero)) {
                System.out.println("Intento fallido: no se cumplen todas las pistas particulares.");
                return false;
            }
        }

        // Comprobar condición de Vicky: debe estar sola con el asesino en su zona
        int[] posVicky = buscarPosicionPersonaje('V', pTablero);
        int zonaVicky = ZONAS[posVicky[0]][posVicky[1]];

        int acompanantes = 0;
        char sospechosoConVicky = '\0';

        for (int f = 0; f < TAM; f++) {
            for (int c = 0; c < TAM; c++) {
                if (pTablero[f][c] != '\0' && pTablero[f][c] != 'V' && ZONAS[f][c] == zonaVicky) {
                    acompanantes++;
                    sospechosoConVicky = pTablero[f][c];
                }
            }
        }

        if (acompanantes == 1) {
            int idxAsesino = buscarIndicePersonaje(sospechosoConVicky);
            System.out.println("\n==========================================");
            System.out.println("¡CASO RESUELTO CON ÉXITO!");
            System.out.println("Vicky estaba a solas en " + obtenerNombreZona(zonaVicky)
                    + " con " + NOMBRES[idxAsesino] + " (" + sospechosoConVicky + ").");
            System.out.println("EL ASESINO ES: " + NOMBRES[idxAsesino].toUpperCase() + ".");
            System.out.println("==========================================");
            return true;
        } else {
            System.out.println("Intento fallido: Vicky está en " + obtenerNombreZona(zonaVicky)
                    + " acompañada de " + acompanantes + " persona(s), y debe estar sola con exactamente 1.");
            return false;
        }
    }

    static int buscarIndicePersonaje(char letra) {
        char upper = Character.toUpperCase(letra);
        for (int i = 0; i < LETRAS.length; i++) {
            if (LETRAS[i] == upper) {
                return i;
            }
        }
        return -1;
    }

    static int[] buscarPosicionPersonaje(char letra, char[][] pTablero) {
        for (int f = 0; f < TAM; f++) {
            for (int c = 0; c < TAM; c++) {
                if (pTablero[f][c] == letra) {
                    return new int[]{f, c};
                }
            }
        }
        return new int[]{-1, -1};
    }

    static int leerEntero(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (sc.hasNextInt()) {
                return sc.nextInt();
            } else {
                System.out.println("Error: Debes introducir un número entero.");
                sc.next();
            }
        }
    }

    static char leerLetraPersonaje(Scanner sc, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.next().trim();
            if (entrada.length() == 1 && Character.isLetter(entrada.charAt(0))) {
                return Character.toUpperCase(entrada.charAt(0));
            }
            System.out.println("Error: Introduce una única letra válida (A, B, C, D, E, F o V).");
        }
    }
}