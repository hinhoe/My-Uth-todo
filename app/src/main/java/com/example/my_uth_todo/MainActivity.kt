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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.example.my_uth_todo.ui.theme.MyuthtodoTheme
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
            var isDarkMode by remember { mutableStateOf(false) }
            MyuthtodoTheme(darkTheme = isDarkMode) {
                MainApp(isDarkMode = isDarkMode, onThemeChanged = { isDarkMode = it })
            }
        }
    }
}

/**
 * Điều hướng giữa các màn hình:
 * 1: Screen1 (Splash Screen)
 * 2: Screen2 (Onboarding 1)
 * 3: Screen3 (Onboarding 2)
 * 4: Screen4 (Onboarding 3 - "Nhắc đúng lúc")
 * 5: LoginScreen (Trang Đăng nhập)
 * 6: HomeScreen (Trang chủ - Quản lý việc)
 * 7: ProfileScreen (Trang Hồ sơ cá nhân)
 */
@Composable
fun MainApp(
    isDarkMode: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {}
) {
    val authUser = remember { FirebaseAuth.getInstance().currentUser }
    var currentScreen by remember { mutableStateOf(if (authUser != null) 6 else 1) }
    var listCategory by remember { mutableStateOf<String?>(null) }
    val listTasks = remember { mutableStateListOf<ListTask>() }
    var selectedTask by remember { mutableStateOf<ListTask?>(null) }
    var formReturnScreen by remember { mutableStateOf(8) }
    var currentUser by remember {
        mutableStateOf(
            if (authUser != null) {
                val name = authUser.displayName ?: authUser.email?.substringBefore("@") ?: "Người dùng"
                val avatarText = name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "U" }
                UserData(name = name, email = authUser.email.orEmpty(), avatarText = avatarText, isGoogleLinked = true)
            } else UserData()
        )
    }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    fun getUserId(): String {
        return FirebaseAuth.getInstance().currentUser?.uid 
            ?: currentUser.email.ifBlank { "guest" }.replace(".", "_")
    }

    fun saveTasksToFirestore() {
        val uid = getUserId()
        val db = FirebaseFirestore.getInstance()
        val batch = db.batch()
        val tasksRef = db.collection("users").document(uid).collection("tasks")
        for (task in listTasks) {
            val docRef = tasksRef.document(task.id.toString())
            batch.set(docRef, task)
        }
        batch.commit()
    }

    fun listenTasksFromFirestore() {
        val uid = getUserId()
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(uid).collection("tasks")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val loaded = mutableListOf<ListTask>()
                    for (doc in snapshot.documents) {
                        val task = doc.toObject(ListTask::class.java)
                        if (task != null) loaded.add(task)
                    }
                    if (loaded.isNotEmpty()) {
                        val newSorted = loaded.sortedBy { it.id }
                        if (listTasks.toList() != newSorted) {
                            listTasks.clear()
                            listTasks.addAll(newSorted)
                        }
                    } else if (listTasks.isEmpty()) {
                        listTasks.addAll(sampleListTasks)
                        saveTasksToFirestore()
                    }
                }
            }
    }

    LaunchedEffect(Unit) {
        listenTasksFromFirestore()
    }

    fun updateLocalTask(updated: ListTask) {
        val index = listTasks.indexOfFirst { it.id == updated.id }
        if (index >= 0) {
            listTasks[index] = updated
        } else {
            listTasks.add(updated)
        }
        if (selectedTask?.id == updated.id) selectedTask = updated
        saveTasksToFirestore()
    }

    fun toggleTask(id: Int) {
        val task = listTasks.firstOrNull { it.id == id } ?: return
        updateLocalTask(task.copy(isDone = !task.isDone))
    }

    fun openTask(id: Int) {
        selectedTask = listTasks.firstOrNull { it.id == id }
        if (selectedTask == null) return
        currentScreen = 9
    }

    fun showFirebaseUser(firebaseUser: FirebaseUser, isGoogleLinked: Boolean) {
        val displayName = firebaseUser.displayName
            ?.takeIf { it.isNotBlank() }
            ?: firebaseUser.email?.substringBefore("@")
            ?: "Người dùng"
        val avatarText = displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "U" }

        currentUser = UserData(
            name = displayName,
            email = firebaseUser.email.orEmpty(),
            avatarText = avatarText,
            isGoogleLinked = isGoogleLinked
        )
        listenTasksFromFirestore()
        currentScreen = 6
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
                1 -> Screen1(
                    onNext = { currentScreen = 2 }
                )

                // 2. Màn hình Hướng dẫn 1
                2 -> Screen2(
                    onNext = { currentScreen = 3 },
                    onSkip = { currentScreen = 5 }
                )

                // 3. Màn hình Hướng dẫn 2
                3 -> Screen3(
                    onNext = { currentScreen = 4 },
                    onSkip = { currentScreen = 5 }
                )

                // 4. Màn hình Hướng dẫn 3: Bấm "Bắt đầu ngay" -> Nhảy ra trang Đăng nhập
                4 -> Screen4(
                    onStart = { currentScreen = 5 },
                    onSkip = { currentScreen = 5 }
                )

                // 5. Trang Đăng nhập: Google hoặc dùng thử không cần tài khoản
                5 -> LoginScreen(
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
                                                showFirebaseUser(firebaseUser, isGoogleLinked = true)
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
                        currentUser = UserData(
                            name = "Khách",
                            email = "guest@example.com",
                            avatarText = "G",
                            isGoogleLinked = false
                        )
                        listenTasksFromFirestore()
                        currentScreen = 6
                    },
                    onGoToRegister = { currentScreen = 11 },
                    onGoToEmailLogin = { currentScreen = 14 }
                )

                // 6. Trang chủ
                6 -> HomeScreen(
                    userData = currentUser,
                    tasks = listTasks,
                    isDarkMode = isDarkMode,
                    onOpenProfile = { currentScreen = 7 },
                    onOpenTaskList = { category ->
                        listCategory = category
                        currentScreen = 8
                    },
                    onOpenTask = { id -> openTask(id) },
                    onToggleTask = { id -> toggleTask(id) },
                    onAddTask = {
                        selectedTask = null
                        formReturnScreen = 6
                        currentScreen = 10
                    },
                    onOpenNotifications = { currentScreen = 13 },
                    onOpenSettings = { currentScreen = 12 }
                )

                // 8. Danh sách công việc
                8 -> TaskListScreen(
                    tasks = listTasks,
                    initialCategory = listCategory,
                    onOpenHome = { currentScreen = 6 },
                    onOpenNotifications = { currentScreen = 13 },
                    onOpenSettings = { currentScreen = 12 },
                    onAddTask = { selectedTask = null; formReturnScreen = 8; currentScreen = 10 },
                    onToggleTask = { id -> toggleTask(id) },
                    onOpenTask = { task -> openTask(task.id) }
                )

                // 9. Chi tiết công việc
                9 -> selectedTask?.let { task ->
                    TaskDetailScreen(
                        task = task,
                        onBack = { currentScreen = 8 },
                        onEdit = { formReturnScreen = 9; currentScreen = 10 },
                        onUpdateTask = { updated -> updateLocalTask(updated) },
                        onDeleteTask = { id ->
                            listTasks.removeAll { it.id == id }
                            saveTasksToFirestore()
                            selectedTask = null
                            currentScreen = 8
                            Toast.makeText(context, "Đã xóa công việc", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                // 10. Thêm / sửa công việc
                10 -> TaskFormScreen(
                    task = selectedTask,
                    onCancel = { currentScreen = formReturnScreen },
                    onSave = { savedTask ->
                        val newId = if (savedTask.id == 0) {
                            (listTasks.maxOfOrNull { it.id } ?: 0) + 1
                        } else {
                            savedTask.id
                        }
                        val taskToSave = savedTask.copy(id = newId)
                        updateLocalTask(taskToSave)
                        selectedTask = taskToSave
                        Toast.makeText(context, if (savedTask.id == 0) "Đã thêm công việc" else "Đã lưu thay đổi", Toast.LENGTH_SHORT).show()
                        currentScreen = 9
                    }
                )

                // 7. Trang Hồ sơ
                7 -> ProfileScreen(
                    userData = profileUser,
                    onBackToHome = { currentScreen = 6 },
                    onOpenSettings = { currentScreen = 12 },
                    onUpdateUser = { updated -> currentUser = updated },
                    onLogout = {
                        FirebaseAuth.getInstance().signOut()
                        currentUser = UserData()
                        listTasks.clear()
                        currentScreen = 5
                    }
                )

                // 11. Màn hình Đăng ký
                11 -> RegisterScreen(
                    onBackToLogin = { currentScreen = 5 },
                    onRegisterSuccess = { user -> showFirebaseUser(user, isGoogleLinked = false) }
                )

                // 12. Màn hình Menu
                12 -> MenuScreen(
                    userData = profileUser,
                    isDarkMode = isDarkMode,
                    onThemeChanged = onThemeChanged,
                    onBack = { currentScreen = 6 },
                    onOpenTaskList = {
                        listCategory = null
                        currentScreen = 8
                    },
                    onOpenProfile = { currentScreen = 7 },
                    onOpenSettings = { currentScreen = 15 },
                    onLogout = {
                        FirebaseAuth.getInstance().signOut()
                        currentUser = UserData()
                        listTasks.clear()
                        currentScreen = 5
                    }
                )

                // 13. Màn hình Thông báo
                13 -> NotificationScreen(
                    onBack = { currentScreen = 6 }
                )

                // 14. Màn hình Đăng nhập bằng Email
                14 -> EmailLoginScreen(
                    onBackToLogin = { currentScreen = 5 },
                    onLoginSuccess = { user -> showFirebaseUser(user, isGoogleLinked = false) },
                    onGoToRegister = { currentScreen = 11 }
                )

                // 15. Màn hình Cài đặt (Thông báo On/Off, Chế độ tối, Báo cáo sự cố, Trung tâm trợ giúp)
                15 -> ActualSettingsScreen(
                    isDarkMode = isDarkMode,
                    onThemeChanged = onThemeChanged,
                    onBack = { currentScreen = 12 }
                )
            }
        }
    }
}













