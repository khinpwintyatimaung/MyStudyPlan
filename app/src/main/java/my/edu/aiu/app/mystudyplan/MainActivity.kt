package my.edu.aiu.app.mystudyplan

import my.edu.aiu.app.mystudyplan.ui.theme.MyStudyPlanTheme
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyStudyPlanTheme {
                val context = LocalContext.current
                CourseScreen(context)
            }
        }
    }
}

// ---------- Top-level screen: form + list, combined ----------
@Composable
fun CourseScreen(context: Context) {

    val dbHandler: DBHandler = remember { DBHandler(context) }

    // bumping this triggers the LaunchedEffect below to re-query the DB,
    // which is how the list "refreshes" after an insert or delete.
    var refreshTrigger by remember { mutableIntStateOf(0) }

    // holds whatever is currently in the database; recomposition of the
    // LazyColumn happens automatically whenever this list changes.
    var courseList by remember { mutableStateOf(listOf<Course>()) }

    LaunchedEffect(refreshTrigger) {
        courseList = dbHandler.getAllCourses()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(all = 20.dp),
    ) {
        AddDataToDatabase(
            context = context,
            //dbHandler = dbHandler,
            //onCourseAdded = { refreshTrigger++ }
        )

        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Saved Courses",
            color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))

        // ---------- NEW: the actual list view ----------
        CourseListView(
            courses = courseList,
            onDelete = { id ->
                dbHandler.deleteCourse(id)
                refreshTrigger++
            }
        )
    }
}

@Composable
fun AddDataToDatabase(
    context: Context,
) {
    val courseName = remember { mutableStateOf(TextFieldValue()) }
    val courseDuration = remember { mutableStateOf(TextFieldValue()) }
    val courseTracks = remember { mutableStateOf(TextFieldValue()) }
    val courseDescription = remember { mutableStateOf(TextFieldValue()) }

    // column for displaying text fields
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(all = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // initialize database handler
        val dbHandler = DBHandler(context)
        Text(
            text = "SQLite Database in Android",
            color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        // text field for course name
        TextField(
            value = courseName.value,
            onValueChange = { courseName.value = it },
            placeholder = { Text(text = "Enter your course name") },
            modifier = Modifier
                .fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(20.dp))

        // text field for course duration
        TextField(
            value = courseDuration.value,
            onValueChange = { courseDuration.value = it },
            placeholder = { Text(text = "Enter your course duration") },
            modifier = Modifier
                .fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(20.dp))

        // text field for course tracks
        TextField(
            value = courseTracks.value,
            onValueChange = { courseTracks.value = it },
            placeholder = { Text(text = "Enter your course tracks") },
            modifier = Modifier
                .fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(20.dp))

        // text field for course description
        TextField(
            value = courseDescription.value,
            onValueChange = { courseDescription.value = it },
            placeholder = { Text(text = "Enter your course description") },
            modifier = Modifier
                .fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(15.dp))

        // button to add a new course
        Button(onClick = {
            // call function to add new course
            dbHandler.addNewCourse(
                courseName.value.text,
                courseDuration.value.text,
                courseDescription.value.text,
                courseTracks.value.text
            )
            Toast.makeText(context, "Course Added to Database", Toast.LENGTH_SHORT).show()
        }) {
            Text(text = "Add Course to Database", color = Color.White)
        }
    }
}

// ---------- NEW: the list view itself ----------
// Renders every saved course as a card in a scrollable LazyColumn,
// with a delete icon on each row.
@Composable
fun CourseListView(
    courses: List<Course>,
    onDelete: (Int) -> Unit
) {
    if (courses.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No courses saved yet.",
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth()
    ) {
        items(courses, key = { it.id }) { course ->
            CourseRow(course = course, onDelete = { onDelete(course.id) })
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun CourseRow(course: Course, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = course.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Duration: ${course.duration}", fontSize = 13.sp, color = Color.DarkGray)
                Text(text = "Tracks: ${course.tracks}", fontSize = 13.sp, color = Color.DarkGray)
                Text(text = course.description, fontSize = 13.sp, color = Color.Gray)
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete course",
                    tint = Color.Red
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyStudyPlanPreview() {
    MyStudyPlanTheme {
        val context = LocalContext.current
        AddDataToDatabase(
            context,
        )
    }
}