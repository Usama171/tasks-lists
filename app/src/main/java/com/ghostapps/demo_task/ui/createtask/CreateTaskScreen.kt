package com.ghostapps.demo_task.ui.createtask

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.ghostapps.demo_task.R
import com.ghostapps.demo_task.domain.utils.Resource
import com.ghostapps.demo_task.utils.Constants
import com.ghostapps.demo_task.utils.ErrorMessage
import com.ghostapps.demo_task.utils.LoadingIndicator
import com.google.android.gms.location.LocationServices
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    navController: NavController,
    viewModel: CreateTaskViewModel = hiltViewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val imageUri by viewModel.imageUri.collectAsState()
    val latitude by viewModel.latitude.collectAsState()
    val longitude by viewModel.longitude.collectAsState()
    val createTaskState by viewModel.createTaskState.collectAsState()
    val context = LocalContext.current
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    var showRationaleDialog by remember { mutableStateOf<String?>(null) }

    // Handle navigation on success
    LaunchedEffect(createTaskState) {
        when (createTaskState) {
            is Resource.Success -> {
                navController.popBackStack()
            }
            else -> {}
        }
    }

    val file = context.createImageFile()
    val uri = FileProvider.getUriForFile(
        context,
        Constants.FILE_PROVIDER_AUTHORITY,
        file
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = {
            if (it) {
                viewModel.onImageUriChange(uri)
            }
        }
    )

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {
            if (it) {
                cameraLauncher.launch(uri)
            }
        }
    )

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            if (permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) ||
                permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false)
            ) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                        viewModel.onLocationChange(location?.latitude, location?.longitude)
                    }
                }
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.create_task_create_task)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title Field
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.create_task_title)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Description Field
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.create_task_description)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )

                // Camera Button
                OutlinedButton(
                    onClick = {
                        when {
                            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                                cameraLauncher.launch(uri)
                            }
                            ActivityCompat.shouldShowRequestPermissionRationale(context as Activity, Manifest.permission.CAMERA) -> {
                                showRationaleDialog = Manifest.permission.CAMERA
                            }
                            else -> {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                     Icon((painterResource(id=R.drawable.camera_lens)), contentDescription = "")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.create_task_take_picture))
                }

                // Image Preview
                imageUri?.let {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(model = it),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                // Location Button
                OutlinedButton(
                    onClick = {
                        val permissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        when {
                            permissions.any { perm -> ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED } -> {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                                    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                                        viewModel.onLocationChange(location?.latitude, location?.longitude)
                                    }
                                }
                            }
                            permissions.any { perm -> ActivityCompat.shouldShowRequestPermissionRationale(context as Activity, perm) } -> {
                                showRationaleDialog = Manifest.permission.ACCESS_FINE_LOCATION
                            }
                            else -> {
                                locationPermissionLauncher.launch(permissions)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.create_task_get_location))
                }

                // Location Display
                if (latitude != null && longitude != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.create_task_lat_lon, latitude.toString(), longitude.toString()),
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Create Task Button
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            viewModel.createTask(title, description)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = title.isNotBlank() && createTaskState !is Resource.Loading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (createTaskState is Resource.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            stringResource(R.string.create_task_create_task),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Loading Overlay
            if (createTaskState is Resource.Loading) {
                LoadingIndicator()
            }

            // Error Display
            val errorState = createTaskState
            if (errorState is Resource.Error) {
                ErrorMessage(
                    message = errorState.message ?: stringResource(R.string.error_unexpected),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    // Permission Rationale Dialog
    if (showRationaleDialog != null) {
        PermissionRationaleDialog(
            permission = showRationaleDialog!!,
            onDismiss = { showRationaleDialog = null },
            onConfirm = {
                showRationaleDialog = null
                if (it == Manifest.permission.CAMERA) {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                } else {
                    locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                }
            }
        )
    }
}

@Composable
fun PermissionRationaleDialog(
    permission: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val permissionText = when (permission) {
        Manifest.permission.CAMERA -> stringResource(R.string.camera_permission_rationale)
        Manifest.permission.ACCESS_FINE_LOCATION -> stringResource(R.string.location_permission_rationale)
        else -> stringResource(R.string.generic_permission_rationale)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.permission_required))
        },
        text = {
            Text(text = permissionText)
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(permission) }
            ) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

fun Context.createImageFile(): File {
    val timeStamp = System.currentTimeMillis()
    val imageFileName = "JPEG_" + timeStamp + "_"
    val image = File.createTempFile(
        imageFileName, /* prefix */
        ".jpg", /* suffix */
        externalCacheDir      /* directory */
    )
    return image
}
