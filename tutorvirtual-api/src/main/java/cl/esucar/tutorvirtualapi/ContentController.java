package cl.esucar.tutorvirtualapi;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.json.JsonMapper;

/** Endpoints de solo lectura con el contenido del Tutor Virtual. */
@RestController
@RequestMapping("/api")
public class ContentController {

    private final Content content;

    public ContentController() {
        try (InputStream in = new ClassPathResource("content.json").getInputStream()) {
            this.content = JsonMapper.builder().build().readValue(in, Content.class);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer content.json", e);
        }
    }

    /** Todo el contenido en una sola llamada (la usará la app para sincronizar). */
    @GetMapping("/content")
    public Content all() {
        return content;
    }

    @GetMapping("/stages")
    public List<Content.Stage> stages() {
        return content.stages();
    }

    @GetMapping("/stages/{id}")
    public Content.Stage stage(@PathVariable int id) {
        return content.stages().stream()
                .filter(s -> s.id() == id)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Etapa no encontrada"));
    }

    @GetMapping("/faqs")
    public List<Content.Faq> faqs() {
        return content.faqs();
    }
}