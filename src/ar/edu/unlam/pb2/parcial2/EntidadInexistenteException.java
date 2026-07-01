package ar.edu.unlam.pb2.parcial2;

public class EntidadInexistenteException extends Exception {
   
	private static final long serialVersionUID = 1L;

	public EntidadInexistenteException(String mensaje) {
        super(mensaje);
    }
}