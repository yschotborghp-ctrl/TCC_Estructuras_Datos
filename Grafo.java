/****************************************************************************
 * Palabra de honor:
 * - No he discutido ni mostrado el código de mi programa con alguien que no sea mi
 *   compañero de CIPA, Profesor o con el monitor asignado a este curso.
 * - No he utilizado código obtenido de otro u otros estudiantes,
 *   o cualquier otra fuente no autorizada, ya sea modificado o sin modificar.
 * - Si llego a hacer uso de código de IA Generativa, debo indicar con exactitud
 *   qué análisis del código realicé.
 * - Si cualquier código o documentación utilizada en mi programa no es de mi autoría,
 *   debo señalarlo claramente con una cita apropiada en los comentarios de mi programa.
 * - No copio y pego código de IA generativa sin analizarlo.
 *
 * Rey David Borrego Pérez - CÓDIGO ESTUDIANTIL PENDIENTE (integrante 1)
 * NOMBRE Y CÓDIGO PENDIENTES (integrante 2, si aplica)
 *
 ****************************************************************************/

/**
 * TAD Grafo ponderado no dirigido para el Sistema de Rutas de Entrega
 * Urbana.
 *
 * CÓDIGO BASE — Proyecto de Fin de Curso (Opción A: Grafos y Dijkstra).
 *
 * Implementación completa de los métodos del TAD Grafo, conservando
 * las firmas, los atributos y los métodos de apoyo del código base.
 *
 * Representación interna: matriz de adyacencia propia (double[][]),
 * sin usar ninguna colección de java.util (no ArrayList, no
 * LinkedList, no HashMap, no Queue, no Stack). Los vértices se
 * almacenan en la clase Lista<T> ya construida en la actividad de
 * Digiturno; los recorridos usan las clases Cola<T> y Pila<T> también
 * reutilizadas de esa actividad.
 *
 * Convención de la matriz: distancias[i][j] contiene la distancia de
 * la calle entre el vértice de índice i y el de índice j, o el valor
 * SIN_CONEXION (-1.0) si no existe una calle directa entre ellos. Por
 * ser un grafo NO dirigido, cada arista debe reflejarse en ambas
 * posiciones simétricas: distancias[i][j] y distancias[j][i].
 *
 * Para verificar tu trabajo sin abrir la interfaz gráfica, ejecuta la
 * clase Pruebas (Pruebas.java), que contiene una serie de casos con
 * su resultado esperado. Para probarlo con la interfaz gráfica
 * completa, ejecuta la clase VentanaPrincipal (Main).
 */
public class Grafo {

    /** Valor centinela: indica que no existe conexión directa entre dos vértices. */
    public static final double SIN_CONEXION = -1.0;

    private Lista<Vertice> vertices;
    private double[][] distancias;
    private int capacidad;
    private Lista<ConsultaRuta> historialConsultas;

    public Grafo() {
        vertices = new Lista<>();
        capacidad = 10;
        distancias = new double[capacidad][capacidad];
        inicializarMatriz(distancias, capacidad);
        historialConsultas = new Lista<>();
    }

    // ----------------------------------------------------------------
    // Métodos de apoyo del código base.
    // ----------------------------------------------------------------

    private void inicializarMatriz(double[][] m, int tamano) {
        for (int i = 0; i < tamano; i++) {
            for (int j = 0; j < tamano; j++) {
                m[i][j] = SIN_CONEXION;
            }
        }
    }

    /**
     * Duplica la capacidad de la matriz de adyacencia cuando se llena,
     * conservando los datos existentes. Llámalo desde tu propio
     * método agregarVertice() antes de registrar un vértice nuevo,
     * si vertices.tamano() ya alcanzó la capacidad actual.
     */
    private void asegurarCapacidad() {
        if (vertices.tamano() < capacidad) return;
        int nuevaCapacidad = capacidad * 2;
        double[][] nuevaMatriz = new double[nuevaCapacidad][nuevaCapacidad];
        inicializarMatriz(nuevaMatriz, nuevaCapacidad);
        for (int i = 0; i < capacidad; i++) {
            for (int j = 0; j < capacidad; j++) {
                nuevaMatriz[i][j] = distancias[i][j];
            }
        }
        distancias = nuevaMatriz;
        capacidad = nuevaCapacidad;
    }

    /**
     * Busca la posición (índice) de un vértice por su nombre.
     * @return el índice en la Lista de vértices, o -1 si no existe.
     */
    private int indiceDe(String nombre) {
        for (int i = 0; i < vertices.tamano(); i++) {
            if (vertices.obtener(i).getNombre().equals(nombre)) return i;
        }
        return -1;
    }

