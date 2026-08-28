import java.util.ArrayList; // Permite usar listas que crecen dinámicamente (a diferencia de un array de tamaño fijo)
import java.util.List;      // Interfaz que define qué operaciones tiene una lista (agregar, obtener, tamaño, etc.)
import java.util.Scanner;   // Permite leer texto que el usuario escribe por teclado (consola)

public class Main {

    // Lista donde se van a guardar TODAS las cuentas creadas (tanto de ahorros como corrientes).
    // Es de tipo CuentaBancaria porque esa es la clase padre, así que aquí caben los dos tipos de cuenta.
    static List<CuentaBancaria> listaDeCuentas = new ArrayList<>();

    // "scanner" es el objeto que se encarga de leer lo que el usuario escribe en la consola.
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        // "try-with-resources": este bloque abre el recurso "auditoria" y GARANTIZA que se cierre
        // automáticamente al salir del bloque (ya sea porque el programa termina normal o por un error).
        try (RegistroAuditoriaBancaria auditoria = new RegistroAuditoriaBancaria("auditoria_bancaria.log")) {

            // Variable que guarda qué opción del menú eligió el usuario.
            // Empieza en -1 (un valor que no es ninguna opción real del menú) para que el "while" se ejecute al menos una vez.
            int opcionElegida = -1;

            // Este bucle se repite una y otra vez mostrando el menú, HASTA que el usuario escriba 0 (salir).
            while (opcionElegida != 0) {

                // Se imprime el menú de opciones en cada vuelta del bucle.
                System.out.println("\n=== SISTEMA BANCARIO ===");
                System.out.println("1. Crear cuenta");
                System.out.println("2. Realizar retiro");
                System.out.println("3. Aplicar comision/interes mensual");
                System.out.println("4. Listar cuentas");
                System.out.println("0. Salir");
                System.out.print("Opcion: ");

                /* El usuario escribe texto en la consola; scanner.nextLine() lee esa línea completa como String.
                Como el menú espera un NÚMERO, hay que convertir ese texto a int con Integer.parseInt().
                Si el usuario escribe algo que no es un número (por ejemplo "hola"), esa conversión
                lanza una excepción llamada NumberFormatException, que la atrapa con el catch de abajo. */
                
                try {
                    opcionElegida = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException errorDeFormato) {
                    System.out.println("Eso no es un numero, intente otra vez.");
                    opcionElegida = -1; // se deja en -1 para que el "while" no se cierre por accidente
                    continue; // "continue" salta directo a la siguiente vuelta del while, sin ejecutar el switch de abajo
                }

                // Según el número que escribió el usuario, se ejecuta una acción distinta.
                switch (opcionElegida) {
                    case 1:
                        crearCuentaNueva();
                        break; 
                    case 2:
                        realizarRetiroDeUnaCuenta(auditoria);
                        break;
                    case 3:
                        aplicarComisionOInteres(auditoria);
                        break;
                    case 4:
                        mostrarListaDeCuentas();
                        break;
                    case 0:
                        System.out.println("Saliendo del sistema...");
                        break;
                    default: // "default" se ejecuta si el número no coincide con ningún case de arriba
                        System.out.println("Opcion invalida.");
                }
            }

        }

    }
    
     /* Le pide al usuario todos los datos necesarios para crear una cuenta nueva
     (titular, saldo, número de cuenta, tipo, y los datos específicos según el tipo)
     y la agrega a la listaDeCuentas.*/

    static void crearCuentaNueva() {

        // ---- Pedir el nombre del titular ----
        System.out.print("Titular: ");
        String nombreTitular = scanner.nextLine();

        // Mientras el nombre esté vacío (el usuario solo dio Enter), se lo vuelve a pedir.
        // .trim() quita espacios en blanco al inicio/final, para detectar si en realidad no escribió nada.
        while (nombreTitular.trim().isEmpty()) {
            System.out.print("El titular no puede estar vacio, ingrese de nuevo: ");
            nombreTitular = scanner.nextLine();
        }

        // ---- Pedir el saldo inicial ----
        double saldoInicial = 0;
        boolean saldoEsValido = false; // bandera: se vuelve true cuando el usuario ingresa un saldo correcto

        // "!saldoEsValido" significa "MIENTRAS saldoEsValido sea false, sigue preguntando"
        while (!saldoEsValido) {
            System.out.print("Saldo inicial: ");
            try {
                saldoInicial = Double.parseDouble(scanner.nextLine());
                if (saldoInicial < 0) {
                    System.out.println("El saldo no puede ser negativo.");
                } else {
                    saldoEsValido = true; // ya se puede salir del while
                }
            } catch (NumberFormatException errorDeFormato) {
                System.out.println("Valor invalido, escriba un numero (ej: 1000.50)");
            }
        }

        // ---- Pedir el número de cuenta ----
        System.out.print("Numero de cuenta: ");
        String numeroDeCuenta = scanner.nextLine();

        while (numeroDeCuenta.trim().isEmpty()) {
            System.out.print("El numero de cuenta no puede estar vacio, ingrese de nuevo: ");
            numeroDeCuenta = scanner.nextLine();
        }

        // Se recorre la lista de cuentas ya creadas, para verificar que no exista otra
        // cuenta con el mismo número (evita duplicados).
        boolean elNumeroYaExiste = false;
        for (int posicion = 0; posicion < listaDeCuentas.size(); posicion++) {
            // .equals() compara el CONTENIDO de dos Strings (a diferencia de "==" que compararía referencias)
            if (listaDeCuentas.get(posicion).getNumeroCuenta().equals(numeroDeCuenta)) {
                elNumeroYaExiste = true;
            }
        }
        if (elNumeroYaExiste) {
            System.out.println("Ya existe una cuenta con ese numero, no se creo la cuenta.");
            return; // "return" sin valor porque el método es "void": termina el método aquí mismo
        }

        // ---- Pedir el tipo de cuenta (1 = Ahorros, 2 = Corriente) ----

        int tipoDeCuenta = 0;
        boolean tipoEsValido = false;
        while (!tipoEsValido) {
            System.out.print("Tipo de cuenta (1: Ahorros, 2: Corriente): ");
            try {
                tipoDeCuenta = Integer.parseInt(scanner.nextLine());
                if (tipoDeCuenta == 1 || tipoDeCuenta == 2) {
                    tipoEsValido = true;
                } else {
                    System.out.println("Solo existe 1 o 2, intente de nuevo.");
                }
            } catch (NumberFormatException errorDeFormato) {
                System.out.println("Eso no es un numero.");
            }
        }

        // ---- Según el tipo, se piden datos adicionales y se crea el objeto correspondiente ----

        if (tipoDeCuenta == 1) {

            // CUENTA DE AHORROS: necesita una tasa de interés

            float tasaDeInteres = 0;
            boolean tasaEsValida = false;
            while (!tasaEsValida) {
                System.out.print("Tasa de interes (%): ");
                try {
                    tasaDeInteres = Float.parseFloat(scanner.nextLine());
                    if (tasaDeInteres < 0) {
                        System.out.println("La tasa no puede ser negativa.");
                    } else {
                        tasaEsValida = true;
                    }
                } catch (NumberFormatException errorDeFormato) {
                    System.out.println("Valor invalido.");
                }
            }

            // Se crea el objeto CuentaAhorros con todos los datos ya validados
            CuentaAhorros cuentaNueva = new CuentaAhorros(nombreTitular, saldoInicial, numeroDeCuenta, tasaDeInteres);
            listaDeCuentas.add(cuentaNueva); // se agrega a la lista general
            System.out.println("Cuenta de ahorros creada exitosamente.");

        } else {

            // CUENTA CORRIENTE: necesita cupo de sobregiro y comisión de sobregiro

            float cupoDeSobregiro = 0;
            boolean cupoEsValido = false;
            while (!cupoEsValido) {
                System.out.print("Cupo de sobregiro: ");
                try {
                    cupoDeSobregiro = Float.parseFloat(scanner.nextLine());
                    if (cupoDeSobregiro < 0) {
                        System.out.println("No puede ser negativo.");
                    } else {
                        cupoEsValido = true;
                    }
                } catch (NumberFormatException errorDeFormato) {
                    System.out.println("Valor invalido.");
                }
            }

            float comisionDeSobregiro = 0;
            boolean comisionEsValida = false;
            while (!comisionEsValida) {
                System.out.print("Comision de sobregiro: ");
                try {
                    comisionDeSobregiro = Float.parseFloat(scanner.nextLine());
                    if (comisionDeSobregiro < 0) {
                        System.out.println("No puede ser negativo.");
                    } else {
                        comisionEsValida = true;
                    }
                } catch (NumberFormatException errorDeFormato) {
                    System.out.println("Valor invalido.");
                }
            }

            CuentaCorriente cuentaNueva = new CuentaCorriente(nombreTitular, saldoInicial, numeroDeCuenta, cupoDeSobregiro, comisionDeSobregiro);
            listaDeCuentas.add(cuentaNueva);
            System.out.println("Cuenta corriente creada exitosamente.");
        }
    }

     /* Le muestra al usuario la lista de cuentas para que elija una,
     le pide el monto a retirar, y ejecuta el retiro sobre esa cuenta.
     También registra la operación en el log de auditoría*/

    static void realizarRetiroDeUnaCuenta(RegistroAuditoriaBancaria auditoria) {

        // Si la lista está vacía (size() == 0), no hay nada de dónde retirar.
        if (listaDeCuentas.size() == 0) {
            System.out.println("No hay cuentas registradas todavia.");
            return;
        }

        mostrarListaDeCuentas(); // se muestra la lista con su posición (índice) para que el usuario elija

        // "posicionEnLaLista" es la POSICIÓN dentro de la lista (0, 1, 2...) de la cuenta elegida.
        int posicionEnLaLista = -1;
        boolean posicionEsValida = false;

        // "!posicionEsValida" = "mientras la posición NO sea válida, sigue preguntando"
        while (!posicionEsValida) {
            System.out.print("Seleccione el numero de cuenta (el numero entre corchetes [ ] de la lista): ");
            try {
                posicionEnLaLista = Integer.parseInt(scanner.nextLine());
                // Se valida que la posición exista de verdad dentro de la lista:
                // no puede ser negativa, ni mayor o igual al tamaño de la lista.
                if (posicionEnLaLista < 0 || posicionEnLaLista >= listaDeCuentas.size()) {
                    System.out.println("Ese indice no existe.");
                } else {
                    posicionEsValida = true;
                }
            } catch (NumberFormatException errorDeFormato) {
                System.out.println("Eso no es un numero.");
            }
        }

        // .get(posicion) devuelve el objeto CuentaBancaria que está guardado en esa posición de la lista
        CuentaBancaria cuentaSeleccionada = listaDeCuentas.get(posicionEnLaLista);

        // ---- Pedir el monto a retirar ----
        double montoARetirar = 0;
        boolean montoEsValido = false;
        while (!montoEsValido) {
            System.out.print("Monto a retirar: ");
            try {
                montoARetirar = Double.parseDouble(scanner.nextLine());
                if (montoARetirar <= 0) {
                    System.out.println("El monto tiene que ser mayor que cero.");
                } else {
                    montoEsValido = true;
                }
            } catch (NumberFormatException errorDeFormato) {
                System.out.println("Valor invalido.");
            }
        }

        // Se llama al método retirar() de la cuenta. Gracias al polimorfismo, Java ejecuta
        // automáticamente la versión correcta (la de CuentaAhorros o la de CuentaCorriente)
        // según el tipo REAL del objeto, sin que este método tenga que preguntar "¿qué tipo eres?"
        cuentaSeleccionada.retirar(montoARetirar);

        // Se deja constancia en el log de auditoría de que ocurrió esta operación.
        auditoria.registrarOperacion(cuentaSeleccionada.getTitular(), "RETIRO", montoARetirar, cuentaSeleccionada.getSaldo());
    }

     /*Le muestra al usuario la lista de cuentas para que elija una,
     y le aplica la comisión mensual (o el interés, según el tipo de cuenta)*/

    static void aplicarComisionOInteres(RegistroAuditoriaBancaria auditoria) {

        if (listaDeCuentas.size() == 0) {
            System.out.println("No hay cuentas registradas todavia.");
            return;
        }

        mostrarListaDeCuentas();

        int posicionEnLaLista = -1;
        boolean posicionEsValida = false;
        while (!posicionEsValida) {
            System.out.print("Seleccione el numero de cuenta (el numero entre corchetes [ ] de la lista): ");
            try {
                posicionEnLaLista = Integer.parseInt(scanner.nextLine());
                if (posicionEnLaLista < 0 || posicionEnLaLista >= listaDeCuentas.size()) {
                    System.out.println("Ese indice no existe.");
                } else {
                    posicionEsValida = true;
                }
            } catch (NumberFormatException errorDeFormato) {
                System.out.println("Eso no es un numero.");
            }
        }

        CuentaBancaria cuentaSeleccionada = listaDeCuentas.get(posicionEnLaLista);

        // si es CuentaAhorros, esto le suma intereses.
        // Si es CuentaCorriente, esto le resta la comisión. - El método Main no necesita saber cuál es cuál.
        cuentaSeleccionada.aplicarComisionMensual();

        auditoria.registrarOperacion(cuentaSeleccionada.getTitular(), "COMISION/INTERES", 0, cuentaSeleccionada.getSaldo());
        System.out.println("Listo, nuevo saldo: " + cuentaSeleccionada.getSaldo());
    }

    /* Imprime en consola todas las cuentas registradas, mostrando su posición en la lista
     (para que luego el usuario pueda referenciarlas al hacer un retiro o aplicar comisión) */

    static void mostrarListaDeCuentas() {
        if (listaDeCuentas.size() == 0) {
            System.out.println("No hay cuentas registradas.");
            return;
        }

        // Se recorre la lista posición por posición.
        for (int posicion = 0; posicion < listaDeCuentas.size(); posicion++) {
            CuentaBancaria cuentaActual = listaDeCuentas.get(posicion);

            // getClass().getSimpleName() devuelve el nombre de la clase real del objeto
            // (por ejemplo "CuentaAhorros" o "CuentaCorriente"), aunque la variable esté
            // declarada como el tipo padre "CuentaBancaria".
            System.out.println("[" + posicion + "] " + cuentaActual.getClass().getSimpleName()
                    + " | Cuenta: " + cuentaActual.getNumeroCuenta()
                    + " | Titular: " + cuentaActual.getTitular()
                    + " | Saldo: " + cuentaActual.getSaldo());
        }
    }
}