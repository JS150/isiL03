
  /* Esta clase simula un sistema de auditoria/logs bancarios.
 Implementa AutoCloseable para poder usarse con "try-with-resources",
  lo que garantiza que el recurso se cierre siempre, sin depender del Garbage Collector */
  
public class RegistroAuditoriaBancaria implements AutoCloseable {

    private final String nombreArchivoLog; // nombre del archivo de log (aquí solo lo simulamos con System.out)
    private boolean estaAbierto; // bandera para saber si el recurso sigue disponible o ya se cerró

    // Al crear el objeto, se "abre" el recurso de auditoria.
     
    public RegistroAuditoriaBancaria(String nombreArchivoLog) {
        this.nombreArchivoLog = nombreArchivoLog;
        this.estaAbierto = true;
        System.out.println("[LOG] Recurso de auditoria abierto: " + nombreArchivoLog);
    }

    public void registrarOperacion(String titular, String operacion, double monto, double saldoFinal) {
        if (!estaAbierto) {
            throw new IllegalStateException("El recurso de auditoria ya fue cerrado, no se puede seguir escribiendo.");
        }
        System.out.printf("[LOG] Titular=%s | Operacion=%s | Monto=%.2f | SaldoFinal=%.2f%n",
                titular, operacion, monto, saldoFinal);
    }

    @Override
    public void close() {
        estaAbierto = false;
        System.out.println("[LOG] Cerrando recurso de auditoria: " + nombreArchivoLog + " (liberado correctamente)");
    }
}