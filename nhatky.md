# Nhật ký thực hiện: Sổ tay sinh viên

Sinh viên: Nguyễn Hữu Nhật Minh, MSSV K235480106097, lớp 59KMT

## Bước 1. Ý tưởng và xây dựng prompt (29/12/2026)

Ý tưởng: ứng dụng "Sổ tay sinh viên" chạy offline, giúp quản lý thời khóa biểu, deadline và tính GPA theo quy chế của trường.

Công cụ AI hỗ trợ: Claude. Em trao đổi để chốt phạm vi, sau đó chia yêu cầu thành nhiều prompt nhỏ để dễ kiểm tra từng bước. Bộ prompt được rà soát và bổ sung: định nghĩa đủ database ngay từ đầu, thêm màn Cài đặt, xử lý trường hợp chia cho 0, tránh lỗi build sau khi clone.

Yêu cầu đặt ra: giao diện tiếng Việt; chạy offline, không đăng nhập; 4 tab Trang chủ, Lịch học, Deadline, Điểm; tính GPA theo thang điểm của trường; build được bằng Android Studio.

Quá trình trao đổi:
1. Em xin gợi ý ý tưởng, sau đó chọn "Sổ tay sinh viên" và nhờ tìm hiểu kỹ.
2. Claude đề xuất phạm vi 4 màn hình và đối chiếu bảng quy đổi điểm trong sổ tay của trường.
3. Claude viết bộ prompt chia theo từng chức năng.
4. Em đưa góp ý rà soát 5 điểm (database, màn Cài đặt, quản lý học kỳ, chia cho 0, lỗi build), bộ prompt được sửa theo.

Các prompt cuối cùng nằm ở phần Phụ lục cuối file.

## Bước 2. Sinh mã nguồn bằng Google AI Studio

Lần đầu em dán bản prompt đầu tiên vào AI Studio.

<img src="images/02a-prompt-ban-dau.png" width="700">

Sau đó em tạo app mới và dùng bản prompt đã bổ sung.

<img src="images/02b-prompt-bo-sung.png" width="700">

Chọn "Build an Android app" để sinh ứng dụng Android gốc bằng Kotlin.

<img src="images/02c-chon-android-app.png" width="700">

AI Studio sinh xong khung ứng dụng: 4 tab, màn Cài đặt, Giới thiệu và database Room 5 bảng. AI Studio báo vẫn giữ khối `signingConfigs` trong `app/build.gradle.kts`, cần kiểm tra khi build bằng Android Studio.

<img src="images/02d-sinh-code-xong.png" width="700">

Chạy thử bản khung trong trình xem trước của AI Studio: 4 tab đang ở trạng thái trống, màn Cài đặt có mục Giới thiệu.

<img src="images/02e-trang-chu.png" width="200"> <img src="images/02e-lich-hoc.png" width="200"> <img src="images/02e-deadline.png" width="200">
<img src="images/02e-diem.png" width="200"> <img src="images/02e-cai-dat.png" width="200">

### Đẩy mã nguồn lên GitHub

Trong AI Studio, em kết nối tài khoản GitHub, tạo repo `so_tay_sinh_vien` và đồng bộ mã nguồn.

<img src="images/03-push-github.png" width="500">

Repo trên GitHub ở chế độ Public.

<img src="images/03b-repo-github.png" width="700">

## Bước 3. Clone và biên dịch bằng Android Studio

Clone repo từ GitHub về Android Studio và chờ Gradle sync.

<img src="images/04-android-studio-clone.png" width="700">

**Lỗi gặp phải khi build bản clone:** bản debug trỏ tới file `debug.keystore`, file này bị `.gitignore` loại nên không có trên GitHub. Em xóa dòng `signingConfig = signingConfigs.getByName("debugConfig")` trong khối `debug` của `app/build.gradle.kts` để dùng khóa debug mặc định, sau đó Sync lại.

## Bước 4. Chạy thử ứng dụng

Ứng dụng chạy được trên máy ảo Medium Phone API 36.1 (bản khung sau Prompt 1).

<img src="images/05-app-chay-tren-may-ao.png" width="700">

## Phát triển tiếp các chức năng

### Prompt 2: Lịch học

AI Studio hoàn thiện tab Lịch học.

<img src="images/06-prompt2-lich-hoc.png" width="700">

Đồng bộ lên GitHub.

<img src="images/07-push-prompt2.png" width="700">

Kiểm tra: thêm hai buổi học trùng giờ, ứng dụng hiện cảnh báo đúng.

<img src="images/08-canh-bao-trung-gio.png" width="700">

### Prompt 3: Deadline

AI Studio hoàn thiện tab Deadline với bộ lọc Chưa xong, Đã xong, Tất cả.

