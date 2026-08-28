public class CuentaCorriente extends CuentaBancaria {

    private float cupoSobregiro;
    private float comisionSobregiro;

    public CuentaCorriente(String titular, double saldo, String numeroCuenta,
                            float cupoSobregiro, float comisionSobregiro) {
        super(titular, saldo, numeroCuenta);
        this.cupoSobregiro = cupoSobregiro;
        this.comisionSobregiro = comisionSobregiro;
    }

    @Override
    public void aplicarComisionMensual() {
        setSaldo(getSaldo() - comisionSobregiro);
    }

    @Override
    public void retirar(double monto) {
        if (monto > 0 && monto <= getSaldo() + cupoSobregiro) {
            setSaldo(getSaldo() - monto);
            System.out.println("¡Retiro realizado con éxito!, usted retiro:" + getSaldo());
        } else {
            System.out.println("Retiro no permitido, supera el cupo de Sobregiro");
        }
    }

    public float getCupoSobregiro() {
        return cupoSobregiro;
    }

    public void setCupoSobregiro(float cupoSobregiro) {
        this.cupoSobregiro = cupoSobregiro;
    }

    public float getComisionSobregiro() {
        return comisionSobregiro;
    }

    public void setComisionSobregiro(float comisionSobregiro) {
        this.comisionSobregiro = comisionSobregiro;
    }
}