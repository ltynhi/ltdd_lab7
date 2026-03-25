package com.example.crud

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crud.ui.theme.CrudTheme
import com.example.crud.ui.theme.greenColor
import com.google.firebase.firestore.FirebaseFirestore

class CourseDetailsActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CrudTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "Danh sách khóa học",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = greenColor)
                            )
                        }
                    ) { innerPadding ->
                        CourseListUI(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}

@Composable
fun CourseListUI(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val courseList = remember { mutableStateListOf<Course>() }
    val isLoading = remember { mutableStateOf(true) }

    // Load data from Firestore
    LaunchedEffect(Unit) {
        val db = FirebaseFirestore.getInstance()
        db.collection("Courses")
            .get()
            .addOnSuccessListener { result ->
                courseList.clear()
                for (document in result) {
                    val course = document.toObject(Course::class.java)
                    course.coursID = document.id
                    courseList.add(course)
                }
                isLoading.value = false
            }
            .addOnFailureListener {
                Toast.makeText(context, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show()
                isLoading.value = false
            }
    }

    if (isLoading.value) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = greenColor)
        }
    } else if (courseList.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Không có khóa học nào", fontSize = 16.sp)
        }
    } else {
        LazyColumn(modifier = modifier.fillMaxSize().padding(8.dp)) {
            items(courseList) { course ->
                CourseItem(course = course) {
                    val intent = Intent(context, UpdateCourse::class.java).apply {
                        putExtra("courseID", course.coursID)
                        putExtra("courseName", course.courseName)
                        putExtra("courseDuration", course.courseDuration)
                        putExtra("courseDescription", course.courseDescription)
                    }
                    context.startActivity(intent)
                }
            }
        }
    }
}

@Composable
fun CourseItem(course: Course, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = course.courseName ?: "",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = greenColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = course.courseDuration ?: "", fontSize = 14.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = course.courseDescription ?: "", fontSize = 14.sp)
        }
    }
}
