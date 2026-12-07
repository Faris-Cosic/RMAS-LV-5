package ba.untz.attendance1

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

@Serializable
data class ApiStudent(
    val id: Int,
    val name: String,
    val index: String,
    val year : Int,
    val photoUrl: String
)

interface StudentApi {
    @GET("lejlasaricgt/rmas-api/main/api/students.json")
    suspend fun getStudents(): List<ApiStudent>
}

object StudentsApiProvider {
    private val json = Json { ignoreUnknownKeys = true }

    val api: StudentApi = Retrofit.Builder()
        .baseUrl("https://raw.githubusercontent.com/") // mora završavati sa /
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(StudentApi::class.java)
}