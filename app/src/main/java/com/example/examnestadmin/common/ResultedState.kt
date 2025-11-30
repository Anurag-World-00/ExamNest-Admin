package com.example.examnestadmin.common

sealed class ResultedState<out T> {

    data class Success<T>(val data : T) : ResultedState<T>()
    data class Error(val error : String) : ResultedState<Nothing>()
    data object  Loading : ResultedState<Nothing>()

}