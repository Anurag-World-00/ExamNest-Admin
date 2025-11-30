package com.example.examnestadmin.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.examnestadmin.common.ResultedState
import com.example.examnestadmin.models.PdfModel
import com.example.examnestadmin.models.SubjectModel
import com.example.examnestadmin.usecase.AddPdfsUseCase
import com.example.examnestadmin.usecase.AddSubjectUseCase
import com.example.examnestadmin.usecase.GetAllSubjectsUseCase
import com.example.examnestadmin.usecase.RemoveListenerUseCase
import com.example.examnestadmin.usecase.StartListenerUseCase
import com.example.examnestadmin.usecase.UploadPdfUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MyViewModel(
    private val addSubjectUseCase: AddSubjectUseCase,
    private val addPdfsUseCase: AddPdfsUseCase,
    private val getAllSubjectsUseCase: GetAllSubjectsUseCase,
    private val stratListenerUseCase: StartListenerUseCase,
    private val removeListenerUseCase: RemoveListenerUseCase,
    private val uploadPdfUseCase: UploadPdfUseCase,
) : ViewModel() {

    private val _genericState = MutableStateFlow(GenericDc())
    val genericState = _genericState.asStateFlow()

    private val _getAllSubjectsState = MutableStateFlow(GetAllSubjectsDc())
    val getAllSubjectsState = _getAllSubjectsState.asStateFlow()

    private val _pdfUploadState = MutableStateFlow<ResultedState<String>>(ResultedState.Loading)
    val pdfUploadState = _pdfUploadState.asStateFlow()


    init {
        stratListenerUseCase.invoke()
        getAllSubjects()
    }


    fun uploadPdfToSupabase(pdfBytes: ByteArray, fileName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            uploadPdfUseCase(pdfBytes, fileName).collectLatest {
                _pdfUploadState.value = it
            }
        }
    }

    fun addSubjects(subjectModel: SubjectModel) {
        viewModelScope.launch(Dispatchers.IO) {
            addSubjectUseCase.invoke(subjectModel).collectLatest {
                when (it) {
                    is ResultedState.Error -> {
                        _genericState.value = _genericState.value.copy(
                            error = it.error.toString(), loading = false
                        )
                    }

                    ResultedState.Loading -> {
                        _genericState.value = _genericState.value.copy(
                            loading = true
                        )
                    }

                    is ResultedState.Success -> {
                        _genericState.value = _genericState.value.copy(
                            data = it.data.toString(), loading = false
                        )
                    }
                }
            }
        }
    }

    fun addPdfs(pdfModel: PdfModel) {
        viewModelScope.launch(Dispatchers.IO) {
            addPdfsUseCase.invoke(pdfModel).collectLatest {
                when (it) {
                    is ResultedState.Error -> {
                        _genericState.value = _genericState.value.copy(
                            error = it.error.toString(), loading = false
                        )
                    }

                    ResultedState.Loading -> {
                        _genericState.value = _genericState.value.copy(
                            loading = true
                        )
                    }

                    is ResultedState.Success -> {
                        _genericState.value = _genericState.value.copy(
                            data = it.data.toString(), loading = false
                        )
                    }
                }
            }
        }
    }

    fun getAllSubjects() {

        viewModelScope.launch(Dispatchers.IO) {

            getAllSubjectsUseCase.invoke().collectLatest {
                when (it) {
                    is ResultedState.Error -> {
                        _getAllSubjectsState.value =
                            _getAllSubjectsState.value.copy(error = it.error, loading = false)
                    }

                    ResultedState.Loading -> {
                        _getAllSubjectsState.value = _getAllSubjectsState.value.copy(loading = true)
                    }

                    is ResultedState.Success -> {
                        _getAllSubjectsState.value =
                            _getAllSubjectsState.value.copy(data = it.data, loading = false)
                    }
                }
            }


        }




    }


    override fun onCleared() {
        super.onCleared()
        removeListenerUseCase.invoke()
    }

    fun getSubjectBySubjectName(name: String): SubjectModel? {

        return _getAllSubjectsState.value.data.find { it.subjectName == name }
    }

}

data class GenericDc(
    val data: String = "",
    val error: String = "",
    val loading: Boolean = false
)

data class GetAllSubjectsDc(
    val data: List<SubjectModel> = emptyList(),
    val error: String = "",
    val loading: Boolean = false
)