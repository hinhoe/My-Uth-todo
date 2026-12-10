package com.example.my_uth_todo

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.messaging.FirebaseMessaging
import com.example.my_uth_todo.ui.theme.MyuthtodoTheme
import com.example.my_uth_todo.data.SettingsDataStore
import com.example.my_uth_todo.data.ListTask
import com.example.my_uth_todo.viewmodel.AuthViewModel
import com.example.my_uth_todo.viewmodel.TaskViewModel
import com.example.my_uth_todo.ui.screens.SplashScreen
import com.example.my_uth_todo.ui.screens.OnboardingStep1Screen
import com.example.my_uth_todo.ui.screens.OnboardingStep2Screen
import com.example.my_uth_todo.ui.screens.OnboardingStep3Screen
import com.example.my_uth_todo.ui.screens.LoginScreen
import com.example.my_uth_todo.ui.screens.HomeScreen
import com.example.my_uth_todo.ui.screens.TaskListScreen
import com.example.my_uth_todo.ui.screens.TaskDetailScreen
import com.example.my_uth_todo.ui.screens.TaskFormScreen
import com.example.my_uth_todo.ui.screens.ProfileScreen
import com.example.my_uth_todo.ui.screens.RegisterScreen
import com.example.my_uth_todo.ui.screens.MenuScreen
import com.example.my_uth_todo.ui.screens.NotificationScreen
import com.example.my_uth_todo.ui.screens.EmailLoginScreen
import com.example.my_uth_todo.ui.screens.ActualSettingsScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(
                "todo_updates",
                "Thông báo UTH Todo",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(notificationChannel)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }

        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token -> Log.d("FCM_TOKEN", token) }
            .addOnFailureListener { error -> Log.e("FCM_TOKEN", "Could not get FCM token", error) }

        setContent {
            val context = LocalContext.current
            val coroutineScope = rememberCoroutineScope()
            val isDarkModeFlow = remember { SettingsDataStore.getDarkModeFlow(context) }
            val isDarkMode by isDarkModeFlow.collectAsState(initial = false)
            val themeStyleFlow = remember { SettingsDataStore.getThemeStyleFlow(context) }
            val themeStyle by themeStyleFlow.collectAsState(initial = "default")

            val authViewModel = remember { AuthViewModel() }
            val taskViewModel = remember { TaskViewModel() }

            LaunchedEffect(authViewModel.currentUser.email) {
                taskViewModel.listenTasks(authViewModel.currentUser.email)
            }

            MyuthtodoTheme(darkTheme = isDarkMode, themeStyle = themeStyle) {
                MainApp(
                    authViewModel = authViewModel,
                    taskViewModel = taskViewModel,
                    isDarkMode = isDarkMode,
                    themeStyle = themeStyle,
                    onThemeChanged = { newMode ->
                        coroutineScope.launch {
                            SettingsDataStore.saveDarkMode(context, newMode)
                        }
                    },
                    onThemeStyleChanged = { newStyle ->
                        coroutineScope.launch {
                            SettingsDataStore.saveThemeStyle(context, newStyle)
                        }
                    }
                )
            }
        }
    }
}

/**
 * Điều hướng giữa các màn hình (MVVM Architecture)
 */
