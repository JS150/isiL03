public class CuentaAhorros extends CuentaBancaria {

    private float tasaInteres;

    public CuentaAhorros(String titular, double saldo, String numeroCuenta, float tasaInteres) {
        super(titular, saldo, numeroCuenta);
        this.tasaInteres = tasaInteres;
    }

    @Override
    public void aplicarComisionMensual() {
        double intereses = getSaldo() * (tasaInteres / 100);
        setSaldo(getSaldo() + intereses);
    }

    @Override
    public void retirar(double monto) {
        if (monto > 0 && getSaldo() >= monto) {
            setSaldo(getSaldo() - monto);
            System.out.println("!Retiro realizado exitosamente!");
        } else {
            System.out.println("Retiro rechazado/no permitido");
        }
    }

    public float getTasaInteres() {
        return tasaInteres;
    }

    public void setTasaInteres(float tasaInteres) {
        this.tasaInteres = tasaInteres;
    }
}