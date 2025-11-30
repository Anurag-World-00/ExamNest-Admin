package com.example.examnestadmin.usecase

import com.example.examnestadmin.common.ResultedState
import com.example.examnestadmin.repo.Repo
import kotlinx.coroutines.flow.Flow

class UploadPdfUseCase(
    private val repo: Repo
) {
    suspend operator fun invoke(
        pdfBytes: ByteArray,
        fileName: String
    ): Flow<ResultedState<String>> =
        repo.uploadPdfToSupabase(pdfBytes, fileName)
}
