package com.example.examnestadmin.usecase

import com.example.examnestadmin.repo.Repo

class GetAllSubjectsUseCase(private val repo: Repo) {


    suspend operator fun invoke() = repo.getAllSubjects()

}