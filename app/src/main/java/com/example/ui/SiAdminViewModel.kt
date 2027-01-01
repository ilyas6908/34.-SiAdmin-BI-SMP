package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AssessmentRecord
import com.example.data.SiAdminRepository
import com.example.data.StudentRecord
import com.example.data.TeacherProfile
import com.example.data.TeachingDevice
import com.example.data.TeachingJournal
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SiAdminViewModel(
    private val repository: SiAdminRepository
) : ViewModel() {

    private fun <T> Flow<T>.asUiState(fallbackMessage: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                emit(UiState.Error(root.localizedMessage ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<TeacherProfile?>> =
        repository.observeProfile().asUiState("Gagal memuat identitas guru.")

    val devicesState: StateFlow<UiState<List<TeachingDevice>>> =
        repository.observeDevices().asUiState("Gagal memuat perangkat ajar.")

    val journalsState: StateFlow<UiState<List<TeachingJournal>>> =
        repository.observeJournals().asUiState("Gagal memuat jurnal mengajar.")

    val studentsState: StateFlow<UiState<List<StudentRecord>>> =
        repository.observeStudents().asUiState("Gagal memuat daftar siswa.")

    val assessmentsState: StateFlow<UiState<List<AssessmentRecord>>> =
        repository.observeAssessments().asUiState("Gagal memuat rekap nilai.")

    private val _selectedGrade = MutableStateFlow(7)
    val selectedGrade: StateFlow<Int> = _selectedGrade.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("SEMUA")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun selectGrade(grade: Int) {
        if (grade in listOf(7, 8, 9)) _selectedGrade.value = grade
    }

    fun selectCategoryFilter(categoryKey: String) {
        _selectedCategoryFilter.value = categoryKey
    }

    fun saveProfile(profile: TeacherProfile, existsAlready: Boolean, onDone: () -> Unit = {}) {
        runMutation("Identitas guru & sekolah tersimpan.") {
            repository.saveProfile(profile, existsAlready).also {
                if (it.isSuccess) onDone()
            }
        }
    }

    fun saveDevice(device: TeachingDevice, onDone: () -> Unit = {}) {
        runMutation("Perangkat ajar tersimpan ke cloud.") {
            repository.saveDevice(device).also {
                if (it.isSuccess) onDone()
            }
        }
    }

    fun deleteDevice(deviceId: String) {
        runMutation("Perangkat ajar dihapus.") {
            repository.deleteDevice(deviceId)
        }
    }

    fun seedTemplatesForGrade(grade: Int) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.seedTemplatesForGrade(grade)
            _isBusy.value = false
            result.fold(
                onSuccess = { count -> _messages.emit("$count templat Kurikulum Merdeka Kelas $grade ditambahkan.") },
                onFailure = { e -> _messages.emit(e.localizedMessage ?: "Gagal memuat templat Kelas $grade.") }
            )
        }
    }

    fun saveJournal(journal: TeachingJournal, onDone: () -> Unit = {}) {
        runMutation("Jurnal mengajar tersimpan.") {
            repository.saveJournal(journal).also {
                if (it.isSuccess) onDone()
            }
        }
    }

    fun deleteJournal(journalId: String) {
        runMutation("Jurnal mengajar dihapus.") {
            repository.deleteJournal(journalId)
        }
    }

    fun saveStudent(student: StudentRecord, onDone: () -> Unit = {}) {
        runMutation("Data siswa tersimpan.") {
            repository.saveStudent(student).also {
                if (it.isSuccess) onDone()
            }
        }
    }

    fun deleteStudent(studentId: String) {
        runMutation("Data siswa dihapus.") {
            repository.deleteStudent(studentId)
        }
    }

    fun importStudents(students: List<StudentRecord>) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.importStudentsBatch(students)
            _isBusy.value = false
            result.fold(
                onSuccess = { count -> _messages.emit("$count siswa berhasil diimpor dari CSV.") },
                onFailure = { e -> _messages.emit(e.localizedMessage ?: "Gagal mengimpor file CSV siswa.") }
            )
        }
    }

    fun saveAssessment(record: AssessmentRecord, onDone: () -> Unit = {}) {
        runMutation("Nilai & kehadiran siswa tersimpan.") {
            repository.saveAssessment(record).also {
                if (it.isSuccess) onDone()
            }
        }
    }

    fun deleteAssessment(assessmentId: String) {
        runMutation("Catatan nilai dihapus.") {
            repository.deleteAssessment(assessmentId)
        }
    }

    fun emitMessage(text: String) {
        viewModelScope.launch { _messages.emit(text) }
    }

    private fun runMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result.fold(
                onSuccess = { _messages.emit(successMessage) },
                onFailure = { e -> _messages.emit(e.localizedMessage ?: "Terjadi kesalahan saat menyimpan data.") }
            )
        }
    }

    companion object {
        fun factory(repository: SiAdminRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { SiAdminViewModel(repository) }
        }
    }
}
