package ba.untz.attendance1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage

@Composable
fun StudentsRoute(modifier: Modifier = Modifier) {
    val vm: StudentsViewModel = viewModel { StudentsViewModel() }
    val state by vm.uiState.collectAsStateWithLifecycle()
    StudentsScreen(state = state, onRetry = { vm.load() }, modifier = modifier)
}

@Composable
fun StudentsScreen(
    state: StudentsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        is StudentsUiState.Loading -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is StudentsUiState.Error -> Column(
            modifier = modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(state.message, style = MaterialTheme.typography.bodyLarge)
            Button(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) {
                Text("Retry")
            }
        }

        is StudentsUiState.Success -> LazyColumn(
            modifier = modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Students", style = MaterialTheme.typography.titleLarge)
            }
            items(state.students, key = { it.id }) { student ->
                StudentRow(student)
            }
        }
    }
}

@Composable
fun StudentRow(student: ApiStudent, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = student.photoUrl,
            contentDescription = student.name,
            placeholder = ColorPainter(Color.LightGray),
            error = ColorPainter(Color.Red.copy(alpha = 0.3f)),
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.medium)
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(student.name, style = MaterialTheme.typography.titleMedium)
            Text(student.index, style = MaterialTheme.typography.bodyMedium)
        }
    }
}