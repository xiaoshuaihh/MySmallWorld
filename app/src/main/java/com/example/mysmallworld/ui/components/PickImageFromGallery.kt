package com.example.mysmallworld.ui.components


import android.Manifest
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.shouldShowRationale
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun PickImageFromGallery(
    index: Int,
    modifier: Modifier = Modifier.fillMaxSize(),
    imgModifier: Modifier = Modifier
        .size(400.dp)
        .padding(20.dp),
    spacerHeight: Dp = 12.dp
) {

    val permissionState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.READ_MEDIA_IMAGES
        )
    )

    var request1 by remember {
        mutableStateOf(true)
    }
    var request2 by remember {
        mutableStateOf(true)
    }

    var text by remember {
        mutableStateOf("")
    }

    fun permissionCheck() {
        permissionState.permissions.forEach { permissionState ->
            when (permissionState.permission) {
                Manifest.permission.READ_EXTERNAL_STORAGE -> {
                    when (permissionState.status) {
                        PermissionStatus.Granted -> {
                            Log.i("====","READ_EXTERNAL_STORAGE Granted")
                            request1 = false
                        }
                        is PermissionStatus.Denied -> {
                            text = if (permissionState.status.shouldShowRationale) {
                                //已经点击获取权限，此时拒绝
                                "权限已拒绝，点击按钮再次请求权限"
                            } else {
                                //默认情况下的拒绝
                                "权限已被禁止"
                            }
                        }
                    }
                }

                Manifest.permission.READ_MEDIA_IMAGES -> {
                    when (permissionState.status) {
                        PermissionStatus.Granted -> {
                            Log.i("====","READ_MEDIA_IMAGES Granted")
                            request2 = false
                        }
                        is PermissionStatus.Denied -> {
                            text = if (permissionState.status.shouldShowRationale) {
                                //已经点击获取权限，此时拒绝
                                "权限已拒绝，点击按钮再次请求权限"
                            } else {
                                //默认情况下的拒绝
                                "权限已被禁止"
                            }
                        }
                    }
                }
            }
        }
        if (request1 || request2) {
            permissionState.launchMultiplePermissionRequest()
        }

    }

    var imageUri by remember {
        mutableStateOf<Uri?>(null)
    }
    val context = LocalContext.current
    val bitmap = remember {
        mutableStateOf<Bitmap?>(null)
    }
    
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        imageUri?.let {
            val source = ImageDecoder.createSource(context.contentResolver, it)
            bitmap.value = ImageDecoder.decodeBitmap(source)
        }

        bitmap.value?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = null,
                modifier = imgModifier
            )
        }

        Spacer(modifier = Modifier.height(spacerHeight))

        Button(onClick = {
            permissionCheck()
            if (!request1 || !request2) {
                launcher.launch("image/*")
            }
        }) {
            Text(text = "上传图片")
        }


    }

}

