# Sổ tay sinh viên

Ứng dụng Android chạy **offline hoàn toàn**, giao diện tiếng Việt, được xây dựng bằng **Kotlin** và **Jetpack Compose (Material 3)** nhằm giúp sinh viên quản lý thời khóa biểu, deadline và điểm số cá nhân ngay trên thiết bị.

## Ý tưởng

Nhiều sinh viên cần một công cụ gọn nhẹ, không cần tạo tài khoản, không phụ thuộc mạng hay máy chủ để xem nhanh hôm nay học gì, bài tập/kỳ thi nào sắp đến hạn và điểm GPA hiện tại đang ở mức nào. **Sổ tay sinh viên** tập trung toàn bộ các thông tin đó vào 4 tab chính trong một giao diện tông xanh dương hỗ trợ chế độ sáng/tối.

## Chức năng chính

### 1. Trang chủ
- Hiển thị lời chào theo buổi (sáng, trưa, chiều, tối) và ngày hiện tại.
- **Tổng quan điểm số**: hiển thị GPA tích lũy, tín chỉ tích lũy, xếp loại và thẻ cảnh báo học tập (nếu có); hiện *Chưa có điểm* khi chưa có môn học nào.
- **Lịch học hôm nay**: liệt kê các buổi học trong ngày sắp theo giờ bắt đầu, làm nổi buổi **Đang diễn ra** hoặc **Sắp tới**.
- **Deadline sắp tới**: hiển thị tối đa 3 deadline chưa hoàn thành gần nhất cùng màu cảnh báo và thời gian còn lại.
- Chạm vào từng khối sẽ chuyển trực tiếp sang tab tương ứng.

### 2. Lịch học
- Chọn thứ bằng thanh tab ngang `T2` – `CN` (mặc định mở ngày hôm nay), có chấm đánh dấu những ngày có lịch học.
- Danh sách buổi học sắp xếp theo giờ bắt đầu.
- Thông tin mỗi buổi: tên môn (bắt buộc), thứ, giờ bắt đầu, giờ kết thúc, phòng học, giảng viên (tùy chọn) và màu đánh dấu (8 màu).
- Thêm bằng nút **+**, chạm vào thẻ để sửa, xóa có hộp thoại xác nhận (từ nút xóa trên thẻ hoặc trong form sửa).
- Chọn giờ bằng **TimePicker** 24 giờ (hỗ trợ chuyển sang kiểu nhập bàn phím **TimeInput**).
- Kiểm tra giờ kết thúc phải sau giờ bắt đầu; cảnh báo khi trùng giờ với buổi học khác cùng thứ nhưng vẫn cho phép lưu nếu người dùng xác nhận.

### 3. Deadline
- Thông tin mỗi mục: tiêu đề (bắt buộc), loại (**Bài tập**, **Thi**, **Khác**), môn học (có chip gợi ý từ lịch học và deadline đã tạo), ngày giờ hạn, ghi chú và trạng thái hoàn thành.
- Thêm, sửa, xóa có hộp thoại xác nhận; chọn ngày giờ bằng **DatePicker** và **TimePicker** 24 giờ (hỗ trợ chuyển kiểu nhập bàn phím).
- Sắp xếp theo hạn gần nhất và tự hiển thị thời gian còn lại (*Quá hạn*, *Còn dưới 1 phút*, *Còn X phút*, *Còn X giờ*, *Còn X ngày*).
- Màu trạng thái: **đỏ** khi quá hạn hoặc còn dưới 24 giờ, **cam** khi còn dưới 3 ngày, màu thường cho các hạn xa hơn.
- Đánh dấu hoàn thành bằng checkbox; lọc theo **Chưa xong**, **Đã xong**, **Tất cả**.

### 4. Điểm
- Quản lý học kỳ: thêm, đổi tên, thu gọn/mở rộng, xóa có hộp thoại cảnh báo rằng sẽ xóa toàn bộ các môn học trong kỳ.
- Quản lý môn học: thêm, sửa, xóa có xác nhận (tên môn bắt buộc, mã môn tùy chọn, số tín chỉ nguyên > 0).
- Hai cách nhập điểm (chấp nhận cả dấu phẩy `,` và dấu chấm `.`, giá trị từ `0` đến `10`, có xem trước kết quả):
  - **Điểm hệ 10**: nhập trực tiếp điểm học phần.
  - **QT & Thi (40/60)**: tính theo công thức `Điểm học phần = Quá trình × 0,4 + Thi × 0,6`.
- Dùng `BigDecimal` làm tròn điểm học phần đến 1 chữ số thập phân (`HALF_UP`, `0,05` làm tròn lên) trước khi quy đổi sang điểm chữ và hệ 4.
- Tính **GPA học kỳ** và **GPA tích lũy** (làm tròn 2 chữ số thập phân, `HALF_UP`) trên tổng tín chỉ của **mọi môn đã học kể cả môn F (0 điểm)**.
- Môn học lại hoặc học cải thiện chỉ tính một lần, lấy điểm cao nhất (hai môn coi là một nếu trùng mã; nếu thiếu mã thì so tên, bỏ qua chữ hoa/thường và khoảng trắng thừa).
- **Tín chỉ tích lũy** chỉ cộng tín chỉ các môn đã đạt (khác `F`).
- Cảnh báo học tập theo năm học dựa trên `M` (số tín chỉ trung bình mỗi năm, mặc định `32`) và `K` (tín chỉ tích lũy):
  - Năm 1 (`K < M`): cảnh báo nếu GPA tích lũy `< 1,20`.
  - Năm 2 (`M ≤ K < 2M`): cảnh báo nếu GPA tích lũy `< 1,40`.
  - Năm 3 (`2M ≤ K < 3M`): cảnh báo nếu GPA tích lũy `< 1,60`.
  - Năm 4 trở lên (`K ≥ 3M`): cảnh báo nếu GPA tích lũy `< 1,80`.
