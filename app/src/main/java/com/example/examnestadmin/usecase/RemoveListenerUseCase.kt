package com.example.examnestadmin.usecase

import com.example.examnestadmin.repo.Repo

class RemoveListenerUseCase (private val repo: Repo) {

     operator fun invoke() = repo.removeListener()
}