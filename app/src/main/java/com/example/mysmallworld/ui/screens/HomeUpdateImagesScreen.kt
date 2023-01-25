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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.node.modifierElementOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.mysmallworld.model.bitmapToFile
import com.example.mysmallworld.model.entity.SwiperEntity
import com.example.mysmallworld.ui.theme.*
import com.example.mysmallworld.viewmodel.HomeUpdateImagesViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.shouldShowRationale
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.launch
import java.io.File
import kotlin.reflect.KSuspendFunction1

@OptIn(ExperimentalPermissionsApi::class)
@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun HomeUpdateImagesScreen(
    onClose: () -> Unit,
    userName: String
) {

    val homeUpdateImagesViewModel: HomeUpdateImagesViewModel = viewModel()

    LaunchedEffect(userName) {
        homeUpdateImagesViewModel.updateUserName(userName)
        homeUpdateImagesViewModel.getOldImageList()
    }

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
        permissionCheck()
    }

    Column {
        HomeUpdateImagesScreenTopAppBar(
            onClose = onClose
        )
        HomeUploadImageMain(
            oldImageList = homeUpdateImagesViewModel.oldImageList,
            updateNewImageList = homeUpdateImagesViewModel::updateNewImageList,
            newImageList = homeUpdateImagesViewModel.newImageList,
            onClose = onClose,
            updateSwiperImages = homeUpdateImagesViewModel::updateSwiperImages,
            uploading = homeUpdateImagesViewModel.updating
        )
    }

}

@Composable
fun HomeUpdateImagesScreenTopAppBar(
    onClose: () -> Unit
) {
    val systemUiController = rememberSystemUiController()

    LaunchedEffect(key1 = Unit) {
        systemUiController.setStatusBarColor(Color.Transparent)
    }

    Column(
        modifier = Modifier
            .background(Purple500)
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "更换相框照片",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

    }
}

@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun HomeUploadImageMain(
    oldImageList: List<SwiperEntity>,
    updateNewImageList: (Int, File?) -> Unit,
    newImageList: List<File?>,
    onClose: () -> Unit,
    updateSwiperImages: KSuspendFunction1<() -> Unit, Unit>,
    uploading: Boolean
) {

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .navigationBarsPadding()
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        oldImageList.forEachIndexed { index, oldImage ->
            HomeUploadImageItem(
                index = index,
                oldImageUrl = oldImage.imageUrl,
                updateNewImageList = updateNewImageList,
                uploading = uploading
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    //确认更换
                    Log.i("====","$newImageList")
                    coroutineScope.launch {
                        updateSwiperImages(onClose)
                    }
                },
                elevation = null,
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = Wheat1
                ),
                enabled = !uploading
            ) {
                Text(
                    text = "确认更换以上照片",
                    fontSize = 16.sp,
                    color = Color.Red
                )
            }
            if (uploading) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "正在上传并更换照片，请耐心等待",
                        fontSize = 14.sp,
                        color = Color.Red
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.width(16.dp),
                        strokeWidth = 3.dp
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(36.dp))
            }

        }

    }

}

@OptIn(ExperimentalPermissionsApi::class)
@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun HomeUploadImageItem(
    index: Int,
    oldImageUrl: String,
    updateNewImageList: (Int, File?) -> Unit,
    uploading: Boolean
) {

    val screenHeight = LocalConfiguration.current.screenHeightDp
    val screenWidth = LocalConfiguration.current.screenWidthDp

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

    LaunchedEffect(imageUri) {
        imageUri?.let {
            val source = ImageDecoder.createSource(context.contentResolver, it)
            bitmap.value = ImageDecoder.decodeBitmap(source)
            if (bitmap.value != null) {
                updateNewImageList(index, bitmapToFile(bitmap.value!!, context))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, top = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height((screenHeight * 0.12).dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = oldImageUrl,
                contentDescription = null,
                modifier = Modifier
                    .width((screenWidth / 3).dp)
                    .aspectRatio(16 / 9f)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .width((screenWidth / 4).dp)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "第${index + 1}个相框",
                    color = Color.Red,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "--- 更换为 -->",
                    color = Color.Black,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

            }

            if (bitmap.value == null) {
                Box(
                    modifier = Modifier
                        .width((screenWidth / 3).dp)
                        .aspectRatio(16 / 9f)
                        .clip(RoundedCornerShape(8.dp)),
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
                    modifier = Modifier
                        .width((screenWidth / 3).dp)
                        .aspectRatio(16 / 9f)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.width((screenWidth / 3).dp),
                horizontalArrangement = Arrangement.SpaceAround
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
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 3.dp),
                    enabled = !uploading
                ) {
                    Text(
                        text = "上传",
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
                Button(
                    onClick = {
                        imageUri = null
                        bitmap.value = null
                        updateNewImageList(index, null)
                    },
                    elevation = null,
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = OrangeRed
                    ),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 3.dp),
                    enabled = !uploading
                ) {
                    Text(
                        text = "清空",
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = Purple200)
    }

}







