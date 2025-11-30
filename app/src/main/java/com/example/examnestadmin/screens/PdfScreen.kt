package com.example.examnestadmin.screens

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.examnestadmin.common.ResultedState
import com.example.examnestadmin.models.PdfModel
import com.example.examnestadmin.screens.helpers.ErrorScreen
import com.example.examnestadmin.screens.helpers.ProgressScreen
import com.example.examnestadmin.viewModel.MyViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PdfScreen(viewModel: MyViewModel = koinViewModel()) {

    val state by viewModel.getAllSubjectsState.collectAsState()
    val uploadPdfState by viewModel.pdfUploadState.collectAsState()
    val context = LocalContext.current
    val windowSizeClass = calculateWindowSizeClass(context as Activity)
    val isCompact = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact


    var subjectName by rememberSaveable { mutableStateOf("") }
    var pdfUrl by rememberSaveable { mutableStateOf("") }
    var pdfTitle by rememberSaveable { mutableStateOf("") }
    var year by rememberSaveable { mutableStateOf("") }

    var subjectId by rememberSaveable { mutableStateOf("") }
    var semester by rememberSaveable { mutableStateOf(0) }

    var expanded by rememberSaveable { mutableStateOf(false) }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            // Convert to bytes
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()

            if (bytes != null) {
                // Generate filename
                val fileName = "pdf_${System.currentTimeMillis()}.pdf"

                // Upload to Supabase
                viewModel.uploadPdfToSupabase(bytes, fileName)
            }
        }
    }

    when (uploadPdfState) {
        is ResultedState.Success -> {
            pdfUrl = (uploadPdfState as ResultedState.Success<String>).data
        }

        is ResultedState.Error -> {

            ErrorScreen(errorMessage = (uploadPdfState as ResultedState.Error).error , onClick = {})
        }

        ResultedState.Loading -> {
            ProgressScreen()
        }
    }





    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Add Pdfs",
                        color = Color.Black,
                        fontSize = if (isCompact) 20.sp else 24.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFF7F2EE)
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ---------------------- SUBJECT DROPDOWN ----------------------
            Box(
                modifier = Modifier
                    .background(Color.White)
                    .fillMaxWidth()
                    .clickable { expanded = true },
                contentAlignment = Alignment.Center
            ) {

                OutlinedTextField(
                    value = subjectName,
                    onValueChange = {},
                    enabled = false,
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isCompact) 80.dp else 100.dp),
                    shape = RoundedCornerShape(20.dp),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = if (isCompact) 18.sp else 20.sp,
                        color = Color.Black
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.White,
                        focusedBorderColor = Color.Black.copy(alpha = 0.2f),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        cursorColor = Color.Black
                    ),
                    suffix = {
                        Icon(Icons.Filled.AddCircle, contentDescription = null)
                    }
                )


                when {
                    state.loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    state.error.isNotEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(state.error.toString())
                        }
                    }

                    state.data.isNotEmpty() -> {
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            state.data.forEach {
                                DropdownMenuItem(
                                    text = { Text(it.subjectName) },
                                    onClick = {
                                        subjectName = it.subjectName
                                        val data = viewModel.getSubjectBySubjectName(it.subjectName)
                                        subjectId = data?.subjectId ?: ""
                                        semester = data?.semester ?: 0
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

            }

            // ---------------------- TEXT FIELDS ----------------------
            AppTextField(
                value = pdfTitle,
                onValueChange = { pdfTitle = it },
                label = "Pdf Title",
                isCompact = isCompact,
                errorText = "Pdf title cannot be empty",
                leadingIcon = Icons.Default.Info
            )



            Box(
                modifier = Modifier
                    .background(Color.White)
                    .fillMaxWidth()
                    .clickable {
                        pdfPicker.launch("application/pdf")
                        Toast.makeText(context, "Clicked", Toast.LENGTH_SHORT).show()

                    },
                contentAlignment = Alignment.Center
            ) {

                OutlinedTextField(
                    value = pdfUrl,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isCompact) 80.dp else 100.dp),
                    shape = RoundedCornerShape(20.dp),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = if (isCompact) 18.sp else 20.sp,
                        color = Color.Black
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.White,
                        focusedBorderColor = Color.Black.copy(alpha = 0.2f),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        cursorColor = Color.Black
                    ),
                    suffix = {
                        Icon(Icons.Filled.AddCircle, contentDescription = null)
                    }
                )

            }




            AppTextField(
                value = year,
                onValueChange = { year = it },
                label = "Enter Year of PYQ",
                isCompact = isCompact,
                errorText = "Year cannot be empty",
                leadingIcon = Icons.Default.Info
            )

            Spacer(Modifier.height(if (isCompact) 16.dp else 22.dp))

            // ---------------------- SUBMIT BUTTON ----------------------
            SubmitButton(
                text = "Submit",
                isCompact = isCompact
            ) {


                if (!(subjectName.isEmpty() && pdfUrl.isEmpty() && pdfTitle.isEmpty() && year.isEmpty() && subjectId.isEmpty())) {
                    viewModel.addPdfs(
                        PdfModel(

                            subjectName = subjectName,
                            subjectId = subjectId,
                            semester = semester,
                            year = year,
                            pdfUrl = pdfUrl,
                            pdfTitle = pdfTitle

                        )
                    )
                }

                subjectName = ""
                subjectId = ""
                semester = 0
                year = ""
                pdfUrl = ""
                pdfTitle = ""

            }
        }
    }
}

