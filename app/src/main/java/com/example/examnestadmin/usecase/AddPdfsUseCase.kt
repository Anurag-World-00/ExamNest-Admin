package com.example.examnestadmin.usecase

import com.example.examnestadmin.models.PdfModel
import com.example.examnestadmin.repo.Repo

class AddPdfsUseCase (private val repo: Repo) {

    suspend operator fun invoke(pdfModel: PdfModel) = repo.addPdf(pdfModel)
}