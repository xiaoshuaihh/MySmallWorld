package com.example.mysmallworld.ui.components


import android.Manifest
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mysmallworld.model.bitmapToFile
import com.example.mysmallworld.ui.theme.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.shouldShowRationale
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.launch
import java.io.File
import kotlin.reflect.KSuspendFunction0
import kotlin.reflect.KSuspendFunction1

@RequiresApi(Build.VERSION_CODES.P)
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun KeepDiaryMain(
    date: String,
    userName: String,
    updateUserName: (String) -> Unit,
    getDiary: KSuspendFunction1<String, Unit>,
    updateKeepingDate: (String) -> Unit,
    changeUpdateImage: (File?) -> Unit,
    keepingDate: String,
    keepingWeather: String,
    keepingMood: String,
    keepingDiary: String,
    updateKeepingDiary: (String) -> Unit,
    keepingDiaryImageUrl: String,
    updatingDiary: Boolean,
    updateImage: File?,
    updateDiary: KSuspendFunction0<Unit>,
    updateChangingWeather: (Boolean) -> Unit,
    updateChangingMood: (Boolean) -> Unit,
    keepingDayOfWeek: String,
    updateKeepingDayOfWeek: (String) -> Unit
) {

    val coroutineScope = rememberCoroutineScope()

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

    LaunchedEffect(Unit) {
        updateUserName(userName)
        updateKeepingDate(date)
        updateKeepingDayOfWeek(date)
        permissionCheck()
        getDiary(date)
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

    LaunchedEffect(imageUri) {
        imageUri?.let {
            val source = ImageDecoder.createSource(context.contentResolver, it)
            bitmap.value = ImageDecoder.decodeBitmap(source)
            if (bitmap.value != null) {
                changeUpdateImage(bitmapToFile(bitmap.value!!, context))
            }
        }
    }


    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {

        val maxHeight = this.maxHeight.value

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((maxHeight * 0.85).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                item {
                    Column(modifier = Modifier
                        .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "日期：$keepingDate $keepingDayOfWeek", fontSize = 16.sp)
                            Text(text = "天气：$keepingWeather", fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(text = "整体心情：$keepingMood", fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = DodgerBlue)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                item {
                    Text(
                        text = "日记正文",
                        color = Color.Red,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item {
                    OutlinedTextField(
                        value = keepingDiary,
                        onValueChange = { updateKeepingDiary(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((maxHeight * 0.5).dp)
                            .padding(8.dp),
                        textStyle = TextStyle(
                            color = Color.Black,
                            fontSize = 16.sp,
                            lineHeight = 22.sp
                        ),
                        placeholder = {
                            Text(text = "写点什么吧...", color = grey31)
                        },
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            backgroundColor = Color(0xFF98F5FF),
                            cursorColor = DodgerBlue,
                            focusedBorderColor = DodgerBlue,
                            unfocusedBorderColor = DodgerBlue
                        ),
                        enabled = !updatingDiary
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    if (updateImage == null) {
                        if (keepingDiaryImageUrl != "") {
                            AsyncImage(
                                model = keepingDiaryImageUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Inside
                            )
                        }
                    } else {
                        bitmap.value?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Inside
                            )
                        }
                    }
                }

            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((maxHeight * 0.15).dp),
                verticalArrangement = Arrangement.Center
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    updateDiary()
                                }
                            },
                            elevation = null,
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Purple500
                            ),
                            enabled = !updatingDiary
                        ) {
                            Text(
                                text = "保存并上传",
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = {
                                launcher.launch("image/*")
                            },
                            enabled = !updatingDiary
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                modifier = Modifier.height(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                changeUpdateImage(null)
                                imageUri = null
                                bitmap.value = null
                            },
                            enabled = !updatingDiary
                        ) {
                            Icon(
                                imageVector = Icons.Default.HideImage,
                                contentDescription = null,
                                modifier = Modifier.height(32.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = {
                                updateChangingMood(true)
                            },
                            enabled = !updatingDiary
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mood,
                                contentDescription = null,
                                modifier = Modifier.height(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                updateChangingWeather(true)
                            },
                            enabled = !updatingDiary
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudCircle,
                                contentDescription = null,
                                modifier = Modifier.height(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                }

                
            }

        }
    }

}


