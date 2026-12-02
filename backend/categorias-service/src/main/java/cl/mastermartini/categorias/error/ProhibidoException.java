package cl.mastermartini.categorias.error;

public class ProhibidoException extends RuntimeException {
    public ProhibidoException(String mensaje) { super(mensaje); }
}
