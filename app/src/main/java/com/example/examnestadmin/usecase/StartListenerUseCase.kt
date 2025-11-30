package com.example.examnestadmin.usecase

import com.example.examnestadmin.repo.Repo

class StartListenerUseCase(private val repo: Repo) {

     operator fun invoke() = repo.startListener()
}