    /** Cantidad de vértices actualmente en el grafo. */
    public int cantidadVertices() { return vertices.tamano(); }

    /** Vértice almacenado en la posición indicada. */
    public Vertice obtenerVertice(int indice) { return vertices.obtener(indice); }

    /** Valor crudo de la matriz de adyacencia entre las posiciones i y j (uso del PanelMapa). */
    public double obtenerPeso(int i, int j) { return distancias[i][j]; }

    /** Agrega una consulta de ruta ya calculada al historial en memoria. */
    public void agregarConsultaAlHistorial(ConsultaRuta c) { historialConsultas.agregar(c); }

    public Lista<ConsultaRuta> getHistorialConsultas() { return historialConsultas; }

    // ----------------------------------------------------------------
    // Método 1: agregarVertice
    // ----------------------------------------------------------------
    /**
     * Método 1 - Agrega un nuevo punto (vértice) al grafo.
     *
     * Debes:
     *  1) Verificar que no exista ya un vértice con ese nombre (usa
     *     indiceDe(nombre) == -1); si ya existe, retorna false.
     *  2) Llamar a asegurarCapacidad() para garantizar espacio en la
     *     matriz antes de agregar el nuevo vértice.
     *  3) Agregar el nuevo Vertice(nombre, x, y) a la Lista "vertices"
     *     usando el método agregar(...).
     *  4) Retornar true.
     *
     * No necesitas tocar la matriz de distancias aquí: al crearse ya
     * quedó inicializada con SIN_CONEXION en todas las posiciones, y
     * asegurarCapacidad() ya se encarga de preservar ese valor si la
     * matriz crece.
     *
     * @return true si se agregó correctamente, false si ya existía un vértice con ese nombre.
     */
    public boolean agregarVertice(String nombre, int x, int y) {
        if (nombre == null || nombre.trim().isEmpty() || indiceDe(nombre) != -1) {
            return false;
        }
        asegurarCapacidad();
        vertices.agregar(new Vertice(nombre, x, y));
        return true;
    }

    // ----------------------------------------------------------------
    // Método 2: eliminarVertice
    // ----------------------------------------------------------------
    /**
     * Método 2 - Elimina un punto (vértice) del grafo, junto con todas
     * las calles que llegaban o salían de él.
     *
     * Debes:
     *  1) Buscar el índice del vértice con indiceDe(nombre); si no
     *     existe (-1), retorna false.
     *  2) Construir una nueva Lista<Vertice> que contenga todos los
     *     vértices actuales EXCEPTO el que se va a eliminar.
     *  3) Construir una nueva matriz double[capacidad][capacidad],
     *     inicializada con SIN_CONEXION (usa inicializarMatriz), y
     *     copiar allí los valores de la matriz actual, saltando la
     *     fila y la columna que corresponden al vértice eliminado
     *     (esto "cierra el hueco" dejado por el vértice eliminado).
     *  4) Reemplazar el campo "vertices" por la nueva lista y
     *     "distancias" por la nueva matriz.
     *  5) Retornar true.
     *
     * Pista: necesitas dos contadores independientes (uno para las
     * filas y otro para las columnas de la nueva matriz) que solo
     * avancen cuando NO estés en la fila/columna del vértice eliminado.
     *
     * @return true si se eliminó correctamente, false si el vértice no existía.
     */
    public boolean eliminarVertice(String nombre) {
        int indiceEliminado = indiceDe(nombre);
        if (indiceEliminado == -1) return false;

        int cantidadAnterior = vertices.tamano();
        Lista<Vertice> nuevosVertices = new Lista<>();
        for (int i = 0; i < cantidadAnterior; i++) {
            if (i != indiceEliminado) nuevosVertices.agregar(vertices.obtener(i));
        }

        double[][] nuevasDistancias = new double[capacidad][capacidad];
        inicializarMatriz(nuevasDistancias, capacidad);
        int nuevaFila = 0;
        for (int fila = 0; fila < cantidadAnterior; fila++) {
            if (fila == indiceEliminado) continue;
            int nuevaColumna = 0;
            for (int columna = 0; columna < cantidadAnterior; columna++) {
                if (columna == indiceEliminado) continue;
                nuevasDistancias[nuevaFila][nuevaColumna] = distancias[fila][columna];
                nuevaColumna++;
            }
            nuevaFila++;
        }

        vertices = nuevosVertices;
        distancias = nuevasDistancias;
        return true;
    }

