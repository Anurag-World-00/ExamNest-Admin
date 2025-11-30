package com.example.examnestadmin.screens

import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.examnestadmin.models.SubjectModel
import com.example.examnestadmin.viewModel.MyViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun SubjectScreen(viewModel: MyViewModel = koinViewModel()) {

    val context = LocalContext.current
    val windowSizeClass = calculateWindowSizeClass(context as Activity)
    val isCompact = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact

    var subjectName by remember { mutableStateOf("") }
    var subjectCode by remember { mutableStateOf("") }
    var semesterName by remember { mutableStateOf("") }

    var subjectNameError by remember { mutableStateOf(false) }
    var subjectCodeError by remember { mutableStateOf(false) }
    var semesterError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Add Subject",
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

            AppTextField(
                value = subjectName,
                onValueChange = {
                    subjectName = it
                    subjectNameError = false
                },
                label = "Subject Name",
                isCompact = isCompact,
                isError = subjectNameError,
                errorText = "Subject name cannot be empty",
                leadingIcon = Icons.Default.Info
            )

            AppTextField(
                value = subjectCode,
                onValueChange = {
                    subjectCode = it
                    subjectCodeError = false
                },
                label = "Subject Code",
                isCompact = isCompact,
                isError = subjectCodeError,
                errorText = "Subject code cannot be empty",
                leadingIcon = Icons.Default.Info
            )

            AppTextField(
                value = semesterName,
                onValueChange = {
                    semesterName = it
                    semesterError = false
                },
                label = "Semester (1-8)",
                isCompact = isCompact,
                isError = semesterError,
                errorText = "Enter a valid semester number",
                leadingIcon = Icons.Default.Info
            )

            Spacer(Modifier.height(if (isCompact) 16.dp else 22.dp))

            SubmitButton(
                text = "Submit",
                isCompact = isCompact
            ) {
                val isValid = validateInputs(
                    subjectName,
                    subjectCode,
                    semesterName,
                    onNameError = { subjectNameError = true },
                    onCodeError = { subjectCodeError = true },
                    onSemesterError = { semesterError = true }
                )

                if (isValid) {
                    viewModel.addSubjects(
                        SubjectModel(
                            subjectName = subjectName,
                            subjectCode = subjectCode,
                            semester = semesterName.toInt()
                        )
                    )

                    subjectName = ""
                    subjectCode = ""
                    semesterName = ""
                }
            }
        }
    }
}

private fun validateInputs(
    name: String,
    code: String,
    sem: String,
    onNameError: () -> Unit,
    onCodeError: () -> Unit,
    onSemesterError: () -> Unit
): Boolean {

    var valid = true

    if (name.isBlank()) {
        onNameError()
        valid = false
    }

    if (code.isBlank()) {
        onCodeError()
        valid = false
    }

    if (sem.isBlank() || sem.toIntOrNull() == null || sem.toInt() !in 1..8) {
        onSemesterError()
        valid = false
    }

    return valid
}

@Composable
fun SubmitButton(
    text: String,
    isCompact: Boolean,
    onClick: () -> Unit
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    Button(
        onClick = onClick,
        modifier = Modifier
            .width(screenWidth * 0.7f)
            .height(if (isCompact) 80.dp else 100.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text,
            fontSize = if (isCompact) 18.sp else 20.sp,
            color = Color.Black
        )
    }
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    isCompact: Boolean,
    isError: Boolean = false,
    errorText: String? = null,
    readOnly: Boolean = false,
    enable: Boolean = true

) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,

        label = {
            Text(
                label,
                fontSize = if (isCompact) 16.sp else 18.sp,
                color = Color.Gray
            )
        },
        enabled = enable,
        readOnly = readOnly,

        singleLine = true,
        leadingIcon = { Icon(leadingIcon, null, tint = Color.Black) },
        modifier = Modifier.clickable{ }
            .fillMaxWidth()
            .height(if (isCompact) 80.dp else 100.dp) .pointerInput(Unit) {},
        shape = RoundedCornerShape(20.dp),
        supportingText = {
            if (isError && errorText != null) {
                Text(errorText, color = Color.Red, fontSize = 12.sp)
            }
        },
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
        )
    )
}


