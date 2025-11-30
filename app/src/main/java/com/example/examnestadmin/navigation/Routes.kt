package com.example.examnestadmin.navigation

import kotlinx.serialization.Serializable

sealed class Routes {

    @Serializable
    data object PdfRoutes : Routes()



    @Serializable
    data object SubjectRoute : Routes()



}