package ar.edu.unlam.pb2.parcial2;

public class CuentaCorriente extends Cuenta {
    private double limiteDescubierto;

    public CuentaCorriente(String cbu, double saldoInicial, double limiteDescubierto) {
        super(cbu, saldoInicial);
        this.limiteDescubierto = limiteDescubierto;
    }

    @Override
    public void extraer(double monto) throws FondosInsuficientesException, OperacionBloqueadaException {
        if (estaCongelada()) {
            throw new OperacionBloqueadaException("La cuenta corriente está congelada.");
        }
        if (monto <= 0) {
            throw new MontoInvalidoException("El monto a extraer debe ser mayor a cero.");
        }

        double totalADescontar = monto;

        // Lógica clave: Calculamos si hay excedente para aplicar el 5%
        if (monto > this.saldo) {
            double excedente = monto - this.saldo;
            double comision = excedente * 0.05;
            totalADescontar = monto + comision;
        }

        // Validamos que el total a descontar (monto + posible comisión) no supere saldo + descubierto
        if (totalADescontar > (this.saldo + this.limiteDescubierto)) {
            throw new FondosInsuficientesException("El monto supera el saldo y el límite de descubierto permitido.");
        }

        this.saldo -= totalADescontar;
    }
}