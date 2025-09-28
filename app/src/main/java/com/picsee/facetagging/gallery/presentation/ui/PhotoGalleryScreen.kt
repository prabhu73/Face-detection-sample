package com.picsee.facetagging.gallery.presentation.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.picsee.facetagging.R
import com.picsee.facetagging.common.ui.LoadingGrid
import com.picsee.facetagging.common.ui.NoPhotosFoundScreen
import com.picsee.facetagging.gallery.domain.models.Face
import com.picsee.facetagging.gallery.domain.models.Photo
import com.picsee.facetagging.gallery.presentation.viewmodel.PhotoFacesUiState
import com.picsee.facetagging.gallery.presentation.viewmodel.PhotoFacesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(viewModel: PhotoFacesViewModel = hiltViewModel()) {
    // This LaunchedEffect is the key fix. It runs only once when the
    // GalleryScreen is first composed, triggering the photo scan.
    LaunchedEffect(Unit) {
        viewModel.onPermissionGranted()
    }

    val uiState by viewModel.uiState.collectAsState()

    // This is the fix for the click handler. We manage the state for the dialog here.
    var photoToTag by remember { mutableStateOf<Photo?>(null) }
    var faceToTag by remember { mutableStateOf<Face?>(null) }

    // When a face is clicked inside the dialog, we update the state to show the text input
    val onFaceClicked: (Photo, Face) -> Unit = { photo, face ->
        photoToTag = photo
        faceToTag = face
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(id = R.string.app_name),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }, colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }, containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = uiState) {
                is PhotoFacesUiState.Loading -> LoadingGrid()
                is PhotoFacesUiState.Empty -> NoPhotosFoundScreen()
                is PhotoFacesUiState.Success -> PhotoGrid(
                    photos = state.photos,
                    // Pass the click handler down to the grid.
                    onPhotoClick = onFaceClicked
                )
            }
        }
    }

    // When a face has been selected, show the tagging dialog
    if (photoToTag != null && faceToTag != null) {
        TaggingDialog(photo = photoToTag!!, face = faceToTag!!, onDismiss = {
            photoToTag = null
            faceToTag = null
        }, onTagSubmitted = { tagName ->
            viewModel.onTagSubmitted(photoToTag!!.uri, faceToTag!!.id, tagName)
            photoToTag = null
            faceToTag = null
        })
    }
}

@Composable
fun PhotoGrid(photos: List<Photo>, onPhotoClick: (Photo, Face) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(photos) { photo ->
            PhotoGridItem(
                photo = photo,
                // Pass the click handler to each item.
                onFaceClick = { face -> onPhotoClick(photo, face) })
        }
    }
}

@Composable
fun PhotoGridItem(photo: Photo, onFaceClick: (Face) -> Unit) {
    var imageSize by remember { mutableStateOf<Size?>(null) }

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.aspectRatio(1.0f).clickable {
            onFaceClick(photo.face)
        }
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            AsyncImage(
                model = photo.uri.toUri(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onSuccess = { successState ->
                    imageSize = successState.painter.intrinsicSize
                })
            Box(modifier = Modifier.fillMaxSize().align(alignment = Alignment.BottomCenter),) {
                photo.face.tagName?.let { Text(it) }
            }
        }
    }
}

@Composable
fun TaggingDialog(
    photo: Photo, face: Face, onDismiss: () -> Unit, onTagSubmitted: (String) -> Unit
) {
    var tagName by remember { mutableStateOf(face.tagName ?: "") }
    var imageSize by remember { mutableStateOf<Size?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.tag_this_face),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                BoxWithConstraints(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Gray), contentAlignment = Alignment.Center
                ) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val destWidth = constraints.maxWidth.toFloat()
                    val destHeight = constraints.maxHeight.toFloat()

                    AsyncImage(
                        model = photo.uri.toUri(),
                        contentDescription = stringResource(R.string.tagged_face),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        onSuccess = { imageSize = it.painter.intrinsicSize })

                    imageSize?.let { srcSize ->
                        val srcWidth = srcSize.width
                        val srcHeight = srcSize.height
                        val scale = maxOf(destWidth / srcWidth, destHeight / srcHeight)
                        val offsetX = (destWidth - srcWidth * scale) / 2f
                        val offsetY = (destHeight - srcHeight * scale) / 2f

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val rect = face.box
                            val transformedTopLeft = Offset(
                                x = rect.left * scale + offsetX, y = rect.top * scale + offsetY
                            )
                            val transformedSize = Size(
                                width = rect.width() * scale, height = rect.height() * scale
                            )
                            drawRect(
                                color = primaryColor,
                                topLeft = transformedTopLeft,
                                size = transformedSize,
                                style = Stroke(width = 8f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = tagName,
                    onValueChange = { tagName = it },
                    label = { Text(stringResource(R.string.enter_name)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { onTagSubmitted(tagName) },
                    enabled = tagName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = stringResource(R.string.save_tag))
                }
            }
        }
    }
}