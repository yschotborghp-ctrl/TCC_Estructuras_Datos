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
 * TAD Árbol binario de expresión para el Motor de Evaluación de Fórmulas.
 *
 * CÓDIGO BASE — Proyecto de Fin de Curso (Opción B: Árbol de Expresión).
 *
 * Implementación completa de los métodos del árbol de expresión,
 * conservando las firmas, los atributos y los métodos de apoyo.
 *
 * No se permite usar ninguna colección de java.util. Todas las
 * estructuras necesarias (Pila<T>, NodoArbol) ya están construidas:
 * Pila<T> se reutiliza tal cual de la actividad de Digiturno.
 *
 * Para verificar tu trabajo sin abrir la interfaz gráfica, ejecuta la
 * clase Pruebas (Pruebas.java), que contiene una serie de casos con su
 * resultado esperado. Para probarlo con la interfaz gráfica completa,
 * ejecuta la clase VentanaPrincipal (Main).
 */
public class ArbolExpresion {

    private NodoArbol raiz;
    private Lista<RegistroExpresion> historial;

    public ArbolExpresion() {
        raiz = null;
        historial = new Lista<>();
    }

    // ----------------------------------------------------------------
    // Métodos de apoyo del código base.
    // ----------------------------------------------------------------

    public NodoArbol getRaiz() { return raiz; }

    public void agregarRegistroAlHistorial(RegistroExpresion r) { historial.agregar(r); }

    public Lista<RegistroExpresion> getHistorial() { return historial; }

    /**
     * Método ya resuelto que orquesta todo el pipeline: convierte la
     * expresión a postfija, construye el árbol, genera los tres
     * recorridos y evalúa el resultado. Internamente llama a los
     * métodos 1 a 6 implementados más abajo.
     */
    public ResultadoExpresion procesarExpresion(String infija) {
        String postfija = convertirAPostfija(infija);
        NodoArbol raizArbol = construirArbol(postfija);
        this.raiz = raizArbol;

        ResultadoExpresion r = new ResultadoExpresion();
        r.expresionOriginal = infija;
        r.expresionPostfija = postfija;
        r.raiz = raizArbol;
        r.prefijo = recorridoPreorden(raizArbol);
        r.infijoConParentesis = recorridoInorden(raizArbol);
        r.postfijo = recorridoPostorden(raizArbol);
        r.resultado = evaluar(raizArbol);
        return r;
    }

    /** Precedencia de un operador: 2 para * y /, 1 para + y -, 0 para cualquier otro carácter. */
    private int precedencia(char operador) {
        if (operador == '+' || operador == '-') return 1;
        if (operador == '*' || operador == '/') return 2;
        return 0;
    }

