package cl.esucar.tutorvirtual.data.remote

/** Respuesta de GET api/content: refleja el JSON del microservicio. */
data class ContentDto(
    val stages: List<StageDto>,
    val faqs: List<FaqDto>
)

data class StageDto(
    val id: Int,
    val position: Int,
    val title: String,
    val description: String,
    val format: String,
    val deadline: String,
    val rubric: List<String>,
    val steps: List<StepDto>
)

data class StepDto(val title: String, val content: String)

data class FaqDto(val category: String, val question: String, val answer: String)