- Hiển thị ghi chú: *"Kết quả chỉ để tham khảo, hãy đối chiếu với phòng Đào tạo"*.

### 5. Cài đặt & Giới thiệu
- Trong **Cài đặt**: nhập và lưu số tín chỉ trung bình mỗi năm `M` (số nguyên > 0, mặc định `32`) vào bảng `settings`.
- Mục **Giới thiệu**: hiển thị thông tin ứng dụng và tác giả.

## Bảng quy đổi điểm đang dùng

| Điểm hệ 10 (sau làm tròn 1 chữ số) | Điểm chữ | Điểm hệ 4 | Trạng thái |
| :--- | :---: | :---: | :--- |
| `>= 9,0` | A+ | 4,0 | Đạt |
| `>= 8,5` | A | 3,7 | Đạt |
| `>= 8,0` | B+ | 3,5 | Đạt |
| `>= 7,0` | B | 3,0 | Đạt |
| `>= 6,5` | C+ | 2,5 | Đạt |
| `>= 5,5` | C | 2,0 | Đạt |
| `>= 5,0` | D+ | 1,5 | Đạt |
| `>= 4,0` | D | 1,0 | Đạt |
| `< 4,0` | F | 0,0 | Không đạt |

### Xếp loại học lực (theo GPA đã làm tròn 2 chữ số)

| Khoảng GPA hệ 4 | Xếp loại |
| :--- | :--- |
| `3,60 – 4,00` | Xuất sắc |
| `3,20` đến dưới `3,60` | Giỏi |
| `2,50` đến dưới `3,20` | Khá |
| `2,00` đến dưới `2,50` | Trung bình |
| `1,00` đến dưới `2,00` | Yếu |
| Dưới `1,00` | Kém |

## Công nghệ sử dụng

- **Ngôn ngữ**: Kotlin `2.4.21` (Java `11`)
- **UI**: Jetpack Compose (`compose-bom` `2026.06.01`), Material 3, phông chữ **Be Vietnam Pro** đóng gói sẵn trong `app/src/main/res/font/`
- **Kiến trúc**: MVVM (1 `MainActivity`, `AppContainer` thủ công, `ViewModel`, `StateFlow` / `collectAsStateWithLifecycle`)
- **Điều hướng**: Navigation Compose `2.8.9`
- **Cơ sở dữ liệu cục bộ**: Room `2.7.0` + KSP `2.3.14` (tên file `student_notebook.db`, version `1`, gồm 5 bảng: `class_session`, `deadline`, `semester`, `course` khóa ngoại `CASCADE` theo `semester`, `settings`)
- **Bất đồng bộ**: Kotlin Coroutines `1.10.2` & `Flow`
- **Tính toán điểm**: `java.math.BigDecimal` (`RoundingMode.HALF_UP`)
- **Kiểm thử**: JUnit `4.13.2` (`GradeCalculatorTest`), có sẵn Robolectric `4.16.1`
- **Nền tảng**: AGP `9.1.1`, `minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`
- **Offline**: Không đăng nhập, không server, không gọi API, không dùng `.env` hay API key.

## Cách build bằng Android Studio

1. Clone hoặc tải mã nguồn dự án về máy.
2. Mở thư mục dự án bằng **Android Studio** (hỗ trợ AGP `9.1.1` và `compileSdk 37`).
3. Chờ Android Studio đồng bộ **Gradle** (tự tải thư viện từ `google()` và `mavenCentral()`).
4. **Lưu ý về cấu hình ký (`signingConfigs`)**: File `app/build.gradle.kts` đang giữ sẵn cấu hình ký `debugConfig` tham chiếu `${rootDir}/debug.keystore` để tương thích môi trường AI Studio. Nếu máy bạn chưa có file `debug.keystore` ở thư mục gốc khi build debug trên Android Studio, hãy tạo/cung cấp file đó hoặc gỡ dòng `signingConfig = signingConfigs.getByName("debugConfig")` trong `buildTypes.debug` để dùng khóa ký debug mặc định của Android.
5. Chọn thiết bị thật hoặc máy ảo (Android 7.0 / API 24 trở lên) và nhấn **Run** (`Shift + F10`).

### Build và chạy unit test bằng dòng lệnh

```bash
# Chạy unit test
./gradlew :app:testDebugUnitTest

# Build APK debug
./gradlew :app:assembleDebug
```

## Kiểm thử có sẵn

`app/src/test/java/com/example/GradeCalculatorTest.kt` kiểm tra các kịch bản:
- Kỳ 1 có môn trượt `F`: tính đúng GPA kỳ, GPA tích lũy (gồm cả `F`), xếp loại và tín chỉ tích lũy.
- Kỳ 2 học lại môn `F`: chỉ giữ điểm cao nhất, cập nhật đúng GPA và tín chỉ tích lũy.
- Nhập điểm theo công thức `Quá trình × 0,4 + Thi × 0,6` và quy đổi điểm chữ / hệ 4.
- Trường hợp chỉ có 1 môn `F`: GPA tích lũy `0,00`, tín chỉ tích lũy `0`, xếp loại *Kém* và có cảnh báo học tập.
- Trường hợp chưa có môn nào: không trả về GPA, không cảnh báo.
- Làm tròn `HALF_UP` với dấu phẩy `,` và ghép môn trùng theo mã môn.

## Tác giả

- **Họ tên**: Nguyễn Hữu Nhật Minh
- **MSSV**: K235480106097
- **Lớp**: K59KMT.K01