    private boolean esOperador(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    private boolean esOperadorToken(String token) {
        return token.equals("+") || token.equals("-") || token.equals("*") || token.equals("/");
    }

    // ----------------------------------------------------------------
    // Método 1: convertirAPostfija
    // ----------------------------------------------------------------
    /**
     * Método 1 - Convierte una expresión infija con paréntesis a su
     * forma postfija (algoritmo shunting-yard simplificado).
     *
     * Debes recorrer la expresión carácter por carácter, manteniendo:
     *  - Un StringBuilder "salida" con el resultado postfijo que vas
     *    construyendo (separa cada token con un espacio: por ejemplo
     *    "3 4 +", no "34+").
     *  - Una Pila<Character> con los operadores y paréntesis pendientes.
     *  - Un StringBuilder "numeroActual" para ir acumulando los
     *    dígitos (y el punto decimal) de un número que puede tener
     *    más de un carácter (ej. "12" o "3.5").
     *
     * Reglas, para cada carácter c de la expresión:
     *  1) Si c es un espacio en blanco, ignóralo (continúa con el
     *     siguiente carácter).
     *  2) Si c es un dígito o un punto, agrégalo a "numeroActual" y
     *     continúa con el siguiente carácter (el número puede seguir
     *     creciendo en la próxima vuelta).
     *  3) Si llegaste hasta aquí y "numeroActual" tiene contenido,
     *     significa que el número ya terminó: agrégalo a "salida"
     *     (seguido de un espacio) y vacía "numeroActual".
     *  4) Si c es '(', apílalo tal cual.
     *  5) Si c es ')', desapila y agrega a "salida" (con espacio)
     *     todo lo que haya en el tope de la pila HASTA encontrar un
     *     '(' (ese '(' se descarta, no se agrega a la salida).
     *  6) Si c es un operador (usa esOperador(c)): mientras el tope de
     *     la pila no sea '(' y tenga precedencia mayor o igual a la de
     *     c, desapílalo y agrégalo a "salida"; luego apila c.
     *  7) Al terminar de recorrer toda la expresión: si quedó un
     *     número pendiente en "numeroActual", agrégalo a la salida;
     *     luego desapila y agrega a la salida todo lo que quede en la
     *     pila.
     *  8) Retorna salida.toString().trim() (el trim() quita el espacio
     *     final sobrante).
     *
     * @param infija la expresión con paréntesis digitada por el usuario.
     * @return la expresión equivalente en notación postfija, con tokens separados por un espacio.
     */
    public String convertirAPostfija(String infija) {
        if (infija == null || infija.trim().isEmpty()) return "";

        StringBuilder salida = new StringBuilder();
        StringBuilder numeroActual = new StringBuilder();
        Pila<Character> operadores = new Pila<>();

        for (int i = 0; i < infija.length(); i++) {
            char caracter = infija.charAt(i);
            if (Character.isWhitespace(caracter)) {
                if (numeroActual.length() > 0) {
                    salida.append(numeroActual).append(' ');
                    numeroActual.setLength(0);
                }
                continue;
            }
            if (Character.isDigit(caracter) || caracter == '.') {
                numeroActual.append(caracter);
                continue;
            }
            if (numeroActual.length() > 0) {
                salida.append(numeroActual).append(' ');
                numeroActual.setLength(0);
            }

            if (caracter == '(') {
                operadores.apilar(caracter);
            } else if (caracter == ')') {
                while (!operadores.estaVacia() && operadores.verTope() != '(') {
                    salida.append(operadores.desapilar()).append(' ');
                }
                if (!operadores.estaVacia() && operadores.verTope() == '(') {
                    operadores.desapilar();
                }
            } else if (esOperador(caracter)) {
                while (!operadores.estaVacia()
                        && operadores.verTope() != '('
                        && precedencia(operadores.verTope()) >= precedencia(caracter)) {
                    salida.append(operadores.desapilar()).append(' ');
                }
                operadores.apilar(caracter);
            }
        }

        if (numeroActual.length() > 0) salida.append(numeroActual).append(' ');
        while (!operadores.estaVacia()) {
            char operador = operadores.desapilar();
            if (operador != '(') salida.append(operador).append(' ');
        }
        return salida.toString().trim();
    }

    // ----------------------------------------------------------------
    // Método 2: construirArbol
    // ----------------------------------------------------------------
    /**
     * Método 2 - Construye el árbol binario de expresión a partir de la
     * expresión ya convertida a postfija.
     *
     * Debes:
     *  1) Separar la expresión postfija en tokens (usa
     *     postfija.split("\\s+") para partir por espacios).
     *  2) Crear una Pila<NodoArbol> vacía.
     *  3) Para cada token, en orden:
     *     - Si el token es un operador (usa esOperadorToken(token)):
     *       desapila DOS nodos de la pila (el primero que sacas es el
     *       hijo DERECHO, el segundo que sacas es el hijo IZQUIERDO —
     *       el orden importa, ya que la resta y la división no son
     *       conmutativas); crea un new NodoArbol(token), asígnale esos
     *       dos hijos, y apílalo de vuelta.
     *     - Si el token es un operando (un número): crea un
     *       new NodoArbol(token) (sin hijos, es una hoja) y apílalo.
     *  4) Al terminar de procesar todos los tokens, la pila debe
     *     contener un único nodo: la raíz del árbol completo.
     *     Desapílalo y retórnalo (si la pila queda vacía o la
     *     expresión de entrada era vacía, retorna null).
     *
     * @param postfija la expresión en notación postfija, con tokens separados por un espacio.
     * @return la raíz del árbol de expresión construido.
     */
    public NodoArbol construirArbol(String postfija) {
        if (postfija == null || postfija.trim().isEmpty()) return null;

        Pila<NodoArbol> subarboles = new Pila<>();
        String[] tokens = postfija.trim().split("\\s+");
        for (String token : tokens) {
            if (esOperadorToken(token)) {
                if (subarboles.tamano() < 2) return null;
                NodoArbol derecho = subarboles.desapilar();
                NodoArbol izquierdo = subarboles.desapilar();
                NodoArbol operador = new NodoArbol(token);
                operador.setIzquierdo(izquierdo);
                operador.setDerecho(derecho);
                subarboles.apilar(operador);
            } else {
                try {
                    Double.parseDouble(token);
                } catch (NumberFormatException e) {
                    return null;
                }
                subarboles.apilar(new NodoArbol(token));
            }
        }
        return subarboles.tamano() == 1 ? subarboles.desapilar() : null;
    }

    // ----------------------------------------------------------------
    // Método 3: recorridoPreorden
    // ----------------------------------------------------------------
    /**
     * Método 3 - Recorre en preorden (prefijo): procesa el nodo,
     * luego el hijo izquierdo, luego el hijo derecho.
     *
     * Debe ser un método RECURSIVO:
     *  1) Caso base: si nodo es null, retorna "" (cadena vacía).
     *  2) Caso recursivo: construye el resultado como el dato del
     *     nodo, seguido (si no está vacío) del resultado recursivo
     *     sobre el hijo izquierdo, seguido (si no está vacío) del
     *     resultado recursivo sobre el hijo derecho — separando cada
     *     parte con un espacio.
     *
     * Ejemplo: para el árbol de "3 4 +", el resultado debe ser "+ 3 4".
     *
     * @param nodo la raíz del (sub)árbol a recorrer.
     * @return la representación en preorden de ese (sub)árbol.
     */
    public String recorridoPreorden(NodoArbol nodo) {
        if (nodo == null) return "";
        String izquierdo = recorridoPreorden(nodo.getIzquierdo());
        String derecho = recorridoPreorden(nodo.getDerecho());
        StringBuilder resultado = new StringBuilder(nodo.getDato());
        if (!izquierdo.isEmpty()) resultado.append(' ').append(izquierdo);
        if (!derecho.isEmpty()) resultado.append(' ').append(derecho);
        return resultado.toString();
    }

    // ----------------------------------------------------------------
    // Método 4: recorridoInorden
    // ----------------------------------------------------------------
    /**
     * Método 4 - Recorre en inorden (infijo), agregando paréntesis
     * para que el resultado sea una expresión válida y sin ambigüedad.
     *
     * Debe ser un método RECURSIVO:
     *  1) Caso base: si nodo es null, retorna "".
     *  2) Si el nodo es una hoja (nodo.esHoja()), retorna simplemente
     *     su dato (un operando no necesita paréntesis).
     *  3) Si el nodo es un operador: construye el resultado como
     *     "(" + recorrido inorden del hijo izquierdo + " " + el dato
     *     del nodo + " " + recorrido inorden del hijo derecho + ")".
     *     Es decir: abre paréntesis ANTES de la primera llamada
     *     recursiva (al hijo izquierdo) y cierra paréntesis DESPUÉS de
     *     la segunda llamada recursiva (al hijo derecho).
     *
     * Ejemplo: para el árbol de "4 5 + 3 1 - *", el resultado debe
     * ser "((4 + 5) * (3 - 1))".
     *
     * @param nodo la raíz del (sub)árbol a recorrer.
     * @return la representación en infijo (con paréntesis) de ese (sub)árbol.
     */
    public String recorridoInorden(NodoArbol nodo) {
        if (nodo == null) return "";
        if (nodo.esHoja()) return nodo.getDato();
        return "(" + recorridoInorden(nodo.getIzquierdo())
                + " " + nodo.getDato() + " "
                + recorridoInorden(nodo.getDerecho()) + ")";
    }

    // ----------------------------------------------------------------
    // Método 5: recorridoPostorden
    // ----------------------------------------------------------------
    /**
     * Método 5 - Recorre en postorden (postfijo): procesa el hijo
     * izquierdo, luego el hijo derecho, luego el nodo.
     *
     * Es recursivo y análogo al preorden (método 3), pero
     * ubicando el dato del nodo AL FINAL en vez de al principio.
     *
     * Ejemplo: para el árbol de "3 4 +", el resultado debe ser "3 4 +"
     * (debe coincidir exactamente con la expresión postfija original:
     * es una buena forma de autoverificar tu propio trabajo).
     *
     * @param nodo la raíz del (sub)árbol a recorrer.
     * @return la representación en postorden de ese (sub)árbol.
     */
    public String recorridoPostorden(NodoArbol nodo) {
        if (nodo == null) return "";
        String izquierdo = recorridoPostorden(nodo.getIzquierdo());
        String derecho = recorridoPostorden(nodo.getDerecho());
        StringBuilder resultado = new StringBuilder();
        if (!izquierdo.isEmpty()) resultado.append(izquierdo);
        if (!derecho.isEmpty()) {
            if (resultado.length() > 0) resultado.append(' ');
            resultado.append(derecho);
        }
        if (resultado.length() > 0) resultado.append(' ');
        resultado.append(nodo.getDato());
        return resultado.toString();
    }

    // ----------------------------------------------------------------
    // Método 6: evaluar
    // ----------------------------------------------------------------
    /**
     * Método 6 - Evalúa recursivamente el árbol y calcula su resultado
     * numérico.
     *
     * Debe ser un método RECURSIVO:
     *  1) Caso base: si nodo es null, retorna 0.0.
     *  2) Si el nodo es una hoja (nodo.esHoja()), retorna
     *     Double.parseDouble(nodo.getDato()) (el operando convertido a número).
     *  3) Si el nodo es un operador: evalúa recursivamente el hijo
     *     izquierdo y el hijo derecho, y aplica la operación
     *     correspondiente sobre esos dos resultados (+, -, *, /).
     *     Puedes usar un switch sobre nodo.getDato().
     *
     * @param nodo la raíz del (sub)árbol a evaluar.
     * @return el valor numérico de esa (sub)expresión.
     */
    public double evaluar(NodoArbol nodo) {
        if (nodo == null) return 0.0;
        if (nodo.esHoja()) return Double.parseDouble(nodo.getDato());

        double izquierdo = evaluar(nodo.getIzquierdo());
        double derecho = evaluar(nodo.getDerecho());
        switch (nodo.getDato()) {
            case "+": return izquierdo + derecho;
            case "-": return izquierdo - derecho;
            case "*": return izquierdo * derecho;
            case "/": return izquierdo / derecho;
            default: throw new IllegalArgumentException("Operador no reconocido: " + nodo.getDato());
        }
    }

    // ----------------------------------------------------------------
    // Método 7: cargarFormulasDesdeJSON
    // ----------------------------------------------------------------
    /**
     * Método 7 - Evalúa automáticamente las expresiones de prueba leídas
     * desde el archivo JSON (ver LectorFormulasJSON, clase ya resuelta).
     *
     * Debes:
     *  1) Recorrer el arreglo "expresiones" con un for-each.
     *  2) Para cada expresión, llamar a procesarExpresion(expresion)
     *     (método que ejecuta todo el proceso de los métodos 1 a 6).
     *  3) Imprimir el resultado obtenido (puedes usar System.out.println
     *     directamente sobre el ResultadoExpresion, ya que su toString()
     *     ya está resuelto).
     *
     * @param expresiones las expresiones de prueba ya leídas del JSON.
     */
    public void cargarFormulasDesdeJSON(String[] expresiones) {
        if (expresiones == null) return;
        for (String expresion : expresiones) {
            ResultadoExpresion resultado = procesarExpresion(expresion);
            System.out.println(resultado);
            System.out.println();
        }
    }

    // ----------------------------------------------------------------
    // Método 8: guardarHistorialBinario
    // ----------------------------------------------------------------
    /**
     * Método 8 - Guarda en binario el historial de
     * expresiones evaluadas por el usuario.
     *
     * Debes:
     *  1) Verificar que exista la carpeta "datos"; si no, crearla
     *     (usa java.io.File y el método mkdirs()).
     *  2) Abrir un ObjectOutputStream sobre un FileOutputStream que
     *     apunte a "datos/historial_expresiones.dat" (usa try-with-resources).
     *  3) Escribir el objeto "historial" completo con
     *     oos.writeObject(historial).
     *  4) Imprimir un mensaje confirmando cuántos registros se
     *     guardaron (historial.tamano()).
     *  5) Capturar IOException e imprimir un mensaje de error si algo falla.
     */
    public void guardarHistorialBinario() {
        java.io.File carpeta = new java.io.File("datos");
        if (!carpeta.exists() && !carpeta.mkdirs()) {
            System.err.println("No se pudo crear la carpeta de datos.");
            return;
        }
        java.io.File archivo = new java.io.File(carpeta, "historial_expresiones.dat");
        try (java.io.ObjectOutputStream salida = new java.io.ObjectOutputStream(
                new java.io.FileOutputStream(archivo))) {
            salida.writeObject(historial);
            System.out.println("Historial guardado: " + historial.tamano() + " registros.");
        } catch (java.io.IOException e) {
            System.err.println("Error al guardar el historial de expresiones: " + e.getMessage());
        }
    }
}


