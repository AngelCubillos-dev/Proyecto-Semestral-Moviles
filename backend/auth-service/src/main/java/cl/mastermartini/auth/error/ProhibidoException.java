package cl.mastermartini.auth.error;

public class ProhibidoException extends RuntimeException {
    public ProhibidoException(String mensaje) { super(mensaje); }
}
