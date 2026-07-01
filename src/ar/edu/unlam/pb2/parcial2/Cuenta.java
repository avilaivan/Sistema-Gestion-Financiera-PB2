package ar.edu.unlam.pb2.parcial2;

public abstract class Cuenta implements Congelable {
    protected String cbu;
    protected double saldo;
    protected boolean congelada;

    public Cuenta(String cbu, double saldoInicial) {

    	if (saldoInicial < 0) {
            throw new SaldoInicialNegativoException("El saldo inicial no puede ser negativo.");
        }
        this.cbu = cbu;
        this.saldo = saldoInicial;
        this.congelada = false;
    }

    public void depositar(double monto) {
        if (monto <= 0) {
            throw new MontoInvalidoException("El monto a depositar debe ser mayor a cero.");
        }
        this.saldo += monto;
    }

    // metodo abstracto: Cada hija define cómo extrae plata según sus reglas de negocio
    public abstract void extraer(double monto) throws FondosInsuficientesException, OperacionBloqueadaException;

    // entra implementación de la interfaz Congelable
    @Override
    public void congelar() {
        this.congelada = true;
    }

    @Override
    public void descongelar() {
        this.congelada = false;
    }

    @Override
    public boolean estaCongelada() {
        return this.congelada;
    }

    // Getters
    public double getSaldo() { return this.saldo; }
    public String getCbu() { return this.cbu; }
}