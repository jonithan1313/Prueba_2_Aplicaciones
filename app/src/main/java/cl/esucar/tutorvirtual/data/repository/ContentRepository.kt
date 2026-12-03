package cl.esucar.tutorvirtual.data.repository

import android.content.Context
import androidx.room.withTransaction
import cl.esucar.tutorvirtual.data.local.AppDatabase
import cl.esucar.tutorvirtual.data.local.FaqEntity
import cl.esucar.tutorvirtual.data.local.StageEntity
import cl.esucar.tutorvirtual.data.local.StepEntity
import cl.esucar.tutorvirtual.data.remote.ApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Contenido académico (etapas, guía, FAQ). Se siembra desde assets/content.json para funcionar
 * offline y se actualiza desde la API REST (HU-11). La UI siempre lee desde Room.
 */
class ContentRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val api: ApiService
) {
    private val dao = db.contentDao()

    // Evita que la siembra inicial y la sincronización escriban al mismo tiempo.
    private val lock = Mutex()

    fun stages(): Flow<List<StageEntity>> = dao.observeStages()
    fun stage(id: Int): Flow<StageEntity?> = dao.observeStage(id)
    fun steps(stageId: Int): Flow<List<StepEntity>> = dao.observeSteps(stageId)
    fun faqs(): Flow<List<FaqEntity>> = dao.observeFaqs()
    suspend fun getStage(id: Int): StageEntity? = dao.getStage(id)

    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        lock.withLock {
            if (dao.countStages() > 0) return@withLock
            val text = context.assets.open("content.json").bufferedReader().use { it.readText() }
            val root = JSONObject(text)

            val stages = mutableListOf<StageEntity>()
            val steps = mutableListOf<StepEntity>()
            root.getJSONArray("stages").objects().forEach { o ->
                val id = o.getInt("id")
                stages += StageEntity(
                    id = id,
                    position = o.getInt("position"),
                    title = o.getString("title"),
                    description = o.getString("description"),
                    format = o.getString("format"),
                    deadline = o.getString("deadline"),
                    rubric = o.getJSONArray("rubric").strings().joinToString("\n")
                )
                o.getJSONArray("steps").objects().forEachIndexed { i, s ->
                    steps += StepEntity(
                        stageId = id, position = i + 1,
                        title = s.getString("title"), content = s.getString("content")
                    )
                }
            }
            val faqs = root.getJSONArray("faqs").objects().mapIndexed { i, f ->
                FaqEntity(i + 1, f.getString("category"), f.getString("question"), f.getString("answer"))
            }
            replaceContent(stages, steps, faqs)
        }
    }

    /** Descarga el contenido desde la API y reemplaza el local. Si falla, Room queda intacto. */
    suspend fun syncFromApi(): Result<Unit> = withContext(Dispatchers.IO) {
        lock.withLock {
            try {
                val dto = api.getContent()
                if (dto.stages.isEmpty()) error("El servidor devolvió contenido vacío")

                val stages = dto.stages.map {
                    StageEntity(
                        id = it.id, position = it.position, title = it.title,
                        description = it.description, format = it.format, deadline = it.deadline,
                        rubric = it.rubric.joinToString("\n")
                    )
                }
                val steps = dto.stages.flatMap { st ->
                    st.steps.mapIndexed { i, s ->
                        StepEntity(stageId = st.id, position = i + 1, title = s.title, content = s.content)
                    }
                }
                val faqs = dto.faqs.mapIndexed { i, f ->
                    FaqEntity(i + 1, f.category, f.question, f.answer)
                }
                replaceContent(stages, steps, faqs)
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private suspend fun replaceContent(
        stages: List<StageEntity>,
        steps: List<StepEntity>,
        faqs: List<FaqEntity>
    ) {
        db.withTransaction {
            dao.deleteSteps()
            dao.deleteStages()
            dao.deleteFaqs()
            dao.insertStages(stages)
            dao.insertSteps(steps)
            dao.insertFaqs(faqs)
        }
    }

    private fun JSONArray.objects(): List<JSONObject> = List(length()) { getJSONObject(it) }
    private fun JSONArray.strings(): List<String> = List(length()) { getString(it) }
}