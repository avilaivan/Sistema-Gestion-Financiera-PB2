package ar.edu.unlam.pb2.parcial2;

public class MontoInvalidoException extends RuntimeException {
  
	private static final long serialVersionUID = 1L;

	public MontoInvalidoException(String mensaje) {
        super(mensaje);
    }
}