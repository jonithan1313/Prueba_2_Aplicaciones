package cl.esucar.tutorvirtualapi;

import java.util.List;

/** Contenido académico completo: etapas del trabajo de título y preguntas frecuentes. */
public record Content(List<Stage> stages, List<Faq> faqs) {

    public record Stage(
            int id,
            int position,
            String title,
            String description,
            String format,
            String deadline,
            List<String> rubric,
            List<Step> steps) {
    }

    public record Step(String title, String content) {
    }

    public record Faq(String category, String question, String answer) {
    }
}