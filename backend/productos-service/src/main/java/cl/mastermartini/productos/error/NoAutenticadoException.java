package cl.mastermartini.productos.error;

public class NoAutenticadoException extends RuntimeException {
    public NoAutenticadoException(String mensaje) { super(mensaje); }
}
