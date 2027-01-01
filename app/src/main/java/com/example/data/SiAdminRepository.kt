package com.example.data

import android.content.Context
import com.example.R
import com.example.core.CurriculumTemplates
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SiAdminRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Silakan masuk dengan akun Google terlebih dahulu.")
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.logFirestoreCatch(uid: String, operation: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, operation, path)
            }
            throw error
        }

    // --- PROFILE ---

    fun observeProfile(): Flow<TeacherProfile?> = flow {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("profile").document("main")
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(TeacherProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreCatch(uid, OperationType.GET, docRef.path)
        )
    }

    suspend fun saveProfile(profile: TeacherProfile, existsAlready: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/profile/main"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("profile").document("main")
            docPath = docRef.path
            val cleanSemester = if (profile.semester in ActiveSemesterOptions) profile.semester else "Ganjil"
            if (existsAlready) {
                val updates = mapOf(
                    "governmentName" to profile.governmentName.trim().take(120),
                    "departmentName" to profile.departmentName.trim().take(120),
                    "teacherName" to profile.teacherName.trim().take(120),
                    "teacherNip" to profile.teacherNip.trim().take(40),
                    "schoolName" to profile.schoolName.trim().take(160),
                    "schoolNpsn" to profile.schoolNpsn.trim().take(20),
                    "schoolAddress" to profile.schoolAddress.trim().take(250),
                    "cityName" to profile.cityName.trim().take(80),
                    "principalName" to profile.principalName.trim().take(120),
                    "principalNip" to profile.principalNip.trim().take(40),
                    "academicYear" to profile.academicYear.trim().ifBlank { "2026/2027" }.take(30),
                    "semester" to cleanSemester,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "governmentName" to profile.governmentName.trim().take(120),
                    "departmentName" to profile.departmentName.trim().take(120),
                    "teacherName" to profile.teacherName.trim().take(120),
                    "teacherNip" to profile.teacherNip.trim().take(40),
                    "schoolName" to profile.schoolName.trim().take(160),
                    "schoolNpsn" to profile.schoolNpsn.trim().take(20),
                    "schoolAddress" to profile.schoolAddress.trim().take(250),
                    "cityName" to profile.cityName.trim().take(80),
                    "principalName" to profile.principalName.trim().take(120),
                    "principalNip" to profile.principalNip.trim().take(40),
                    "academicYear" to profile.academicYear.trim().ifBlank { "2026/2027" }.take(30),
                    "semester" to cleanSemester,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- TEACHING DEVICES (KELAS 7, 8, 9) ---

    fun observeDevices(): Flow<List<TeachingDevice>> = flow {
        val uid = requireUserId()
        val colRef = userDoc(uid).collection("devices")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TeachingDevice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy({ it.grade }, { it.category }, { it.code }, { it.title }))
                }
                .logFirestoreCatch(uid, OperationType.LIST, colRef.path)
        )
    }

    suspend fun saveDevice(device: TeachingDevice): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/devices"
        return try {
            val uid = requireUserId()
            val cleanTitle = device.title.trim().take(180)
            require(cleanTitle.isNotEmpty()) { "Judul perangkat ajar wajib diisi." }
            val cleanGrade = if (device.grade in GradeLevels) device.grade else 7
            val cleanCategory = DeviceCategory.fromRaw(device.category).name
            val cleanSemester = if (device.semester in SemesterOptions) device.semester else "Ganjil"
            val cleanStatus = DocumentStatus.fromRaw(device.status).name
            val cleanJp = device.durationJp.coerceIn(0, 200)

            val colRef = userDoc(uid).collection("devices")
            if (device.id.isBlank()) {
                val docRef = colRef.document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "grade" to cleanGrade,
                    "category" to cleanCategory,
                    "semester" to cleanSemester,
                    "code" to device.code.trim().take(40),
                    "title" to cleanTitle,
                    "element" to device.element.trim().take(80),
                    "durationJp" to cleanJp,
                    "objectives" to device.objectives.trim().take(2000),
                    "content" to device.content.trim().take(8000),
                    "status" to cleanStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val docRef = colRef.document(device.id)
                docPath = docRef.path
                val updates = mapOf(
                    "grade" to cleanGrade,
                    "category" to cleanCategory,
                    "semester" to cleanSemester,
                    "code" to device.code.trim().take(40),
                    "title" to cleanTitle,
                    "element" to device.element.trim().take(80),
                    "durationJp" to cleanJp,
                    "objectives" to device.objectives.trim().take(2000),
                    "content" to device.content.trim().take(8000),
                    "status" to cleanStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteDevice(deviceId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/devices/$deviceId"
        return try {
            val uid = requireUserId()
            require(deviceId.isNotBlank()) { "ID perangkat tidak valid." }
            val docRef = userDoc(uid).collection("devices").document(deviceId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedTemplatesForGrade(grade: Int): Result<Int> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/devices"
        return try {
            val uid = requireUserId()
            val templates = CurriculumTemplates.templatesForGrade(grade)
            if (templates.isEmpty()) return Result.success(0)
            val batch = db.batch()
            val colRef = userDoc(uid).collection("devices")
            docPath = colRef.path
            templates.forEach { tpl ->
                val docRef = colRef.document()
                val payload = mapOf(
                    "userId" to uid,
                    "grade" to tpl.grade,
                    "category" to tpl.category,
                    "semester" to tpl.semester,
                    "code" to tpl.code,
                    "title" to tpl.title,
                    "element" to tpl.element,
                    "durationJp" to tpl.durationJp,
                    "objectives" to tpl.objectives,
                    "content" to tpl.content,
                    "status" to tpl.status,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(docRef, payload)
            }
            batch.commit().await()
            Result.success(templates.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- TEACHING JOURNALS ---

    fun observeJournals(): Flow<List<TeachingJournal>> = flow {
        val uid = requireUserId()
        val colRef = userDoc(uid).collection("journals")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TeachingJournal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<TeachingJournal> { it.dateIso }.thenBy { it.classGroup })
                }
                .logFirestoreCatch(uid, OperationType.LIST, colRef.path)
        )
    }

    suspend fun saveJournal(journal: TeachingJournal): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/journals"
        return try {
            val uid = requireUserId()
            val cleanTopic = journal.topic.trim().take(200)
            val cleanClass = journal.classGroup.trim().take(30)
            val cleanDate = journal.dateIso.trim().take(20)
            require(cleanTopic.isNotEmpty()) { "Materi pokok / TP wajib diisi." }
            require(cleanClass.isNotEmpty()) { "Rombel / kelas wajib diisi." }
            require(cleanDate.length >= 8) { "Tanggal jurnal tidak valid." }
            val cleanGrade = if (journal.grade in GradeLevels) journal.grade else 7

            val colRef = userDoc(uid).collection("journals")
            if (journal.id.isBlank()) {
                val docRef = colRef.document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "dateIso" to cleanDate,
                    "grade" to cleanGrade,
                    "classGroup" to cleanClass,
                    "lessonPeriod" to journal.lessonPeriod.trim().take(30),
                    "topic" to cleanTopic,
                    "activitySummary" to journal.activitySummary.trim().take(2500),
                    "attendanceNotes" to journal.attendanceNotes.trim().take(500),
                    "reflection" to journal.reflection.trim().take(1000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val docRef = colRef.document(journal.id)
                docPath = docRef.path
                val updates = mapOf(
                    "dateIso" to cleanDate,
                    "grade" to cleanGrade,
                    "classGroup" to cleanClass,
                    "lessonPeriod" to journal.lessonPeriod.trim().take(30),
                    "topic" to cleanTopic,
                    "activitySummary" to journal.activitySummary.trim().take(2500),
                    "attendanceNotes" to journal.attendanceNotes.trim().take(500),
                    "reflection" to journal.reflection.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteJournal(journalId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/journals/$journalId"
        return try {
            val uid = requireUserId()
            require(journalId.isNotBlank())
            val docRef = userDoc(uid).collection("journals").document(journalId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- STUDENTS ---

    fun observeStudents(): Flow<List<StudentRecord>> = flow {
        val uid = requireUserId()
        val colRef = userDoc(uid).collection("students")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy({ it.grade }, { it.classGroup }, { it.fullName.lowercase() }))
                }
                .logFirestoreCatch(uid, OperationType.LIST, colRef.path)
        )
    }

    suspend fun saveStudent(student: StudentRecord): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students"
        return try {
            val uid = requireUserId()
            val cleanName = student.fullName.trim().take(120)
            val cleanClass = student.classGroup.trim().take(30)
            require(cleanName.isNotEmpty()) { "Nama siswa wajib diisi." }
            require(cleanClass.isNotEmpty()) { "Rombel siswa wajib diisi." }
            val cleanGender = if (student.gender == "P") "P" else "L"
            val cleanGrade = if (student.grade in GradeLevels) student.grade else 7

            val colRef = userDoc(uid).collection("students")
            if (student.id.isBlank()) {
                val docRef = colRef.document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to cleanName,
                    "nisn" to student.nisn.trim().take(30),
                    "gender" to cleanGender,
                    "grade" to cleanGrade,
                    "classGroup" to cleanClass,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val docRef = colRef.document(student.id)
                docPath = docRef.path
                val updates = mapOf(
                    "fullName" to cleanName,
                    "nisn" to student.nisn.trim().take(30),
                    "gender" to cleanGender,
                    "grade" to cleanGrade,
                    "classGroup" to cleanClass,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStudent(studentId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students/$studentId"
        return try {
            val uid = requireUserId()
            require(studentId.isNotBlank())
            val docRef = userDoc(uid).collection("students").document(studentId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun importStudentsBatch(students: List<StudentRecord>): Result<Int> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students"
        return try {
            val uid = requireUserId()
            if (students.isEmpty()) return Result.success(0)
            val colRef = userDoc(uid).collection("students")
            docPath = colRef.path
            val limited = students.take(200)
            val batch = db.batch()
            limited.forEach { st ->
                val cleanName = st.fullName.trim().take(120)
                if (cleanName.isNotEmpty()) {
                    val docRef = colRef.document()
                    val cleanGrade = if (st.grade in GradeLevels) st.grade else 7
                    val cleanGender = if (st.gender == "P") "P" else "L"
                    val payload = mapOf(
                        "userId" to uid,
                        "fullName" to cleanName,
                        "nisn" to st.nisn.trim().take(30),
                        "gender" to cleanGender,
                        "grade" to cleanGrade,
                        "classGroup" to st.classGroup.trim().ifBlank { defaultClassGroupForGrade(cleanGrade) }.take(30),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(docRef, payload)
                }
            }
            batch.commit().await()
            Result.success(limited.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- ASSESSMENTS ---

    fun observeAssessments(): Flow<List<AssessmentRecord>> = flow {
        val uid = requireUserId()
        val colRef = userDoc(uid).collection("assessments")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AssessmentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy({ it.grade }, { it.classGroup }, { it.studentName.lowercase() }, { it.title }))
                }
                .logFirestoreCatch(uid, OperationType.LIST, colRef.path)
        )
    }

    suspend fun saveAssessment(record: AssessmentRecord): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/assessments"
        return try {
            val uid = requireUserId()
            val cleanStudentId = record.studentId.trim()
            val cleanStudentName = record.studentName.trim().take(120)
            val cleanTitle = record.title.trim().take(150)
            val cleanClass = record.classGroup.trim().take(30)
            require(cleanStudentId.isNotEmpty()) { "Pilih siswa terlebih dahulu." }
            require(cleanStudentName.isNotEmpty()) { "Nama siswa tidak valid." }
            require(cleanTitle.isNotEmpty()) { "Judul penilaian wajib diisi." }
            require(cleanClass.isNotEmpty()) { "Rombel wajib diisi." }

            val cleanGrade = if (record.grade in GradeLevels) record.grade else 7
            val cleanSemester = if (record.semester in ActiveSemesterOptions) record.semester else "Genap"
            val cleanType = AssessmentType.fromRaw(record.assessmentType).name
            val cleanAttendance = AttendanceStatus.fromRaw(record.attendanceStatus).name
            val cleanScore = record.score.coerceIn(0, 100)

            val colRef = userDoc(uid).collection("assessments")
            if (record.id.isBlank()) {
                val docRef = colRef.document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "studentId" to cleanStudentId,
                    "studentName" to cleanStudentName,
                    "grade" to cleanGrade,
                    "classGroup" to cleanClass,
                    "semester" to cleanSemester,
                    "assessmentType" to cleanType,
                    "title" to cleanTitle,
                    "score" to cleanScore,
                    "attendanceStatus" to cleanAttendance,
                    "notes" to record.notes.trim().take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val docRef = colRef.document(record.id)
                docPath = docRef.path
                val updates = mapOf(
                    "studentId" to cleanStudentId,
                    "studentName" to cleanStudentName,
                    "grade" to cleanGrade,
                    "classGroup" to cleanClass,
                    "semester" to cleanSemester,
                    "assessmentType" to cleanType,
                    "title" to cleanTitle,
                    "score" to cleanScore,
                    "attendanceStatus" to cleanAttendance,
                    "notes" to record.notes.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAssessment(assessmentId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/assessments/$assessmentId"
        return try {
            val uid = requireUserId()
            require(assessmentId.isNotBlank())
            val docRef = userDoc(uid).collection("assessments").document(assessmentId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
