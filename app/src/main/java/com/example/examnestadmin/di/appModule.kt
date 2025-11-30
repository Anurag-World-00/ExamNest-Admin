package com.example.examnestadmin.di

import com.example.examnestadmin.repo.Repo
import com.example.examnestadmin.repoImpl.RepoImpl
import com.example.examnestadmin.usecase.AddPdfsUseCase
import com.example.examnestadmin.usecase.AddSubjectUseCase
import com.example.examnestadmin.usecase.GetAllSubjectsUseCase
import com.example.examnestadmin.usecase.RemoveListenerUseCase
import com.example.examnestadmin.usecase.StartListenerUseCase
import com.example.examnestadmin.usecase.UploadPdfUseCase
import com.example.examnestadmin.viewModel.MyViewModel
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {


    single<FirebaseFirestore> { FirebaseFirestore.getInstance() }

    single<Repo> { RepoImpl(firestore = get<FirebaseFirestore>()) }

    factory<AddSubjectUseCase> { AddSubjectUseCase(get<Repo>()) }
    factory<AddPdfsUseCase> { AddPdfsUseCase(get<Repo>()) }
    factory<GetAllSubjectsUseCase> { GetAllSubjectsUseCase(get<Repo>()) }
    factory<RemoveListenerUseCase> { RemoveListenerUseCase(get<Repo>()) }
    factory<StartListenerUseCase> { StartListenerUseCase(get<Repo>()) }
    factory<UploadPdfUseCase> { UploadPdfUseCase(get<Repo>()) }
    viewModel {
        MyViewModel(
            addSubjectUseCase = get(),
            addPdfsUseCase = get(),
            getAllSubjectsUseCase = get(),
            stratListenerUseCase = get(),
            removeListenerUseCase = get(),
            uploadPdfUseCase = get()
        )
    }


}