    // ----------------------------------------------------------------
    // Método 3: agregarArista
    // ----------------------------------------------------------------
    /**
     * Método 3 - Registra una calle (arista) entre dos puntos existentes.
     *
     * Debes:
     *  1) Obtener los índices de v1 y v2 con indiceDe(...); si alguno
     *     no existe (-1), retorna false.
     *  2) Registrar la distancia en AMBAS direcciones de la matriz
     *     (distancias[i][j] y distancias[j][i]), ya que el grafo es
     *     no dirigido.
     *  3) Retornar true.
     *
     * @return true si se agregó correctamente, false si algún vértice no existe.
     */
    public boolean agregarArista(String v1, String v2, double distancia) {
        int i = indiceDe(v1);
        int j = indiceDe(v2);
        if (i == -1 || j == -1 || i == j || distancia < 0) return false;
        distancias[i][j] = distancia;
        distancias[j][i] = distancia;
        return true;
    }

    // ----------------------------------------------------------------
    // Método 4: eliminarArista
    // ----------------------------------------------------------------
    /**
     * Método 4 - Elimina la calle (arista) entre dos puntos.
     *
     * Debes:
     *  1) Obtener los índices de v1 y v2; si alguno no existe, retorna false.
     *  2) Asignar SIN_CONEXION en ambas direcciones de la matriz.
     *  3) Retornar true.
     *
     * @return true si se eliminó correctamente, false si algún vértice no existe.
     */
    public boolean eliminarArista(String v1, String v2) {
        int i = indiceDe(v1);
        int j = indiceDe(v2);
        if (i == -1 || j == -1) return false;
        distancias[i][j] = SIN_CONEXION;
        distancias[j][i] = SIN_CONEXION;
        return true;
    }

    // ----------------------------------------------------------------
    // Método 5: sonAdyacentes
    // ----------------------------------------------------------------
    /**
     * Método 5 - Consulta si existe una calle directa entre dos puntos.
     *
     * Debes:
     *  1) Obtener los índices de v1 y v2; si alguno no existe, retorna false.
     *  2) Retornar true si distancias[i][j] es distinto de SIN_CONEXION.
     */
    public boolean sonAdyacentes(String v1, String v2) {
        int i = indiceDe(v1);
        int j = indiceDe(v2);
        return i != -1 && j != -1 && distancias[i][j] != SIN_CONEXION;
    }

    // ----------------------------------------------------------------
    // Método 6: grado
    // ----------------------------------------------------------------
    /**
     * Método 6 - Calcula el grado de un vértice: cuántas calles lo conectan.
     *
     * Debes:
     *  1) Obtener el índice de v; si no existe, retorna -1.
     *  2) Recorrer la fila correspondiente de la matriz, contando
     *     cuántas posiciones (distintas de la propia diagonal) tienen
     *     un valor distinto de SIN_CONEXION.
     *  3) Retornar ese conteo.
     */
    public int grado(String v) {
        int indice = indiceDe(v);
        if (indice == -1) return -1;
        int resultado = 0;
        for (int j = 0; j < vertices.tamano(); j++) {
            if (j != indice && distancias[indice][j] != SIN_CONEXION) resultado++;
        }
        return resultado;
    }

    // ----------------------------------------------------------------
    // Método 7: recorridoBFS
    // ----------------------------------------------------------------
    /**
     * Método 7 - Recorre el grafo en anchura (BFS) desde un punto.
     *
     * Debes implementar el algoritmo tal como se describe a
     * continuación (mismo algoritmo del problemario de referencia):
     *  1. Marcar el vértice de partida.
     *  2. Meter el vértice de partida en una Cola<Integer> (encolar el
     *     ÍNDICE del vértice, no su nombre).
     *  3. Repetir mientras la cola no esté vacía:
     *     a. Desencolar un índice w; agregar su nombre al resultado.
     *     b. Recorrer todos los vértices j adyacentes a w (usa la
     *        matriz: distancias[w][j] != SIN_CONEXION) que NO estén
     *        marcados; márcalos y enconlarlos.
     *  4. Retornar el resultado.
     *
     * Usa un arreglo boolean[] del tamaño de cantidadVertices() para
     * llevar el control de qué vértices ya están marcados.
     *
     * @param origen nombre del vértice de partida.
     * @return una Lista con los nombres de los vértices en el orden en que fueron visitados.
     */
    public Lista<String> recorridoBFS(String origen) {
        Lista<String> resultado = new Lista<>();
        int inicio = indiceDe(origen);
        if (inicio == -1) return resultado;

        boolean[] marcado = new boolean[vertices.tamano()];
        Cola<Integer> pendientes = new Cola<>();
        marcado[inicio] = true;
        pendientes.encolar(inicio);

        while (!pendientes.estaVacia()) {
            int actual = pendientes.desencolar();
            resultado.agregar(vertices.obtener(actual).getNombre());
            for (int j = 0; j < vertices.tamano(); j++) {
                if (!marcado[j] && distancias[actual][j] != SIN_CONEXION) {
                    marcado[j] = true;
                    pendientes.encolar(j);
                }
            }
        }
        return resultado;
    }

