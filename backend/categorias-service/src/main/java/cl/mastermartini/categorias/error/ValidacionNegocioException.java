package cl.mastermartini.categorias.error;

/** Error de una regla de negocio asociada a un campo (se responde 400 con "errores": {campo: mensaje}). */
public class ValidacionNegocioException extends RuntimeException {
    private final String campo;

    public ValidacionNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() { return campo; }
}
