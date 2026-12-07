package ba.untz.attendance1

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

sealed interface StudentsUiState {
    data object Loading : StudentsUiState
    data class Success(val students: List<ApiStudent>) : StudentsUiState
    data class Error(val message: String) : StudentsUiState
}

class StudentsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<StudentsUiState>(StudentsUiState.Loading)
    val uiState: StateFlow<StudentsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = StudentsUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                StudentsUiState.Success(StudentsApiProvider.api.getStudents())
            } catch (e: IOException) {
                Log.e("Lab7", "Nema mreže", e)
                StudentsUiState.Error("Nema interneta.")
            } catch (e: HttpException) {
                Log.e("Lab7", "HTTP greška ${e.code()}", e)
                StudentsUiState.Error("Server je odgovorio greškom ${e.code()}.")
            } catch (e: SerializationException) {
                Log.e("Lab7", "JSON ne odgovara klasi", e)
                StudentsUiState.Error("Podaci nisu u očekivanom formatu.")
            }
        }
    }
}