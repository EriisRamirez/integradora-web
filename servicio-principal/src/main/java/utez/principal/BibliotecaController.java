package utez.principal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

@RestController
public class BibliotecaController {

    private final LibroRepository libroRepo;
    private final AutorRepository autorRepo;
    private final RestClient restClient;

    @Value("${app.auxiliar.url}")
    private String auxiliarUrl;

    public BibliotecaController(LibroRepository libroRepo, AutorRepository autorRepo) {
        this.libroRepo = libroRepo;
        this.autorRepo = autorRepo;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1500);
        factory.setReadTimeout(1500);
        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .build();
    }

    @Bean
    CommandLineRunner precargarAutores(AutorRepository autores) {
        return args -> {
            if (autores.count() == 0) {
                autores.save(new Autor("Gabriel Garcia Marquez", "Colombia"));
                autores.save(new Autor("Elena Poniatowska", "Mexico"));
            }
        };
    }

    @GetMapping("/autores")
    public List<Autor> listarAutores() {
        return autorRepo.findAll();
    }

    @GetMapping("/libros")
    public List<Libro> listarLibros() {
        List<Libro> libros = libroRepo.findAll();
        libros.forEach(this::adjuntarMulta);
        return libros;
    }

    @GetMapping("/libros/{id}")
    public Libro buscarLibro(@PathVariable Long id) {
        Libro libro = libroRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));
        adjuntarMulta(libro);
        return libro;
    }

    @GetMapping("/autores/{id}/libros")
    public List<Libro> librosPorAutor(@PathVariable Long id) {
        if (!autorRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Autor no encontrado");
        }
        List<Libro> libros = libroRepo.findByAutorId(id);
        libros.forEach(this::adjuntarMulta);
        return libros;
    }

    @PostMapping("/libros")
    public ResponseEntity<Libro> crearLibro(@Valid @RequestBody CrearLibroRequest req) {
        Autor autor = autorRepo.findById(req.autorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Autor invalido"));

        Libro libro = new Libro();
        libro.setTitulo(req.titulo().trim());
        libro.setSeccion(req.seccion().trim());
        libro.setDiasAtraso(req.diasAtraso() != null ? req.diasAtraso() : 0);
        libro.setAutor(autor);

        Libro guardado = libroRepo.save(libro);
        adjuntarMulta(guardado);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    private void adjuntarMulta(Libro libro) {
        try {
            String base = auxiliarUrl.endsWith("/")
                    ? auxiliarUrl.substring(0, auxiliarUrl.length() - 1)
                    : auxiliarUrl;

            String uri = UriComponentsBuilder.fromUriString(base + "/api/multas")
                    .queryParam("seccion", libro.getSeccion())
                    .queryParam("diasAtraso", libro.getDiasAtraso() != null ? libro.getDiasAtraso() : 1)
                    .toUriString();

            @SuppressWarnings("unchecked")
            Map<String, Object> body = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(Map.class);

            if (body != null && body.get("multaPorDia") instanceof Number numero) {
                libro.setMultaPorDia(numero.doubleValue());
            }
        } catch (Exception ignored) {
            // Si el servicio auxiliar esta caido o tarda, no truena el servicio principal
        }
    }

    public record CrearLibroRequest(
            @NotBlank String titulo,
            @NotBlank String seccion,
            @Min(0) Integer diasAtraso,
            @NotNull Long autorId
    ) {}
}