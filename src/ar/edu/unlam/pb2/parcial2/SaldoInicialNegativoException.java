package ar.edu.unlam.pb2.parcial2;

public class SaldoInicialNegativoException extends RuntimeException {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public SaldoInicialNegativoException(String mensaje) {
        super(mensaje);
    }
}