<img src="images/09-prompt3-deadline.png" width="700">

### Prompt 4: Điểm và GPA

Kiểm thử trên ứng dụng: môn A (3 TC, 8,7), B (2 TC, 6,5), C (4 TC, 3,5). Kết quả GPA kỳ 1,79 (Yếu), GPA tích lũy 3,22 (Giỏi), 5 tín chỉ tích lũy.

**Lỗi phát hiện:** GPA tích lũy đang bỏ môn F nên cao bất thường. Đối chiếu quy chế trường, môn F vẫn phải tính 0 điểm, kết quả đúng là 1,79. Lỗi nằm ở yêu cầu trong prompt, cần sửa bằng prompt bổ sung.

<img src="images/10-prompt4-gpa.png" width="700">

Sau khi gửi prompt sửa, GPA tích lũy ra đúng 1,79 (Yếu), tín chỉ tích lũy vẫn là 5.

<img src="images/11-sua-gpa-tich-luy.png" width="700">

## Hoàn thiện, build APK và chạy trên điện thoại

### Trang chủ (Prompt 5) và build lại bản mới

Mở một bản clone mới, em gặp lại lỗi thiếu `debug.keystore`:

<img src="images/12-loi-debug-keystore.png" width="700">

Sau khi xóa dòng `signingConfig` trong khối `debug`, ứng dụng chạy được với Trang chủ hoàn chỉnh (sau Prompt 5):

<img src="images/13-ban-hoan-chinh.png" width="700">

### Prompt 7: README

AI Studio viết README.md, em đồng bộ lên GitHub.

<img src="images/14-readme-github.png" width="700">

### Sửa bản build trên GitHub

Em xóa dòng `signingConfig` của bản debug, cập nhật README rồi commit và push từ Android Studio để người khác clone về build được.

### Build APK

Lỗi gặp phải: file test mẫu `ExampleInstrumentedTest.kt` gọi `BuildConfig` nhưng dự án không bật tính năng này.

<img src="images/15-loi-file-test.png" width="700">

Em thay `BuildConfig.APPLICATION_ID` bằng tên gói của ứng dụng, sau đó build APK thành công.

<img src="images/16-build-apk-thanh-cong.png" width="700">

### Chạy trên điện thoại Android thật

Em chuyển file `app-debug.apk` sang điện thoại Android và cài đặt. Ứng dụng chạy được trên máy thật.

<img src="images/17-dt-trang-chu.png" width="200"> <img src="images/17-dt-lich-hoc.png" width="200"> <img src="images/17-dt-deadline.png" width="200">
<img src="images/17-dt-diem.png" width="200"> <img src="images/17-dt-cai-dat.png" width="200">

## Phụ lục: các prompt đã dùng trong AI Studio

### Prompt 1

```
Hãy tạo ứng dụng Android tên "Sổ tay sinh viên" bằng Kotlin và Jetpack Compose (Material 3).

MỤC TIÊU: giúp sinh viên quản lý thời khóa biểu, deadline và điểm số. Toàn bộ giao diện bằng tiếng Việt.

RÀNG BUỘC
- Chạy offline hoàn toàn. Không đăng nhập, không server, không gọi API, không dùng Gemini trong app, không cần API key.
- Lưu dữ liệu bằng Room. Dữ liệu còn nguyên sau khi tắt app.
- Kiến trúc MVVM đơn giản, một Activity, Navigation Compose.
- Project phải clone từ GitHub về Android Studio và build được APK debug ngay, không cần sửa tay:
  + Không yêu cầu file .env, GEMINI_API_KEY hay bất kỳ secret nào. Gỡ thư viện, plugin và cấu hình liên quan đến chúng.
  + Bản debug dùng khóa ký mặc định của Android. Không khai báo signingConfig riêng (ví dụ debugConfig) và không phụ thuộc file keystore nào ngoài repo.
  + Có đủ Gradle wrapper.

DATABASE: tạo đầy đủ mọi bảng và mọi trường ngay ở bước này, các bước sau không đổi schema.
- class_session: id, subjectName, dayOfWeek, startMinute, endMinute, room, lecturer (tùy chọn), color
- deadline: id, title, type (BAI_TAP, THI, KHAC), subjectName, dueAt, note, isDone
- semester: id, name, orderIndex
- course: id, semesterId (khóa ngoại, xóa kỳ thì xóa môn), code (tùy chọn), name, credits, inputMode, processScore (tùy chọn), examScore (tùy chọn), finalScore
- settings: một dòng duy nhất, creditsPerYear (mặc định 32)

BỐ CỤC: thanh điều hướng dưới gồm 4 tab: Trang chủ, Lịch học, Deadline, Điểm.
Thanh trên có nút bánh răng mở màn "Cài đặt". Màn Cài đặt có mục "Giới thiệu" mở màn Giới thiệu.
Màu chủ đạo xanh dương, hỗ trợ chế độ sáng và tối.

Ở bước này chỉ làm: cấu trúc project, database, điều hướng 4 tab, mỗi tab hiện tiêu đề và trạng thái trống, màn Cài đặt và Giới thiệu mở được (chưa cần nội dung). Đảm bảo build thành công.
```

