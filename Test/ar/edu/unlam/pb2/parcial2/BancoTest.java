package ar.edu.unlam.pb2.parcial2;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BancoTest {

    // Se crea un Notificador falso para usar en los tests
    private Notificador notificadorDummy = new Notificador() {
        @Override
        public void enviarNotificacion(String mensaje) {
        }
    };

    @Test
    public void testContingenciaPorInexistenciaDeCbuDestino() throws OperacionBloqueadaException, FondosInsuficientesException {
        
        Banco banco = new Banco(notificadorDummy);
        Cuenta origen = new CajaDeAhorro("CBU-ORIGEN", 5000.0);
        banco.agregarCuenta(origen);

        // Se transfiere a un CBU que no agregamos al banco
        try {
            banco.transferir("CBU-ORIGEN", "CBU-INVENTADO", 1000.0);
            fail("Debería lanzar excepción verificada por CBU inexistente.");
        } catch (EntidadInexistenteException e) {
            // El test pasa exitosamente
        }
    }

    @Test
    public void testRestriccionPorBloqueoOperativo() throws EntidadInexistenteException, FondosInsuficientesException {
        
        Banco banco = new Banco(notificadorDummy);
        Cuenta origen = new CajaDeAhorro("CBU-ORIGEN", 5000.0);
        Cuenta destino = new CuentaCorriente("CBU-DESTINO", 0.0, 1000.0);
        
        banco.agregarCuenta(origen);
        banco.agregarCuenta(destino);

        // Congelamos la cuenta de origen
        origen.congelar();

        try {
            banco.transferir("CBU-ORIGEN", "CBU-DESTINO", 1000.0);
            fail("Debería rechazar la transferencia porque el origen está congelado.");
        } catch (OperacionBloqueadaException e) {
            // El test pasa exitosamente
        }

        // Se valida que los saldos hayan quedado intactos
        assertEquals(5000.0, origen.getSaldo(), "El saldo origen no debe alterarse tras un bloqueo.");
        assertEquals(0.0, destino.getSaldo(), "El saldo destino no debe alterarse tras un bloqueo.");
    }

    @Test
    public void testTransferenciaExitosaIntegral() {
        
        Banco banco = new Banco(notificadorDummy);
        Cuenta origen = new CajaDeAhorro("CBU-CA", 3000.0);
        Cuenta destino = new CuentaCorriente("CBU-CC", 500.0, 2000.0);
        
        banco.agregarCuenta(origen);
        banco.agregarCuenta(destino);

        try {
            banco.transferir("CBU-CA", "CBU-CC", 1000.0);
        } catch (Exception e) {
            fail("La transferencia es valida, no deberia lanzar ninguna excepcion.");
        }

        assertEquals(2000.0, origen.getSaldo(), "Se debio descontar $1000 de la CA.");
        assertEquals(1500.0, destino.getSaldo(), "Se debio acreditar $1000 en la CC.");
    }

    @Test
    public void testContingenciaYConsistenciaTransaccionalPorFondosInsuficientes() throws EntidadInexistenteException, OperacionBloqueadaException {
        
        Banco banco = new Banco(notificadorDummy);
        Cuenta origen = new CajaDeAhorro("CBU-ORIGEN", 1000.0); // Solo tiene 1000
        Cuenta destino = new CuentaCorriente("CBU-DESTINO", 0.0, 500.0);
        
        banco.agregarCuenta(origen);
        banco.agregarCuenta(destino);

        // Se transfieren 1500, superando el saldo de la Caja de Ahorro
        try {
            banco.transferir("CBU-ORIGEN", "CBU-DESTINO", 1500.0);
            fail("Debería lanzar la excepción de contingencia por falta de fondos.");
        } catch (FondosInsuficientesException e) {
            // El test pasa exitosamente
        }

        assertEquals(1000.0, origen.getSaldo(), "El saldo origen debe mantenerse intacto.");
        assertEquals(0.0, destino.getSaldo(), "El saldo destino debe mantenerse intacto.");
    }
    
    @Test
    public void testFallaRapidaPorMontoInvalidoEnTransferencia() throws EntidadInexistenteException, OperacionBloqueadaException, FondosInsuficientesException {
        
        Banco banco = new Banco(notificadorDummy);
        Cuenta origen = new CajaDeAhorro("CBU-1", 5000.0);
        Cuenta destino = new CajaDeAhorro("CBU-2", 1000.0);
        banco.agregarCuenta(origen);
        banco.agregarCuenta(destino);

        // Se transfieren $0 (rompe regla de contrato)
        try {
            banco.transferir("CBU-1", "CBU-2", 0.0); 
            fail("Debería abortar inmediatamente si el monto a transferir es cero o negativo.");
        } catch (MontoInvalidoException e) {
            // El test pasa exitosamente
        }
    }
    
    @Test
    public void testContingenciaPorInexistenciaDeCbuOrigen() throws OperacionBloqueadaException, FondosInsuficientesException {
        
        Banco banco = new Banco(notificadorDummy);
        Cuenta destino = new CajaDeAhorro("CBU-DESTINO", 5000.0);
        banco.agregarCuenta(destino); // se agrega solo el destino

        // Se transfiere desde un CBU que no está en el catálogo
        try {
            banco.transferir("CBU-ORIGEN-FALSO", "CBU-DESTINO", 1000.0);
            fail("Debería lanzar excepción verificada si el CBU origen no existe.");
        } catch (EntidadInexistenteException e) {
            // El test pasa exitosamente
        }
    }
}