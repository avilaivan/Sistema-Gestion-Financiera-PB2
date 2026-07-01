package ar.edu.unlam.pb2.parcial2;

public class CajaDeAhorro extends Cuenta {

    public CajaDeAhorro(String cbu, double saldoInicial) {
        super(cbu, saldoInicial);
    }

    @Override
    public void extraer(double monto) throws FondosInsuficientesException, OperacionBloqueadaException {
        if (estaCongelada()) {
            throw new OperacionBloqueadaException("La caja de ahorro está congelada.");
        }
        if (monto <= 0) {
            throw new MontoInvalidoException("El monto a extraer debe ser mayor a cero.");
        }

        if (monto > this.saldo) {
            throw new FondosInsuficientesException("Operación denegada. La Caja de Ahorro no permite descubierto.");
        }

        this.saldo -= monto;
    }
}