    // ----------------------------------------------------------------
    // Método 8: recorridoDFS
    // ----------------------------------------------------------------
    /**
     * Método 8 - Recorre el grafo en profundidad (DFS) desde un punto.
     *
     * Emplea el mismo esquema del método 7 (recorridoBFS), con
     * una única diferencia: en vez de una Cola<Integer> debes usar una
     * Pila<Integer>. Ese cambio de estructura (FIFO vs. LIFO) es lo
     * que convierte el recorrido por anchura en un recorrido en
     * profundidad.
     *
     * @param origen nombre del vértice de partida.
     * @return una Lista con los nombres de los vértices en el orden en que fueron visitados.
     */
    public Lista<String> recorridoDFS(String origen) {
        Lista<String> resultado = new Lista<>();
        int inicio = indiceDe(origen);
        if (inicio == -1) return resultado;

        boolean[] marcado = new boolean[vertices.tamano()];
        Pila<Integer> pendientes = new Pila<>();
        marcado[inicio] = true;
        pendientes.apilar(inicio);

        while (!pendientes.estaVacia()) {
            int actual = pendientes.desapilar();
            resultado.agregar(vertices.obtener(actual).getNombre());
            for (int j = 0; j < vertices.tamano(); j++) {
                if (!marcado[j] && distancias[actual][j] != SIN_CONEXION) {
                    marcado[j] = true;
                    pendientes.apilar(j);
                }
            }
        }
        return resultado;
    }

    // ----------------------------------------------------------------
    // Método 9: dijkstra
    // ----------------------------------------------------------------
    /**
     * Método 9 - Calcula la ruta de menor distancia total entre dos
     * puntos, usando el algoritmo de Dijkstra.
     *
     * Debes:
     *  1) Sea n = cantidadVertices(). Crear tres arreglos de tamaño n:
     *     - double[] dist: distancia mínima conocida desde el origen
     *       a cada vértice. Inicializa todo en Double.POSITIVE_INFINITY,
     *       excepto dist[origen] = 0.
     *     - boolean[] visitado: inicialmente todo en false.
     *     - int[] predecesor: el vértice anterior en el mejor camino
     *       encontrado hasta ahora hacia cada vértice. Inicializa en -1.
     *  2) Repetir n veces:
     *     a. Buscar el vértice NO visitado con menor dist[] (si no hay
     *        ninguno alcanzable, termina el ciclo).
     *     b. Marcarlo como visitado.
     *     c. Para cada vecino j de ese vértice (según la matriz) que
     *        no esté visitado: si "dist[actual] + distancias[actual][j]"
     *        es menor que dist[j], actualiza dist[j] y predecesor[j].
     *  3) Si dist[destino] sigue siendo infinito, no existe ruta:
     *     retorna new ResultadoRuta(new Lista<>(), 0, false).
     *  4) Si existe ruta, reconstruye la secuencia de nombres desde el
     *     destino hacia el origen usando el arreglo predecesor (una
     *     Pila<String> es muy útil aquí para invertir el orden), y
     *     retorna new ResultadoRuta(rutaEnOrden, dist[destino], true).
     *
     * @param origen nombre del vértice de partida.
     * @param destino nombre del vértice de llegada.
     * @return un ResultadoRuta con la secuencia de nombres y la distancia total, o sin ruta si no es alcanzable.
     */
    public ResultadoRuta dijkstra(String origen, String destino) {
        Lista<String> rutaVacia = new Lista<>();
        int indiceOrigen = indiceDe(origen);
        int indiceDestino = indiceDe(destino);
        if (indiceOrigen == -1 || indiceDestino == -1) {
            return new ResultadoRuta(rutaVacia, 0, false);
        }

        int n = vertices.tamano();
        double[] distanciaMinima = new double[n];
        boolean[] visitado = new boolean[n];
        int[] predecesor = new int[n];
        for (int i = 0; i < n; i++) {
            distanciaMinima[i] = Double.POSITIVE_INFINITY;
            predecesor[i] = -1;
        }
        distanciaMinima[indiceOrigen] = 0;

        for (int iteracion = 0; iteracion < n; iteracion++) {
            int actual = -1;
            double menor = Double.POSITIVE_INFINITY;
            for (int i = 0; i < n; i++) {
                if (!visitado[i] && distanciaMinima[i] < menor) {
                    menor = distanciaMinima[i];
                    actual = i;
                }
            }
            if (actual == -1) break;
            visitado[actual] = true;
            if (actual == indiceDestino) break;

            for (int vecino = 0; vecino < n; vecino++) {
                double peso = distancias[actual][vecino];
                if (!visitado[vecino] && peso != SIN_CONEXION) {
                    double candidata = distanciaMinima[actual] + peso;
                    if (candidata < distanciaMinima[vecino]) {
                        distanciaMinima[vecino] = candidata;
                        predecesor[vecino] = actual;
                    }
                }
            }
        }

        if (Double.isInfinite(distanciaMinima[indiceDestino])) {
            return new ResultadoRuta(rutaVacia, 0, false);
        }

        Pila<String> inversa = new Pila<>();
        for (int actual = indiceDestino; actual != -1; actual = predecesor[actual]) {
            inversa.apilar(vertices.obtener(actual).getNombre());
        }
        Lista<String> ruta = new Lista<>();
        while (!inversa.estaVacia()) ruta.agregar(inversa.desapilar());
        return new ResultadoRuta(ruta, distanciaMinima[indiceDestino], true);
    }

