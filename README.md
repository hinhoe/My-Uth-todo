# 📱 My UTH Todo - Ứng dụng Quản lý Công việc Thông minh

<p align="center">
  <b>Ứng dụng di động quản lý công việc hiện đại, tối ưu trải nghiệm cho sinh viên và giảng viên UTH (Trường Đại học Giao thông vận tải Thành phố Hồ Chí Minh).</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green.svg" alt="Platform">
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-purple.svg" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material-3-blue.svg" alt="Material 3">
  <img src="https://img.shields.io/badge/Firebase-FCM-orange.svg" alt="Firebase">
</p>

---

## 🌟 Tính Năng Nổi Bật

- 🚀 **Onboarding mượt mà**: Giới thiệu các tính năng chính khi người dùng lần đầu mở ứng dụng.
- 🔐 **Xác thực linh hoạt**: Hỗ trợ Đăng nhập, Đăng ký tài khoản và Đăng nhập bằng Email nhanh chóng, bảo mật.
- 📋 **Quản lý Công việc (Task Management)**: Xem danh sách công việc, thêm mới, chỉnh sửa chi tiết, lọc và cập nhật trạng thái hoàn thành.
- 🔔 **Thông báo thời gian thực**: Tích hợp Firebase Cloud Messaging (FCM) nhận thông báo nhắc nhở công việc quan trọng.
- 👤 **Hồ sơ & Cài đặt**: Quản lý thông tin cá nhân, tùy chỉnh giao diện và cài đặt ứng dụng linh hoạt.

---

## 🛠️ Công Nghệ Sử Dụng

- **Ngôn ngữ:** [Kotlin](https://kotlinlang.org/)
- **UI Toolkit:** [Jetpack Compose](https://developer.android.com/jetpack/compose) & [Material 3](https://m3.material.io/)
- **Kiến trúc:** MVVM (Model - View - ViewModel), StateFlow / Coroutines
- **Xác thực & Mạng:** Retrofit, REST API, Firebase Cloud Messaging (FCM)
- **Lưu trữ:** Jetpack DataStore

---

## 📸 Ảnh Màn Hình (Screenshots)

<table align="center">
  <tr>
    <td align="center"><b>Splash & Onboarding</b></td>
    <td align="center"><b>Đăng Nhập / Đăng Ký</b></td>
    <td align="center"><b>Màn Hình Chính (Home)</b></td>
  </tr>
  <tr>
    <td><img src="screenshots/slash.png" width="220" alt="Splash & Onboarding"/></td>
    <td><img src="screenshots/auth.png" width="220" alt="Login & Register"/></td>
    <td><img src="screenshots/home.png" width="220" alt="Home Screen"/></td>
  </tr>
  <tr>
    <td align="center"><b>Chi Tiết Task</b></td>
    <td align="center"><b>Thông Báo</b></td>
    <td align="center"><b>Cài Đặt</b></td>
  </tr>
  <tr>
    <td><img src="screenshots/task.png" width="220" alt="Task Detail"/></td>
    <td><img src="screenshots/nofi.png" width="220" alt="Notifications"/></td>
    <td><img src="screenshots/setting.png" width="220" alt="Settings"/></td>
  </tr>
</table>

*(Lưu ý: Bạn hãy đặt các file ảnh chụp màn hình vào thư mục `screenshots/` với tên tương ứng để hiển thị chính xác).*

---

## 📁 Cấu Trúc Dự Án

```text
com.example.my_uth_todo/
│
├── data/           # API Models, Retrofit Client, DataStore
├── service/        # Firebase Cloud Messaging Service
├── ui/
│   ├── screens/    # Các màn hình Compose (Home, Auth, Task, Profile, Settings...)
│   └── theme/      # Material 3 Theme, Colors, Typography
└── viewmodel/      # AuthViewModel, TaskViewModel (Quản lý UI State)
```

---

## 🚀 Hướng Dẫn Cài Đặt & Chạy

1. **Clone repository:**
   ```bash
   git clone https://github.com/your-username/my-uth-todo.git
   ```
2. **Mở dự án** bằng [Android Studio](https://developer.android.com/studio) (phiên bản Ladybug / Jellyfish trở lên).
3. **Cấu hình Firebase:** Đảm bảo file `google-services.json` đã đặt trong thư mục `app/`.
4. **Build & Run** trên máy ảo (Emulator) hoặc thiết bị Android thật (hỗ trợ từ Android 7.0 / API 24 trở lên).

---

## 📄 License

Dự án được phát triển phục vụ mục đích học tập và nội bộ UTH.
