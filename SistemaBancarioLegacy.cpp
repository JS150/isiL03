//Código a auditar por los estudiantes
#include <iostream>
#include <fstream>
#include <string>

// Falta de encapsulamiento - Permitiendo modificar el saldo o tipo de cuenta
struct CuentaLegacy {
    char* titular; // Mejor utilizar String ya que el manejo de cadenas manuales tienden a tener fugas de memoria
    double saldo;
    int tipoCuenta; // 1: Ahorros, 2: Corriente
    double limiteSobregiro;
};

// La cuenta Legacy se crea dinámicamente aunque se podría crear mediante objetos (evitando la reserva de memoria manual)
// Punteros innecesarios 
CuentaLegacy* crearCuenta(const char* nombre, double saldoInicial, int tipo) {
    CuentaLegacy* c = new CuentaLegacy(); 
    c->titular = new char[50]; 
    strcpy(c->titular, nombre); //Copia la cadena sin verificar su tamaño, lo que provoca un desbordamiento de memoria
    c->saldo = saldoInicial;
    c->tipoCuenta = tipo;
    c->limiteSobregiro = (tipo == 2) ? 500.0 : 0.0;
    return c;
}

// Procesa el retiro pero no da específicaciones (quién retiró, cuánto, el saldo final, si fue o no exitosa la transacción)
void procesarRetiro(CuentaLegacy* c, double monto) {
    if (c->tipoCuenta == 1 && c->saldo >= monto) {
        c->saldo -= monto;
    } else if (c->tipoCuenta == 2 && (c->saldo + c->limiteSobregiro) >= monto) {
        c->saldo -= monto; 
    }
   // new CuentaLegacy(); Nunca se libera mediante "delete" al igual que "titular = new char[50]"
  // Existe una gran ausencia de validación de parámetros
  // No hay manejo de erroes
}
