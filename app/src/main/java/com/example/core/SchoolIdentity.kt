package com.example.core

import android.content.Context
import com.example.data.ActiveSemesterOptions
import com.example.data.TeacherProfile

/**
 * Standar Identitas Sekolah Resmi (PAKETAPLIKASI.MD) — SMPN 1 GONDANG.
 * Digunakan sebagai nilai bawaan (editable) pada formulir Identitas, footer aplikasi,
 * kop surat seluruh dokumen PDF, dan blok tanda tangan resmi.
 */
object SchoolIdentity {
    const val PREFS_NAME = "siadmin_school_identity_prefs"
    const val KEY_GOV_NAME = "government_name"
    const val KEY_DEPT_NAME = "department_name"
    const val KEY_SCHOOL_NAME = "school_name"
    const val KEY_SCHOOL_NPSN = "school_npsn"
    const val KEY_SCHOOL_ADDRESS = "school_address"
    const val KEY_CITY_NAME = "city_name"
    const val KEY_ACADEMIC_YEAR = "academic_year"
    const val KEY_SEMESTER = "semester"
    const val KEY_PRINCIPAL_NAME = "principal_name"
    const val KEY_PRINCIPAL_NIP = "principal_nip"
    const val KEY_TEACHER_NAME = "teacher_name"
    const val KEY_TEACHER_NIP = "teacher_nip"

    const val DEFAULT_GOVERNMENT_NAME = "PEMERINTAH KABUPATEN MOJOKERTO"
    const val DEFAULT_DEPARTMENT_NAME = "DINAS PENDIDIKAN"
    const val DEFAULT_SCHOOL_NAME = "SMPN 1 GONDANG"
    const val DEFAULT_SCHOOL_ADDRESS = "Jalan Raya Karangkuten, Kecamatan Gondang, Kabupaten Mojokerto 61372"
    const val DEFAULT_SCHOOL_NPSN = "20502646"
    const val DEFAULT_CITY_NAME = "Kabupaten Mojokerto"
    const val DEFAULT_ACADEMIC_YEAR = "2026/2027"
    const val DEFAULT_SEMESTER = "Ganjil"
    const val DEFAULT_PRINCIPAL_NAME = "SUBAI, S.Pd."
    const val DEFAULT_PRINCIPAL_NIP = "196812071997031003"
    const val DEFAULT_TEACHER_NAME = "ILYAS, S.Pd."
    const val DEFAULT_TEACHER_NIP = "196908052007011026"

    fun defaultProfile(): TeacherProfile = TeacherProfile(
        governmentName = DEFAULT_GOVERNMENT_NAME,
        departmentName = DEFAULT_DEPARTMENT_NAME,
        schoolName = DEFAULT_SCHOOL_NAME,
        schoolNpsn = DEFAULT_SCHOOL_NPSN,
        schoolAddress = DEFAULT_SCHOOL_ADDRESS,
        cityName = DEFAULT_CITY_NAME,
        academicYear = DEFAULT_ACADEMIC_YEAR,
        semester = DEFAULT_SEMESTER,
        principalName = DEFAULT_PRINCIPAL_NAME,
        principalNip = DEFAULT_PRINCIPAL_NIP,
        teacherName = DEFAULT_TEACHER_NAME,
        teacherNip = DEFAULT_TEACHER_NIP
    )

    fun effective(profile: TeacherProfile?, context: Context? = null): TeacherProfile {
        val sp = context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        fun pick(remote: String?, prefKey: String, fallback: String): String {
            if (!remote.isNullOrBlank()) return remote.trim()
            val local = sp?.getString(prefKey, null)
            if (!local.isNullOrBlank()) return local.trim()
            return fallback
        }
        val rawSem = pick(profile?.semester, KEY_SEMESTER, DEFAULT_SEMESTER)
        val cleanSem = if (rawSem in ActiveSemesterOptions) rawSem else DEFAULT_SEMESTER
        return TeacherProfile(
            id = profile?.id.orEmpty(),
            userId = profile?.userId.orEmpty(),
            governmentName = pick(profile?.governmentName, KEY_GOV_NAME, DEFAULT_GOVERNMENT_NAME),
            departmentName = pick(profile?.departmentName, KEY_DEPT_NAME, DEFAULT_DEPARTMENT_NAME),
            schoolName = pick(profile?.schoolName, KEY_SCHOOL_NAME, DEFAULT_SCHOOL_NAME),
            schoolNpsn = pick(profile?.schoolNpsn, KEY_SCHOOL_NPSN, DEFAULT_SCHOOL_NPSN),
            schoolAddress = pick(profile?.schoolAddress, KEY_SCHOOL_ADDRESS, DEFAULT_SCHOOL_ADDRESS),
            cityName = pick(profile?.cityName, KEY_CITY_NAME, DEFAULT_CITY_NAME),
            academicYear = pick(profile?.academicYear, KEY_ACADEMIC_YEAR, DEFAULT_ACADEMIC_YEAR),
            semester = cleanSem,
            principalName = pick(profile?.principalName, KEY_PRINCIPAL_NAME, DEFAULT_PRINCIPAL_NAME),
            principalNip = pick(profile?.principalNip, KEY_PRINCIPAL_NIP, DEFAULT_PRINCIPAL_NIP),
            teacherName = pick(profile?.teacherName, KEY_TEACHER_NAME, DEFAULT_TEACHER_NAME),
            teacherNip = pick(profile?.teacherNip, KEY_TEACHER_NIP, DEFAULT_TEACHER_NIP),
            createdAt = profile?.createdAt,
            updatedAt = profile?.updatedAt
        )
    }

    fun saveLocalCache(context: Context, profile: TeacherProfile) {
        val cleanSem = if (profile.semester in ActiveSemesterOptions) profile.semester else DEFAULT_SEMESTER
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GOV_NAME, profile.governmentName.trim().ifBlank { DEFAULT_GOVERNMENT_NAME })
            .putString(KEY_DEPT_NAME, profile.departmentName.trim().ifBlank { DEFAULT_DEPARTMENT_NAME })
            .putString(KEY_SCHOOL_NAME, profile.schoolName.trim().ifBlank { DEFAULT_SCHOOL_NAME })
            .putString(KEY_SCHOOL_NPSN, profile.schoolNpsn.trim().ifBlank { DEFAULT_SCHOOL_NPSN })
            .putString(KEY_SCHOOL_ADDRESS, profile.schoolAddress.trim().ifBlank { DEFAULT_SCHOOL_ADDRESS })
            .putString(KEY_CITY_NAME, profile.cityName.trim().ifBlank { DEFAULT_CITY_NAME })
            .putString(KEY_ACADEMIC_YEAR, profile.academicYear.trim().ifBlank { DEFAULT_ACADEMIC_YEAR })
            .putString(KEY_SEMESTER, cleanSem)
            .putString(KEY_PRINCIPAL_NAME, profile.principalName.trim().ifBlank { DEFAULT_PRINCIPAL_NAME })
            .putString(KEY_PRINCIPAL_NIP, profile.principalNip.trim().ifBlank { DEFAULT_PRINCIPAL_NIP })
            .putString(KEY_TEACHER_NAME, profile.teacherName.trim().ifBlank { DEFAULT_TEACHER_NAME })
            .putString(KEY_TEACHER_NIP, profile.teacherNip.trim().ifBlank { DEFAULT_TEACHER_NIP })
            .apply()
    }
}
