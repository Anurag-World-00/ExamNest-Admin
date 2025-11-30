package com.example.examnestadmin.repo

import com.example.examnestadmin.common.ResultedState
import com.example.examnestadmin.models.PdfModel
import com.example.examnestadmin.models.SubjectModel
import kotlinx.coroutines.flow.Flow

interface Repo {

    suspend fun addSubjects(subjectModel: SubjectModel) : Flow<ResultedState<String>>

    suspend fun addPdf(pdfModel: PdfModel) : Flow<ResultedState<String>>

     fun getAllSubjects() : Flow<ResultedState<List<SubjectModel>>>
    fun startListener()
    fun removeListener()

    suspend fun uploadPdfToSupabase(
        pdfBytes: ByteArray,
        fileName: String
    ): Flow<ResultedState<String>>

}