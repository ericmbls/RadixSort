import java.io.*;
import java.util.*;

public class RadixSortArchivos {

    public static void main(String[] args) {
        BufferedReader consola = new BufferedReader(new InputStreamReader(System.in));

        try {
            File carpeta = new File("C:/Archivos/");

            if (!carpeta.exists() || !carpeta.isDirectory()) {
                System.out.println("El directorio C:/Archivos/ no existe.");
                return;
            }

            // lista de archivos .txt
            File[] lista = carpeta.listFiles((dir, name) -> name.endsWith(".txt"));

            if (lista == null || lista.length == 0) {
                System.out.println("No se encontraron archivos .txt");
                return;
            }

            System.out.println("=== ARCHIVOS DISPONIBLES ===");
            for (int i = 0; i < lista.length; i++) {
                System.out.println((i + 1) + ". " + lista[i].getName());
            }

            System.out.print("\nSelecciona un archivo por número: ");
            int opcion = Integer.parseInt(consola.readLine());

            if (opcion < 1 || opcion > lista.length) {
                System.out.println("Selección inválida.");
                return;
            }

            File archivoEntrada = lista[opcion - 1];
            System.out.println("Archivo elegido: " + archivoEntrada.getName());

            // nombre del archivo de salida
            System.out.print("Nombre del archivo de salida (sin extensión): ");
            String salida = consola.readLine().trim();
            if (salida.isEmpty()) salida = "ordenado_" + archivoEntrada.getName();
            else salida += ".txt";

            File archivoSalida = new File(carpeta, salida);

            procesarArchivo(archivoEntrada, archivoSalida);

            System.out.println("\nProceso finalizado. Archivo generado:");
            System.out.println(archivoSalida.getAbsolutePath());

        } catch (Exception e) {
            System.err.println("Error general: " + e.getMessage());
        }
    }


    // Leer archivo, ordenar y guardar
    public static void procesarArchivo(File entrada, File salida) {

        try {
            List<Integer> datos = leerNumeros(entrada);

            if (datos.isEmpty()) {
                System.out.println("El archivo está vacío o no contiene números válidos.");
                return;
            }

            System.out.println("\nTotal de números leídos: " + datos.size());

            int[] arreglo = datos.stream().mapToInt(i -> i).toArray();

            System.out.println("\nArreglo original:");
            imprimir(arreglo);

            ejecutarRadix(arreglo);

            guardarNumeros(arreglo, salida);

            System.out.println("\nArreglo ordenado:");
            imprimir(arreglo);

        } catch (IOException e) {
            System.err.println("Error al procesar archivo: " + e.getMessage());
        }
    }

    // Radix Sort principal
    public static void ejecutarRadix(int[] arr) {
        int max = Arrays.stream(arr).max().orElse(0);
        System.out.println("\nValor máximo: " + max);

        int exp = 1;
        int ciclo = 1;

        while (max / exp > 0) {
            System.out.println("\n=== CICLO " + ciclo + " (exp=" + exp + ") ===");

            int[] antes = Arrays.copyOf(arr, arr.length);
            ordenarPorDigito(arr, exp);

            System.out.println("Antes:");
            imprimir(antes);

            System.out.println("Después:");
            imprimir(arr);

            exp *= 10;
            ciclo++;

            esperar(700);
        }
    }

    // Ordenar por un solo dígito
    private static void ordenarPorDigito(int[] arr, int exp) {
        int n = arr.length;
        int[] salida = new int[n];
        int[] conteo = new int[10];

        // contar dígitos
        for (int value : arr) {
            int digito = (value / exp) % 10;
            conteo[digito]++;
        }

        // acumular posiciones
        for (int i = 1; i < 10; i++)
            conteo[i] += conteo[i - 1];

        // ordenar según este dígito
        for (int i = n - 1; i >= 0; i--) {
            int digito = (arr[i] / exp) % 10;
            salida[conteo[digito] - 1] = arr[i];
            conteo[digito]--;
        }

        // copiar al original
        System.arraycopy(salida, 0, arr, 0, n);
    }

    // Leer números del archivo
    private static List<Integer> leerNumeros(File archivo) throws IOException {
        List<Integer> lista = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(archivo));
        String linea;
        int invalidos = 0;

        while ((linea = br.readLine()) != null) {
            linea = linea.trim();
            if (!linea.isEmpty()) {
                try {
                    lista.add(Integer.parseInt(linea));
                } catch (NumberFormatException e) {
                    invalidos++;
                }
            }
        }

        br.close();

        if (invalidos > 0)
            System.out.println("Líneas ignoradas por formato inválido: " + invalidos);

        return lista;
    }

    // Guardar arreglos en archivo
    private static void guardarNumeros(int[] arr, File archivo) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(archivo));

        for (int n : arr) {
            bw.write(String.valueOf(n));
            bw.newLine();
        }

        bw.close();
    }

    // Mostrar array
    private static void imprimir(int[] arr) {
        System.out.println(Arrays.toString(arr));
    }

    private static void esperar(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {}
    }
}
