package ar.edu.unlam.pb2.parcial2;

import java.util.HashMap;
import java.util.Map;

public class Banco {
    private Map<String, Cuenta> catalogo;
    private Notificador notificador;

    public Banco(Notificador notificador) {
        this.catalogo = new HashMap<>();
        this.notificador = notificador;
    }

    public void agregarCuenta(Cuenta cuenta) {
        this.catalogo.put(cuenta.getCbu(), cuenta);
    }

    public Cuenta buscarCuenta(String cbu) throws EntidadInexistenteException {
        if (!catalogo.containsKey(cbu)) {
            throw new EntidadInexistenteException("Contingencia: El CBU ingresado no se encuentra registrado.");
        }
        return catalogo.get(cbu);
    }

    public void transferir(String cbuOrigen, String cbuDestino, double monto) 
            throws EntidadInexistenteException, OperacionBloqueadaException, FondosInsuficientesException {
        
        // Se buscan las entidades 
        Cuenta origen = buscarCuenta(cbuOrigen);
        Cuenta destino = buscarCuenta(cbuDestino);

        if (monto <= 0) {
            throw new MontoInvalidoException("El monto a transferir debe ser mayor a cero.");
        }

       // se extrae el monto
        origen.extraer(monto);
        
        // si la extracción fue exitosa, depositamos en el destino
        destino.depositar(monto);

        // se notifica el éxito usando la interfaz desacoplada
        this.notificador.enviarNotificacion("Transferencia exitosa de $" + monto + " al CBU: " + cbuDestino);
    }
}