package com.govindaala.obsstudio

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { OBSApp() } }
}

private val tabs = listOf("Studio", "Scenes", "Sources", "Browser", "Audio", "Record", "Live", "Settings")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OBSApp() {
    val context = LocalContext.current
    var selected by remember { mutableIntStateOf(0) }
    var recording by remember { mutableStateOf(false) }
    var url by remember { mutableStateOf("https://example.com") }
    var browserUrl by remember { mutableStateOf("https://example.com") }
    var sceneNames by remember { mutableStateOf(listOf("Scene 1")) }
    var master by remember { mutableFloatStateOf(1f) }
    val captureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val service = Intent(context, ScreenRecordService::class.java).apply {
                putExtra(ScreenRecordService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenRecordService.EXTRA_DATA, result.data)
            }
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(service) else context.startService(service)
            recording = true
        }
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF9B87FF))) {
        Scaffold(
            topBar = { TopAppBar(title = { Column { Text("OBS Studio", fontWeight = FontWeight.Bold); Text("Android production studio", style = MaterialTheme.typography.labelSmall) } }, actions = { Text(if (recording) "● REC" else "READY", color = if (recording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 16.dp)) }) },
            bottomBar = {
                NavigationBar {
                    val nav = listOf(0 to Icons.Default.Videocam, 1 to Icons.Default.Layers, 2 to Icons.Default.AddBox, 3 to Icons.Default.Language, 4 to Icons.Default.Mic, 5 to Icons.Default.FiberManualRecord, 6 to Icons.Default.Podcasts, 7 to Icons.Default.Settings)
                    nav.forEach { (index, icon) -> NavigationBarItem(selected = selected == index, onClick = { selected = index }, icon = { Icon(icon, null) }, label = { Text(tabs[index], maxLines = 1) }) }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                when (selected) {
                    0 -> StudioScreen(recording, { selected = 5 }, sceneNames.size)
                    1 -> {
                        SectionTitle("Scenes")
                        Button(onClick = { sceneNames = sceneNames + "Scene ${sceneNames.size + 1}" }) { Icon(Icons.Default.Add, null); Text(" Add scene") }
                        LazyColumn { items(sceneNames) { name -> ListItem(headlineContent = { Text(name) }, leadingContent = { Icon(Icons.Default.Layers, null) }) } }
                    }
                    2 -> {
                        SectionTitle("Sources")
                        Text("Native source controls are being built in stages.")
                        listOf("Screen capture", "Camera", "Image / Video", "Text", "Color").forEach { name -> ListItem(headlineContent = { Text(name) }, leadingContent = { Icon(Icons.Default.AddBox, null) }) }
                        Spacer(Modifier.height(12.dp))
                        CameraSourcePreview()
                    }
                    3 -> {
                        SectionTitle("Browser")
                        OutlinedTextField(
                            value = url,
                            onValueChange = { url = it },
                            label = { Text("Website URL") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                browserUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Go") }
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    webViewClient = WebViewClient()
                                    settings.javaScriptEnabled = true
                                    loadUrl(browserUrl)
                                }
                            },
                            update = { view ->
                                if (view.tag != browserUrl) {
                                    view.tag = browserUrl
                                    view.loadUrl(browserUrl)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    4 -> {
                        SectionTitle("Audio Mixer")
                        Text("Master volume")
                        Slider(value = master, onValueChange = { master = it })
                        Text("${(master * 100).toInt()}%")
                        Text("Audio input mixing and per-source meters are not connected yet.", style = MaterialTheme.typography.bodySmall)
                    }
                    5 -> {
                        SectionTitle("Recording")
                        Text("Screen recording saves an MP4 in Movies/OBS Studio.")
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            val manager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                            captureLauncher.launch(manager.createScreenCaptureIntent())
                        }, enabled = !recording, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.FiberManualRecord, null); Text(" Start screen recording") }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { context.startService(Intent(context, ScreenRecordService::class.java).setAction(ScreenRecordService.ACTION_STOP)); recording = false }, enabled = recording, modifier = Modifier.fillMaxWidth()) { Text("Stop recording") }
                        if (recording) Text("Recording active. Android shows its screen-capture indicator.", color = MaterialTheme.colorScheme.primary)
                    }
                    6 -> {
                        SectionTitle("Live destinations")
                        Text("Direct multi-platform RTMP streaming is not connected yet.")
                        listOf("Facebook", "YouTube", "Instagram", "X / Twitter").forEach { name -> ListItem(headlineContent = { Text(name) }, supportingContent = { Text("Integration pending") }, leadingContent = { Icon(Icons.Default.Podcasts, null) }) }
                    }
                    else -> {
                        SectionTitle("Settings")
                        ListItem(headlineContent = { Text("Output") }, supportingContent = { Text("MP4 · H.264 · screen capture profile") })
                        ListItem(headlineContent = { Text("App version") }, supportingContent = { Text("0.1.0 · Android native prototype") })
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioScreen(recording: Boolean, onRecord: () -> Unit, scenes: Int) {
    SectionTitle("Studio")
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text("Preview", style = MaterialTheme.typography.titleMedium)
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f), contentAlignment = Alignment.Center) { Text("OBS Studio\nPreview canvas", style = MaterialTheme.typography.titleLarge) }
            Text(if (recording) "Recording in progress" else "No active output", color = MaterialTheme.colorScheme.primary)
        }
    }
    Spacer(Modifier.height(12.dp))
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp)) { Text("Scenes", style = MaterialTheme.typography.labelMedium); Text(scenes.toString(), style = MaterialTheme.typography.headlineMedium) } }
    Spacer(Modifier.height(12.dp))
    Button(onClick = onRecord, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.FiberManualRecord, null); Text(" Recording controls") }
    Text("First native milestone: Android app shell and MP4 screen recording. Scene compositing, camera/audio mixing and multi-platform live output are later stages.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 14.dp))
}

@Composable private fun SectionTitle(value: String) { Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp)) }

@Composable
private fun CameraSourcePreview() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    SectionTitle("Camera preview")
    if (!granted) {
        Text("Camera permission is required to show a live camera preview.")
        Button(onClick = { permissionLauncher.launch(android.Manifest.permission.CAMERA) }) { Text("Allow camera") }
    } else {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).also { previewView ->
                    previewView.scaleType = PreviewView.ScaleType.FILL_CENTER
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        try {
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview)
                        } catch (_: Exception) { }
                    }, ContextCompat.getMainExecutor(ctx))
                }
            },
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        )
    }
}