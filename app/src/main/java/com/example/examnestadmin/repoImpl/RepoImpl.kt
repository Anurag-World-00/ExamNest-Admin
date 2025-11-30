package com.example.examnestadmin.repoImpl

import com.example.examnestadmin.common.PDFS
import com.example.examnestadmin.common.ResultedState
import com.example.examnestadmin.common.SUBJECTS
import com.example.examnestadmin.common.SupabaseStorageClient
import com.example.examnestadmin.models.PdfModel
import com.example.examnestadmin.models.SubjectModel
import com.example.examnestadmin.repo.Repo
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow

class RepoImpl(
    private val firestore: FirebaseFirestore
) : Repo {


    private val _subjectState =
        MutableStateFlow<ResultedState<List<SubjectModel>>>(ResultedState.Loading)


    private var _listenerRes: ListenerRegistration? = null


    override suspend fun addSubjects(subjectModel: SubjectModel): Flow<ResultedState<String>> =
        callbackFlow {
            trySend(ResultedState.Loading)

            try {

                val docRef = firestore.collection(SUBJECTS).document()

                val docWithId = SubjectModel(
                    subjectId = docRef.id,
                    subjectCode = subjectModel.subjectCode,
                    semester = subjectModel.semester,
                    subjectName = subjectModel.subjectName

                )

                docRef.set(docWithId).addOnSuccessListener {
                    trySend(ResultedState.Success("success"))
                }.addOnFailureListener { e ->

                    trySend(ResultedState.Error(e.message.toString()))
                }


            } catch (e: Exception) {
                trySend(ResultedState.Error(e.message.toString()))
            }

            awaitClose {
                close()
            }

        }

    override suspend fun addPdf(pdfModel: PdfModel): Flow<ResultedState<String>> = callbackFlow {
        trySend(ResultedState.Loading)

        try {

            val docRef = firestore.collection(PDFS).document()

            val docWithId = PdfModel(
                pdfId = docRef.id,
                subjectId = pdfModel.subjectId,
                subjectName = pdfModel.subjectName,
                pdfTitle = pdfModel.pdfTitle,
                pdfUrl = pdfModel.pdfUrl,
                year = pdfModel.year,
                semester = pdfModel.semester

            )

            docRef.set(docWithId).addOnSuccessListener {
                trySend(ResultedState.Success("success"))
            }.addOnFailureListener { e ->

                trySend(ResultedState.Error(e.message.toString()))
            }


        } catch (e: Exception) {
            trySend(ResultedState.Error(e.message.toString()))
        }

        awaitClose {
            close()
        }
    }


    override fun getAllSubjects(): Flow<ResultedState<List<SubjectModel>>> =
        _subjectState.asStateFlow()

    override fun startListener() {

        if (_listenerRes != null) return

        _listenerRes = firestore.collection(SUBJECTS).addSnapshotListener { value, error ->

            if (error != null) {
                _subjectState.value = ResultedState.Error(error.localizedMessage.toString())
                return@addSnapshotListener
            }

            val data = value?.documents?.mapNotNull {
                it.toObject(SubjectModel::class.java)
            } ?: emptyList()

            _subjectState.value = ResultedState.Success(data)

        }


    }

    override fun removeListener() {
        _listenerRes?.remove()
        _listenerRes = null
    }

    override suspend fun uploadPdfToSupabase(
        pdfBytes: ByteArray,
        fileName: String
    ): Flow<ResultedState<String>> = callbackFlow {
        trySend(ResultedState.Loading)

        try {
            val storage = SupabaseStorageClient.client.storage
            val bucket = storage["Bucket1"]

            // Upload PDF
            bucket.upload(
                path = "pdf_files/$fileName",
                data = pdfBytes
            ) {
                upsert = true
            }

            // Generate public URL
            val publicUrl = bucket.publicUrl("pdf_files/$fileName")

            trySend(ResultedState.Success(publicUrl))

        } catch (e: Exception) {
            trySend(ResultedState.Error(e.message ?: "PDF upload failed"))
        }

        awaitClose { close() }
    }


}