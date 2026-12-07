package modelo;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import modelo.Tuning.Track;

public final class ArchivosPruebas {
    private static final String CABECERA_CSV =
        "tipo,nombre,circuito,referencia_s,prueba_s,comparable,metrica,valor_metrica,mejora_s,resumen";

    private ArchivosPruebas() {
    }

    public static void guardarDat(File destino, List<PruebaReglaje> registros) throws IOException {
        ArrayList<PruebaReglaje> revisados = validarPruebas(registros);
        Path archivo = destino.toPath().toAbsolutePath();
        Path temporal = Files.createTempFile(archivo.getParent(), "pruebas-", ".tmp");
        try {
            try (FileOutputStream bytes = new FileOutputStream(temporal.toFile());
                 ObjectOutputStream salida = new ObjectOutputStream(bytes)) {
                salida.writeObject(revisados);
            }
            ArchivosReglaje.reemplazarArchivo(temporal, archivo);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    public static List<PruebaReglaje> leerDat(File origen) throws IOException, ClassNotFoundException {
        try (FileInputStream bytes = new FileInputStream(origen);
             ObjectInputStream entrada = new ObjectInputStream(bytes)) {
            long longitudArchivo = bytes.getChannel().size();
            entrada.setObjectInputFilter(info -> filtrarObjetos(info, longitudArchivo));
            if (!(entrada.readObject() instanceof ArrayList<?> registros)) {
                throw new IOException("El archivo DAT no contiene una lista de pruebas.");
            }
            return validarPruebas(registros);
        }
    }

    public static void escribirCsv(File destino, List<PruebaReglaje> registros) throws IOException {
        List<PruebaReglaje> revisados = validarPruebas(registros);
        Path archivo = destino.toPath().toAbsolutePath();
        Path temporal = Files.createTempFile(archivo.getParent(), "pruebas-", ".tmp");
        try {
            try (BufferedWriter salida = new BufferedWriter(new FileWriter(temporal.toFile(), StandardCharsets.UTF_8))) {
                salida.write(CABECERA_CSV);
                salida.newLine();
                for (PruebaReglaje prueba : revisados) {
                    ArchivosReglaje.escribirFilasCsv(salida, prueba);
                }
            }
            ArchivosReglaje.reemplazarArchivo(temporal, archivo);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    private static ArrayList<PruebaReglaje> validarPruebas(List<?> registros) throws IOException {
        ArrayList<PruebaReglaje> resultado = new ArrayList<>();
        for (Object dato : registros) {
            if (!(dato instanceof PruebaReglaje prueba)) {
                throw new IOException("La lista contiene un registro que no es una prueba de reglaje.");
            }
            try {
                BitacoraPruebas.validarRegistro(prueba);
            } catch (IllegalArgumentException ex) {
                throw new IOException("Se encontró una prueba inválida. " + ex.getMessage(), ex);
            }
            resultado.add(prueba);
        }
        return resultado;
    }

    private static ObjectInputFilter.Status filtrarObjetos(ObjectInputFilter.FilterInfo info, long longitudArchivo) {
        // Cada elemento de una lista válida ocupa al menos un byte en el DAT.
        if (info.depth() > 8 || info.arrayLength() > longitudArchivo) {
            return ObjectInputFilter.Status.REJECTED;
        }
        Class<?> tipo = info.serialClass();
        if (tipo == null) {
            return ObjectInputFilter.Status.UNDECIDED;
        }
        if (tipo == Object[].class || tipo == ArrayList.class || tipo == PruebaReglaje.class
                || tipo == PruebaAerodinamica.class || tipo == PruebaLlantas.class || tipo == PruebaFrenos.class
                || tipo == Track.class || tipo == Enum.class || tipo == String.class) {
            return ObjectInputFilter.Status.ALLOWED;
        }
        return ObjectInputFilter.Status.REJECTED;
    }
}