### Prompt 2

```
Hoàn thiện tab "Lịch học". Giữ nguyên các phần đã chạy.

Mỗi buổi học gồm: tên môn (bắt buộc), thứ (Thứ 2 đến Chủ nhật), giờ bắt đầu, giờ kết thúc, phòng, giảng viên (tùy chọn), màu.

Chức năng:
- Chọn thứ bằng thanh tab ngang, mặc định là hôm nay.
- Danh sách buổi học sắp theo giờ bắt đầu.
- Thêm bằng nút +, chạm để sửa, xóa có hộp thoại xác nhận.
- Dùng TimePicker để chọn giờ.
- Kiểm tra: giờ kết thúc phải sau giờ bắt đầu. Nếu trùng giờ với buổi khác cùng thứ thì cảnh báo, vẫn cho lưu nếu người dùng đồng ý.
```

### Prompt 3

```
Hoàn thiện tab "Deadline". Giữ nguyên các phần đã chạy.

Mỗi mục gồm: tiêu đề (bắt buộc), loại (Bài tập, Thi, Khác), môn học, ngày giờ hạn, ghi chú, đã xong hay chưa.

Chức năng:
- Thêm, sửa, xóa có xác nhận. Dùng DatePicker và TimePicker.
- Sắp xếp theo hạn gần nhất.
- Hiện thời gian còn lại, ví dụ "Còn 2 ngày", "Còn 5 giờ", "Quá hạn".
- Màu: đỏ nếu quá hạn hoặc còn dưới 24 giờ, cam nếu dưới 3 ngày, còn lại màu thường.
- Đánh dấu đã xong bằng checkbox. Bộ lọc: Chưa xong, Đã xong, Tất cả.
```

### Prompt 4

```
Hoàn thiện tab "Điểm". Giữ nguyên các phần đã chạy. Làm ĐÚNG các quy tắc dưới đây, không tự thay bằng thang điểm khác.

DỮ LIỆU: dùng các bảng semester, course, settings đã tạo, không đổi schema.

QUẢN LÝ HỌC KỲ VÀ MÔN
- Học kỳ: thêm, đổi tên, xóa (xác nhận, nói rõ sẽ xóa cả các môn trong kỳ).
- Môn học: thêm, sửa, xóa (có xác nhận). Tên môn bắt buộc, mã môn tùy chọn, số tín chỉ nguyên > 0.
- Sau mỗi thay đổi, GPA và cảnh báo tự cập nhật.

NHẬP ĐIỂM, chọn một trong hai cách:
(a) nhập thẳng điểm học phần hệ 10;
(b) nhập điểm quá trình và điểm thi, điểm học phần = quá trình x 0,4 + thi x 0,6.
Điểm từ 0 đến 10, chấp nhận cả dấu phẩy và dấu chấm. Làm tròn điểm học phần đến 1 chữ số thập phân (0,05 làm tròn lên), dùng BigDecimal, rồi mới quy đổi.

QUY ĐỔI (điểm hệ 10 -> điểm chữ -> hệ 4):
>= 9,0: A+ 4,0
>= 8,5: A 3,7
>= 8,0: B+ 3,5
>= 7,0: B 3,0
>= 6,5: C+ 2,5
>= 5,5: C 2,0
>= 5,0: D+ 1,5
>= 4,0: D 1,0
< 4,0: F 0

GPA
- GPA học kỳ = tổng (điểm hệ 4 x tín chỉ) / tổng tín chỉ của mọi môn trong kỳ, kể cả môn F.
- GPA tích lũy: chỉ tính môn đã đạt; môn học lại hoặc học cải thiện chỉ lấy điểm cao nhất, tính một lần. Hai môn là một nếu trùng mã; nếu thiếu mã thì so tên, bỏ qua hoa thường và khoảng trắng thừa.
- Tín chỉ tích lũy = tổng tín chỉ các môn đã đạt, không tính trùng.
- Không bao giờ chia cho 0. Kỳ chưa có môn: hiện "Chưa có điểm". Đã có môn nhưng mọi môn đều F: GPA tích lũy = 0,00, tín chỉ tích lũy = 0, xếp loại Kém và có cảnh báo.
- Hiển thị GPA 2 chữ số thập phân, xếp loại theo giá trị đã làm tròn này.

XẾP LOẠI: 3,6-4,0 Xuất sắc; 3,2 đến dưới 3,6 Giỏi; 2,5 đến dưới 3,2 Khá; 2,0 đến dưới 2,5 Trung bình; 1,0 đến dưới 2,0 Yếu; dưới 1,0 Kém.

CẢNH BÁO HỌC TẬP
- Trong màn Cài đặt đã có, thêm ô nhập M = số tín chỉ trung bình mỗi năm (số nguyên > 0, mặc định 32), lưu vào bảng settings.
- K = tín chỉ tích lũy. Năm 1: K < M; năm 2: M <= K < 2M; năm 3: 2M <= K < 3M; năm 4 trở lên: K >= 3M.
- Cảnh báo nếu GPA tích lũy dưới 1,2 (năm 1), 1,4 (năm 2), 1,6 (năm 3), 1,8 (năm 4 trở lên).
- Ghi chú trên màn hình: "Kết quả chỉ để tham khảo, hãy đối chiếu với phòng Đào tạo".

GIAO DIỆN: danh sách học kỳ, mỗi kỳ hiện GPA và xếp loại; phía trên hiện GPA tích lũy, tín chỉ tích lũy, xếp loại, thẻ cảnh báo nếu có. Chưa có môn nào thì hiện "Chưa có điểm", không hiện 0 và không cảnh báo.

KIỂM THỬ: viết unit test cho các trường hợp:
1) Kỳ 1: môn A 3 tín chỉ điểm 8,7; môn B 2 tín chỉ điểm 6,5; môn C 4 tín chỉ điểm 3,5. Kết quả: GPA kỳ 1,79 (Yếu); GPA tích lũy 3,22 (Giỏi); tích lũy 5 tín chỉ.
2) Kỳ 2: học lại môn C được 7,2. Kết quả: GPA tích lũy 3,12 (Khá); tích lũy 9 tín chỉ.
3) Quá trình 8, thi 7: điểm học phần 7,4, điểm B.
4) Chỉ có một môn 3 tín chỉ điểm 2,0: GPA tích lũy 0,00, tín chỉ tích lũy 0, có cảnh báo, không lỗi.
5) Không có môn nào: "Chưa có điểm", không cảnh báo, không lỗi.
```