    // ----------------------------------------------------------------
    // Método 10: cargarDesdeJSON
    // ----------------------------------------------------------------
    /**
     * Método 10 - Puebla el grafo a partir de los datos ya leídos del
     * archivo JSON (ver LectorMapaJSON, clase ya resuelta).
     *
     * Debes:
     *  1) Recorrer datos.vertices y llamar a agregarVertice(...) por
     *     cada uno (usa v.getNombre(), v.getX(), v.getY()).
     *  2) Recorrer los arreglos paralelos datos.aristaOrigen,
     *     datos.aristaDestino y datos.aristaDistancia (todos con el
     *     mismo tamaño, en el mismo orden) y llamar a
     *     agregarArista(...) por cada posición.
     */
    public void cargarDesdeJSON(DatosMapa datos) {
        if (datos == null) return;
        if (datos.vertices != null) {
            for (Vertice vertice : datos.vertices) {
                agregarVertice(vertice.getNombre(), vertice.getX(), vertice.getY());
            }
        }
        if (datos.aristaOrigen == null || datos.aristaDestino == null
                || datos.aristaDistancia == null) return;
        int cantidad = Math.min(datos.aristaOrigen.length,
                Math.min(datos.aristaDestino.length, datos.aristaDistancia.length));
        for (int i = 0; i < cantidad; i++) {
            agregarArista(datos.aristaOrigen[i], datos.aristaDestino[i], datos.aristaDistancia[i]);
        }
    }

    // ----------------------------------------------------------------
    // Método 11: guardarHistorialBinario
    // ----------------------------------------------------------------
    /**
     * Método 11 - Guarda en binario el historial de
     * consultas de ruta.
     *
     * Debes:
     *  1) Verificar que exista la carpeta "datos"; si no, crearla
     *     (usa java.io.File y el método mkdirs()).
     *  2) Abrir un ObjectOutputStream sobre un FileOutputStream que
     *     apunte a "datos/historial_rutas.dat" (usa try-with-resources).
     *  3) Escribir el objeto historialConsultas completo con
     *     oos.writeObject(historialConsultas).
     *  4) Imprimir un mensaje confirmando cuántos registros se
     *     guardaron (historialConsultas.tamano()).
     *  5) Capturar IOException e imprimir un mensaje de error si algo falla.
     */
    public void guardarHistorialBinario() {
        java.io.File carpeta = new java.io.File("datos");
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            System.err.println("No se pudo crear la carpeta de datos.");
            return;
        }
        java.io.File archivo = new java.io.File(carpeta, "historial_rutas.dat");
        try (java.io.ObjectOutputStream salida = new java.io.ObjectOutputStream(
                new java.io.FileOutputStream(archivo))) {
            salida.writeObject(historialConsultas);
            System.out.println("Historial guardado: " + historialConsultas.tamano() + " registros.");
        } catch (java.io.IOException e) {
            System.err.println("Error al guardar el historial de rutas: " + e.getMessage());
        }
    }
}

