package com.example.examnestadmin.usecase

import com.example.examnestadmin.models.SubjectModel
import com.example.examnestadmin.repo.Repo

class AddSubjectUseCase(private val repo: Repo) {

    suspend operator fun invoke(subjectModel: SubjectModel) =
        repo.addSubjects(subjectModel = subjectModel)
}