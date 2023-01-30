package com.example.mysmallworld.ui.screens


import android.Manifest
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.mysmallworld.R
import com.example.mysmallworld.compositionLocal.LocalUserViewModel
import com.example.mysmallworld.model.bitmapToFile
import com.example.mysmallworld.ui.components.MineMain
import com.example.mysmallworld.ui.theme.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.shouldShowRationale
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.launch
import java.io.File
import kotlin.reflect.KSuspendFunction1

@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun MineScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToMineSetting: () -> Unit,
    onNavigateToMineGobangHistory: () -> Unit,
    onNavigateToDiaryBook: () -> Unit
) {

    val userViewModel = LocalUserViewModel.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            MineTopAppBar()
            MineMain(
                userName = userViewModel.userInfo?.userName ?:"",
                logged = userViewModel.logged,
                onNavigateToLogin = onNavigateToLogin,
                onNavigateToMineSetting = onNavigateToMineSetting,
                onNavigateToMineGobangHistory = onNavigateToMineGobangHistory,
                switchShowUserDialog = userViewModel::switchShowUserDialog,
                headImageUrl = userViewModel.userHeadImage,
                updateHeadImage = userViewModel::updateUserHeadImage,
                getHeadImage = userViewModel::getHeadImage,
                headImageMarginColor = userViewModel.headImageMarginColor,
                getHeadImageMarginColor = userViewModel::getHeadImageMarginColor,
                onNavigateToDiaryBook = onNavigateToDiaryBook
            )
        }

        MineScreenDiaLog(
            show = userViewModel.showUserDialog,
            switch = userViewModel::switchShowUserDialog,
            oldHeadUrl = userViewModel.userHeadImage,
            updating = userViewModel.updatingHeadImage,
            updateChangeHeadImageFile = userViewModel::updateChangeHeadImageFile,
            updateHeadImage = userViewModel::updateHeadImage
        )
    }

}

@Composable
fun MineTopAppBar() {

    val systemUiController = rememberSystemUiController()

    LaunchedEffect(key1 = Unit) {
        systemUiController.setStatusBarColor(Color.Transparent)
    }

    Column(
        modifier = Modifier
            .background(PaleVioletRed)
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "我的",
                color = Color.White,
                fontSize = 18.sp
            )
        }
    }

}

@RequiresApi(Build.VERSION_CODES.P)
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MineScreenDiaLog(
    show: Boolean,
    switch: () -> Unit,
    oldHeadUrl: String,
    updating: Boolean,
    updateChangeHeadImageFile: (File?) -> Unit,
    updateHeadImage: KSuspendFunction1<() -> Unit, Unit>
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val screenHeight = LocalConfiguration.current.screenHeightDp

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

    LaunchedEffect(show) {
        if (show) {
            permissionCheck()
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

    LaunchedEffect(imageUri) {
        imageUri?.let {
            val source = ImageDecoder.createSource(context.contentResolver, it)
            bitmap.value = ImageDecoder.decodeBitmap(source)
            if (bitmap.value != null) {
                updateChangeHeadImageFile(bitmapToFile(bitmap.value!!, context))
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (show) {
            Dialog(onDismissRequest = switch) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .height((screenHeight / 3).dp)
                        .width((screenWidth * 0.75).dp)
                        .background(Color(0xFFF5F5F5))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        IconButton(onClick = switch) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(24.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "更换头像",
                                color = Color.Black,
                                fontSize = 22.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            if (oldHeadUrl == "") {
                                Image(
                                    painter = painterResource(id = R.drawable.default_head_image),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 1.5.dp,
                                            color = grey21,
                                            shape = CircleShape
                                        )
                                )
                            } else {
                                AsyncImage(
                                    model = oldHeadUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 1.5.dp,
                                            color = grey21,
                                            shape = CircleShape
                                        )
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .height((screenHeight / 6).dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Button(
                                    onClick = {
                                        permissionCheck()
                                        if (!request1 || !request2) {
                                            launcher.launch("image/*")
                                        }
                                    },
                                    elevation = null,
                                    colors = ButtonDefaults.buttonColors(
                                        backgroundColor = Purple500
                                    ),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.5.dp),
                                    enabled = !updating
                                ) {
                                    Text(
                                        text = "上传",
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "-- 更换为 ->",
                                    color = Color.Black,
                                    fontSize = 18.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Button(
                                    onClick = {
                                        imageUri = null
                                        bitmap.value = null
                                        updateChangeHeadImageFile(null)
                                    },
                                    elevation = null,
                                    colors = ButtonDefaults.buttonColors(
                                        backgroundColor = OrangeRed
                                    ),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.5.dp),
                                    enabled = !updating
                                ) {
                                    Text(
                                        text = "清空",
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                }
                            }

                            if (bitmap.value == null) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 1.5.dp,
                                            color = grey21,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "未上传",
                                        color = grey51,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                            bitmap.value?.let {
                                Image(
                                    bitmap = it.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 1.5.dp,
                                            color = grey21,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Button(
                                onClick = {
                                    //确认更换
                                    coroutineScope.launch {
                                        updateHeadImage(switch)
                                    }
                                },
                                elevation = null,
                                colors = ButtonDefaults.buttonColors(
                                    backgroundColor = Wheat1
                                ),
                                enabled = !updating
                            ) {
                                Text(
                                    text = "确认更换头像",
                                    fontSize = 16.sp,
                                    color = Color.Red
                                )
                            }
                            if (updating) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(16.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "正在上传并更换头像，请耐心等待",
                                        fontSize = 14.sp,
                                        color = Color.Red
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    CircularProgressIndicator(
                                        modifier = Modifier.width(16.dp),
                                        strokeWidth = 3.dp
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            } else {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }

                    }
                }
            }
        }
    }
}