### Prompt sửa GPA tích lũy

```
Sửa cách tính GPA tích lũy:
- GPA tích lũy = tổng (điểm hệ 4 x tín chỉ) / tổng tín chỉ của MỌI môn đã học, kể cả môn F (tính 0 điểm).
- Môn học lại hoặc cải thiện vẫn chỉ tính một lần, lấy điểm cao nhất.
- Tín chỉ tích lũy giữ nguyên: chỉ cộng các môn đã đạt.
Cập nhật unit test: trường hợp 1 (A 3 TC 8,7; B 2 TC 6,5; C 4 TC 3,5) phải ra GPA tích lũy 1,79 (Yếu), 5 tín chỉ tích lũy. Trường hợp 2 (học lại C được 7,2) vẫn là 3,12 (Khá), 9 tín chỉ.
Không thay đổi phần khác.
```

### Prompt 5

```
Hoàn thiện tab "Trang chủ" và rà soát toàn app. Giữ nguyên quy tắc tính điểm.

Trang chủ gồm:
- Lời chào và ngày hôm nay.
- Lịch học hôm nay, làm nổi buổi đang diễn ra hoặc sắp tới.
- 3 deadline chưa xong gần nhất.
- Thẻ GPA tích lũy, xếp loại, cảnh báo nếu có.
- Chạm vào mỗi khối thì chuyển sang tab tương ứng.

Rà soát: trạng thái trống có hướng dẫn, chữ không bị tràn trên màn hình nhỏ, bàn phím không che nút Lưu, xoay màn hình không mất dữ liệu đang nhập. Thêm biểu tượng ứng dụng đơn giản. Điền nội dung màn "Giới thiệu": Sổ tay sinh viên, tác giả Nguyễn Hữu Nhật Minh, MSSV K235480106097, lớp 59KMT.
Chạy lại unit test và sửa mọi lỗi build.
```

### Prompt 7

```
Viết README.md tiếng Việt cho dự án, chỉ mô tả những chức năng đã thực sự có trong code:
- Tên ứng dụng: Sổ tay sinh viên
- Ý tưởng, chức năng chính, công nghệ sử dụng
- Cách build bằng Android Studio
- Bảng quy đổi điểm đang dùng
- Tác giả: Nguyễn Hữu Nhật Minh, MSSV K235480106097, lớp 59KMT
```
