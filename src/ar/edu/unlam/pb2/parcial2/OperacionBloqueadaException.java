package ar.edu.unlam.pb2.parcial2;

public class OperacionBloqueadaException extends Exception {
   
	private static final long serialVersionUID = 1L;

	public OperacionBloqueadaException(String mensaje) {
        super(mensaje);
    }
}