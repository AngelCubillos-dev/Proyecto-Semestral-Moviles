package cl.mastermartini.categorias;

import cl.mastermartini.categorias.modelo.Categoria;
import cl.mastermartini.categorias.repositorio.CategoriaRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

/** Carga las categorías que ya usa la app (datos ficticios) cuando la tabla está vacía. */
@Component
@ConditionalOnProperty(name = "categorias.semilla", havingValue = "true")
public class CargaInicial implements CommandLineRunner {

    private final CategoriaRepositorio repositorio;

    public CargaInicial(CategoriaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public void run(String... args) {
        if (repositorio.count() > 0) return;
        repositorio.saveAll(List.of(
                new Categoria("Chocolatería", "Bombones, coberturas y preparaciones con chocolate.", "Receta"),
                new Categoria("Pastelería", "Tortas, tartaletas y postres de vitrina.", "Receta"),
                new Categoria("Galletas", "Galletas y masas secas.", "Receta"),
                new Categoria("Bollería", "Croissants, brioche y masas fermentadas.", "Receta"),
                new Categoria("Empanadas", "Empanadas horneadas y fritas.", "Receta"),
                new Categoria("Heladería", "Gelatos, helados y sorbetes.", "Receta"),
                new Categoria("Masas de hoja", "Hojaldres y masas laminadas.", "Curso"),
                new Categoria("Chocolatería", "Técnicas de temperado y moldeo.", "Curso"),
                new Categoria("Chocolatería", "Coberturas, chocolates y cacao para producción.", "Producto"),
                new Categoria("Masas y harinas", "Harinas, masas congeladas y premezclas.", "Producto"),
                new Categoria("Insumos de heladería", "Bases, pastas y estabilizantes para gelato.", "Producto"),
                new Categoria("Utensilios", "Moldes, mangas y herramientas de pastelería.", "Producto")
        ));
    }
}
