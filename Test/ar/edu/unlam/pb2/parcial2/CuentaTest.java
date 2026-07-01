package ar.edu.unlam.pb2.parcial2;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CuentaTest {

    // TESTS DE CREACIÓN Y GETTERS
    
    @Test
    public void testFallaRapidaPorSaldoInicialNegativo() {
        try {
            new CajaDeAhorro("CBU-CA-01", -500.0);
            fail("Debería abortar la creación si el saldo inicial es negativo.");
        } catch (SaldoInicialNegativoException e) {
            // El test pasa exitosamente porque atrapó la excepción esperada
        }
    }
    
    @Test
    public void testGettersDevuelvenValoresCorrectos() {
        Cuenta caja = new CajaDeAhorro("CBU-123", 1000.0);
        assertEquals("CBU-123", caja.getCbu());
        assertEquals(1000.0, caja.getSaldo());
    }

    // TESTS DE DEPÓSITOS

    @Test
    public void testDepositoExitosoIncrementaElSaldo() {
        Cuenta caja = new CajaDeAhorro("CBU-DEP", 1000.0);
        caja.depositar(500.0);
        assertEquals(1500.0, caja.getSaldo());
    }

    @Test
    public void testDepositarMontoInvalidoLanzaExcepcion() {
        Cuenta caja = new CajaDeAhorro("CBU-MAL", 1000.0);
        try {
            caja.depositar(0.0); // Probamos con cero
            fail("Debería haber lanzado MontoInvalidoException");
        } catch (MontoInvalidoException e) {
            // Pasa el test
        }
    }

    // TESTS DE CAJA DE AHORRO

    @Test
    public void testExtraccionExitosaEnCajaDeAhorro() {
        Cuenta caja = new CajaDeAhorro("CBU-CA", 2000.0);
        try {
            caja.extraer(500.0);
        } catch (Exception e) {
            fail("No debería lanzar excepción si hay fondos suficientes.");
        }
        assertEquals(1500.0, caja.getSaldo());
    }
    
    @Test
    public void testCajaDeAhorroFallaPorMontoInvalido() throws FondosInsuficientesException, OperacionBloqueadaException {
        Cuenta caja = new CajaDeAhorro("CBU-CA", 2000.0);
        try {
            caja.extraer(-100.0); // Probamos negativo
            fail("Debería haber lanzado MontoInvalidoException");
        } catch (MontoInvalidoException e) {
            // Pasa el test
        }
    }

    @Test
    public void testCajaDeAhorroFallaPorFondosInsuficientes() throws OperacionBloqueadaException {
        Cuenta caja = new CajaDeAhorro("CBU-CA", 1000.0);
        try {
            caja.extraer(1500.0);
            fail("Debería haber lanzado FondosInsuficientesException");
        } catch (FondosInsuficientesException e) {
            // Pasa el test
        }
    }

    @Test
    public void testCajaDeAhorroCongeladaImpideExtraccion() throws FondosInsuficientesException {
        Cuenta caja = new CajaDeAhorro("CBU-CA", 1000.0);
        caja.congelar();
        assertTrue(caja.estaCongelada()); 
        
        try {
            caja.extraer(100.0);
            fail("Debería haber lanzado OperacionBloqueadaException");
        } catch (OperacionBloqueadaException e) {
            // Pasa el test
        }
    }

    // TESTS DE CUENTA CORRIENTE

    @Test
    public void testCalculoDeComisionesPorDescubiertoEnCuentaCorriente() {
        CuentaCorriente cuenta = new CuentaCorriente("CBU-CC", 1000.0, 500.0);
        try {
            cuenta.extraer(1200.0); // Usa $200 de descubierto -> $10 comisión
        } catch (Exception e) {
            fail("No debería lanzar excepción, la extracción está dentro del límite.");
        }
        assertEquals(-210.0, cuenta.getSaldo());
    }
    
    @Test
    public void testCuentaCorrienteFallaPorMontoInvalido() throws FondosInsuficientesException, OperacionBloqueadaException {
        CuentaCorriente cuenta = new CuentaCorriente("CBU-CC", 1000.0, 500.0);
        try {
            cuenta.extraer(0.0);
            fail("Debería haber lanzado MontoInvalidoException");
        } catch (MontoInvalidoException e) {
            // Pasa el test
        }
    }

    @Test
    public void testCuentaCorrienteFallaSiSuperaSaldoYDescubierto() throws OperacionBloqueadaException {
        CuentaCorriente cc = new CuentaCorriente("CBU-CC", 1000.0, 500.0);
        try {
            cc.extraer(1600.0); // Supera los $1500 totales disponibles
            fail("Debería haber lanzado FondosInsuficientesException");
        } catch (FondosInsuficientesException e) {
            // Pasa el test
        }
    }
    
    @Test
    public void testCuentaCorrienteCongeladaImpideExtraccion() throws FondosInsuficientesException {
        CuentaCorriente cc = new CuentaCorriente("CBU-CC", 1000.0, 500.0);
        cc.congelar();
        
        try {
            cc.extraer(100.0);
            fail("Debería haber lanzado OperacionBloqueadaException");
        } catch (OperacionBloqueadaException e) {
            // Pasa el test
        }
    }

    @Test
    public void testDescongelarCuentaPermiteOperarNuevamente() {
        Cuenta caja = new CajaDeAhorro("CBU-DESCONG", 2000.0);
        caja.congelar();
        assertTrue(caja.estaCongelada(), "La cuenta debe estar congelada.");
        
        caja.descongelar(); 
        assertFalse(caja.estaCongelada(), "La cuenta debe estar descongelada.");
        
        try {
            caja.extraer(500.0);
        } catch (Exception e) {
            fail("No debería lanzar excepción porque la cuenta fue descongelada.");
        }
    }
}