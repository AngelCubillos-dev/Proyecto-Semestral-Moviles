package cl.mastermartini.productos.cliente;

import cl.mastermartini.productos.error.ServicioNoDisponibleException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Optional;

/** Implementación real: llama por HTTP a GET {categorias.url}/api/categorias/{id}. */
@Component
public class CategoriaClienteHttp implements CategoriaCliente {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Respuesta(Long id, String nombre, boolean activa) { }

    private final RestClient http;

    public CategoriaClienteHttp(@Value("${categorias.url}") String url,
                                @Value("${categorias.timeout-ms:3000}") int timeoutMs) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofMillis(timeoutMs));
        fabrica.setReadTimeout(Duration.ofMillis(timeoutMs));
        this.http = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    @Override
    public Optional<CategoriaInfo> buscar(Long id) {
        try {
            Respuesta r = http.get().uri("/api/categorias/{id}", id).retrieve().body(Respuesta.class);
            return r == null ? Optional.empty() : Optional.of(new CategoriaInfo(r.id(), r.nombre(), r.activa()));
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (ResourceAccessException ex) {
            throw new ServicioNoDisponibleException("El servicio de categorías no está disponible. Intenta más tarde.");
        } catch (RestClientException ex) {
            throw new ServicioNoDisponibleException("No se pudo consultar el servicio de categorías.");
        }
    }
}
