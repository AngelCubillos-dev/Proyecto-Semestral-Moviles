package cl.mastermartini.productos.cliente;

import java.util.Optional;

/** Consulta a categorias-service. Es una interfaz para poder simularla en las pruebas. */
public interface CategoriaCliente {

    /** Datos mínimos de una categoría. */
    record CategoriaInfo(Long id, String nombre, boolean activa) { }

    /**
     * @return la categoría, o vacío si no existe
     * @throws cl.mastermartini.productos.error.ServicioNoDisponibleException si categorias-service no responde
     */
    Optional<CategoriaInfo> buscar(Long id);
}
