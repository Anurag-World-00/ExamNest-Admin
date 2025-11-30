package com.example.examnestadmin.models

data class PdfModel(
    val pdfId: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val pdfTitle: String = "",
    val pdfUrl: String = "",

    val timestamp: Long = System.currentTimeMillis(),
    val year: String = "",
    val semester: Int = 1,
)