@Composable
fun MainApp(
    authViewModel: AuthViewModel = remember { AuthViewModel() },
    taskViewModel: TaskViewModel = remember { TaskViewModel() },
    isDarkMode: Boolean = false,
    themeStyle: String = "default",
    onThemeChanged: (Boolean) -> Unit = {},
    onThemeStyleChanged: (String) -> Unit = {}
) {
    var listCategory by remember { mutableStateOf<String?>(null) }
    var selectedTask by remember { mutableStateOf<ListTask?>(null) }
    var formReturnScreen by remember { mutableStateOf(8) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val currentScreen = authViewModel.currentScreen
    val currentUser = authViewModel.currentUser
    val listTasks = taskViewModel.listTasks

    fun openTask(id: Int) {
        selectedTask = listTasks.firstOrNull { id == it.id }
        if (selectedTask == null) return
        authViewModel.navigateTo(9)
    }

    val completedTasks = listTasks.count { it.isDone }
    val pendingTasks = listTasks.size - completedTasks
    val profileUser = currentUser.copy(
        completedCount = completedTasks,
        pendingCount = pendingTasks,
        completionPercentage = if (listTasks.isEmpty()) "0%" else "${completedTasks * 100 / listTasks.size}%"
    )

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Crossfade(
            targetState = currentScreen,
            modifier = Modifier.padding(innerPadding),
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                // 1. Màn hình Chào (Splash)
                1 -> SplashScreen(
                    onNext = { authViewModel.navigateTo(2) }
                )

                // 2. Màn hình Hướng dẫn 1
                2 -> OnboardingStep1Screen(
                    isDarkMode = isDarkMode,
                    onNext = { authViewModel.navigateTo(3) },
                    onSkip = { authViewModel.navigateTo(5) }
                )

                // 3. Màn hình Hướng dẫn 2
                3 -> OnboardingStep2Screen(
                    isDarkMode = isDarkMode,
                    onNext = { authViewModel.navigateTo(4) },
                    onSkip = { authViewModel.navigateTo(5) }
                )

                // 4. Màn hình Hướng dẫn 3
                4 -> OnboardingStep3Screen(
                    isDarkMode = isDarkMode,
                    onStart = { authViewModel.navigateTo(5) },
                    onSkip = { authViewModel.navigateTo(5) }
                )

                // 5. Trang Đăng nhập
                5 -> LoginScreen(
                    isDarkMode = isDarkMode,
                    onLoginWithGoogle = {
                        coroutineScope.launch {
                            try {
                                val googleIdOption = GetGoogleIdOption.Builder()
                                    .setServerClientId(context.getString(R.string.default_web_client_id))
                                    .setFilterByAuthorizedAccounts(false)
                                    .build()

                                val request = GetCredentialRequest.Builder()
                                    .addCredentialOption(googleIdOption)
                                    .build()

                                val result = CredentialManager.create(context)
                                    .getCredential(context, request)
                                val credential = result.credential

                                if (credential is CustomCredential &&
                                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                                ) {
                                    val googleIdToken =
                                        GoogleIdTokenCredential.createFrom(credential.data).idToken
                                    val firebaseCredential =
                                        GoogleAuthProvider.getCredential(googleIdToken, null)

                                    FirebaseAuth.getInstance()
                                        .signInWithCredential(firebaseCredential)
                                        .addOnCompleteListener { task ->
                                            val firebaseUser = if (task.isSuccessful) {
                                                task.result?.user
                                            } else {
                                                null
                                            }

                                            if (firebaseUser != null) {
                                                authViewModel.setFirebaseUser(firebaseUser, isGoogleLinked = true)
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    task.exception?.localizedMessage
                                                        ?: "Đăng nhập Firebase thất bại.",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Không nhận được thông tin tài khoản Google.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            } catch (error: GetCredentialException) {
                                Toast.makeText(
                                    context,
                                    error.localizedMessage ?: "Không thể đăng nhập Google.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    onContinueAsGuest = {
                        authViewModel.loginAsGuest()
                    },
                    onGoToRegister = { authViewModel.navigateTo(11) },
                    onGoToEmailLogin = { authViewModel.navigateTo(14) }
                )

                // 6. Trang chủ
                6 -> HomeScreen(
                    userData = currentUser,
                    tasks = listTasks,
                    isDarkMode = isDarkMode,
                    onOpenProfile = { authViewModel.navigateTo(7) },
                    onOpenTaskList = { category ->
                        listCategory = category
                        authViewModel.navigateTo(8)
                    },
                    onOpenTask = { id -> openTask(id) },
                    onToggleTask = { id -> taskViewModel.toggleTask(id, currentUser.email) },
                    onAddTask = {
                        selectedTask = null
                        formReturnScreen = 6
                        authViewModel.navigateTo(10)
                    },
                    onOpenNotifications = { authViewModel.navigateTo(13) },
                    onOpenSettings = { authViewModel.navigateTo(12) }
                )

                // 8. Danh sách công việc
                8 -> TaskListScreen(
                    tasks = listTasks,
                    initialCategory = listCategory,
                    isDarkMode = isDarkMode,
                    onOpenHome = { authViewModel.navigateTo(6) },
                    onOpenNotifications = { authViewModel.navigateTo(13) },
                    onOpenSettings = { authViewModel.navigateTo(12) },
                    onAddTask = { selectedTask = null; formReturnScreen = 8; authViewModel.navigateTo(10) },
                    onToggleTask = { id -> taskViewModel.toggleTask(id, currentUser.email) },
                    onOpenTask = { task -> openTask(task.id) }
                )

                // 9. Chi tiết công việc
                9 -> selectedTask?.let { task ->
                    TaskDetailScreen(
                        task = task,
                        onBack = { authViewModel.navigateTo(8) },
                        onEdit = { formReturnScreen = 9; authViewModel.navigateTo(10) },
                        onUpdateTask = { updated -> taskViewModel.updateTask(updated, currentUser.email) },
                        onDeleteTask = { id ->
                            taskViewModel.deleteTask(id, currentUser.email)
                            selectedTask = null
                            authViewModel.navigateTo(8)
                            Toast.makeText(context, "Đã xóa công việc", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                // 10. Thêm / sửa công việc
                10 -> TaskFormScreen(
                    task = selectedTask,
                    onCancel = { authViewModel.navigateTo(formReturnScreen) },
                    onSave = { savedTask ->
                        val newId = if (savedTask.id == 0) {
                            (listTasks.maxOfOrNull { it.id } ?: 0) + 1
                        } else {
                            savedTask.id
                        }
                        val taskToSave = savedTask.copy(id = newId)
                        taskViewModel.updateTask(taskToSave, currentUser.email)
                        selectedTask = taskToSave
                        Toast.makeText(context, if (savedTask.id == 0) "Đã thêm công việc" else "Đã lưu thay đổi", Toast.LENGTH_SHORT).show()
                        authViewModel.navigateTo(9)
                    }
                )

                // 7. Trang Hồ sơ
                7 -> ProfileScreen(
                    userData = profileUser,
                    isDarkMode = isDarkMode,
                    onBackToHome = { authViewModel.navigateTo(6) },
                    onOpenSettings = { authViewModel.navigateTo(12) },
                    onUpdateUser = { updated ->
                        authViewModel.updateUserData(updated)
                    },
                    onLogout = {
                        authViewModel.logout()
                        taskViewModel.clearTasks()
                        onThemeChanged(false)
                    }
                )

                // 11. Màn hình Đăng ký
                11 -> RegisterScreen(
                    isDarkMode = isDarkMode,
                    onBackToLogin = { authViewModel.navigateTo(5) },
                    onRegisterSuccess = { user -> authViewModel.setFirebaseUser(user, isGoogleLinked = false) }
                )

                // 12. Màn hình Menu
                12 -> MenuScreen(
                    userData = profileUser,
                    isDarkMode = isDarkMode,
                    onThemeChanged = onThemeChanged,
                    onBack = { authViewModel.navigateTo(6) },
                    onOpenTaskList = {
                        listCategory = null
                        authViewModel.navigateTo(8)
                    },
                    onOpenProfile = { authViewModel.navigateTo(7) },
                    onOpenSettings = { authViewModel.navigateTo(15) },
                    onLogout = {
                        authViewModel.logout()
                        taskViewModel.clearTasks()
                        onThemeChanged(false)
                    }
                )

                // 13. Màn hình Thông báo
                13 -> NotificationScreen(
                    isDarkMode = isDarkMode,
                    onBack = { authViewModel.navigateTo(6) }
                )

                // 14. Màn hình Đăng nhập bằng Email
                14 -> EmailLoginScreen(
                    isDarkMode = isDarkMode,
                    onBackToLogin = { authViewModel.navigateTo(5) },
                    onLoginSuccess = { user -> authViewModel.setFirebaseUser(user, isGoogleLinked = false) },
                    onGoToRegister = { authViewModel.navigateTo(11) }
                )

                // 15. Màn hình Cài đặt
                15 -> ActualSettingsScreen(
                    isDarkMode = isDarkMode,
                    themeStyle = themeStyle,
                    onThemeChanged = onThemeChanged,
                    onThemeStyleChanged = onThemeStyleChanged,
                    onBack = { authViewModel.navigateTo(12) }
                )
            }
        }
    }
}
