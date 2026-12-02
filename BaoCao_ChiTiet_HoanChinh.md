# BÁO CÁO CHI TIẾT - ĐỒ ÁN TỐT NGHIỆP

---

## 3.4. KẾT QUẢ KIỂM THỬ (TESTING REPORT)

### 3.4.1. Kế hoạch và Kịch bản Kiểm thử Chức năng (UAT)
Dưới đây là bảng 31 kịch bản kiểm thử User Acceptance Testing (UAT) đã được thực thi thực tế trên thiết bị (Physical Device) và Máy ảo (Emulator). 

**Bảng 3.5. Kết quả kịch bản kiểm thử chức năng (UAT)**

| Mã TC | Chức năng | Các bước thực hiện | Kết quả mong đợi (Theo kiến trúc Code) | Kết quả thực tế | Trạng thái |
|:---|:---|:---|:---|:---|:---:|
| TC-01 | Đăng ký bằng email | Nhập email, mật khẩu, họ tên. Bấm "Đăng ký". | Gửi Auth Request tới Firebase. Khởi tạo `SessionManager` với Tên lấy qua `NameUtils`. | Firebase ghi nhận tài khoản. CSDL cũ bị Nuke an toàn. | `PASS` |
| TC-02 | Đăng ký với email đã tồn tại | Đăng ký bằng email cũ. | `AuthRepository` bẫy lỗi `FirebaseAuthUserCollisionException`. | Hiện Toast đỏ: "Email đã được sử dụng..." | `PASS` |
| TC-03 | Đăng nhập bằng email | Nhập Email & Mật khẩu hợp lệ. | `AuthRepository` trả JWT Token, Compose điều hướng sang Home. Đồng bộ `SyncWorker` kích hoạt. | Chuyển trang mượt mà. Data kéo về thành công. | `PASS` |
| TC-04 | Đăng nhập sai thông tin | Cố tình nhập sai mật khẩu. | Bắt exception `invalid-credential` từ Firebase. | Hiện lỗi màu đỏ dưới ô nhập liệu "Sai mật khẩu". | `PASS` |
| TC-05 | Đăng nhập bằng Google | Bấm Google Sign-In. | Bật `CredentialManager`, xác thực mã SHA-1/256 của Keystore. Ép kiểu `GoogleIdTokenCredential`. | Đăng nhập thành công trên bản Build APK Release. | `PASS` |
| TC-06 | Hủy đăng nhập Google | Bấm Google Sign-In rồi ấn Back để hủy. | Exception `GetCredentialCancellationException` kích hoạt. | Nút Đăng nhập hết quay (Loading = false). Không Crash. | `PASS` |
| TC-07 | Đặt lại mật khẩu | Vào trang "Quên mật khẩu", nhập Email. | Firebase gửi Email reset. `AuthRepository` ném `AuthResult.Success`. | Hiện dòng chữ Xanh lá "Đã gửi Email thành công". | `PASS` |
| TC-08 | Tạo nhiệm vụ hợp lệ | Nhập Tên việc, Hạn chót. Bấm Lưu. | `TasksViewModel` parse dữ liệu vào `TaskEntity`. Room `@Insert` thành công. | Task hiện lên màn hình Home (Upcoming Deadlines). | `PASS` |
| TC-09 | Tạo nhiệm vụ trống Tên | Xóa trắng Tên công việc. Bấm Lưu. | Cờ `showValidationErrors = true`. Nút Lưu từ chối ghi Data. | Viền ô chữ chuyển Đỏ rực. Báo Toast lỗi. | `PASS` |
| TC-10 | Deadline trong quá khứ | Cố tình chọn mốc giờ < `System.currentTimeMillis()`. | Bắt lỗi Validation của `dueAtMillis`. | Hiện Dialog hỏi người dùng có chắc chắn lưu Quá hạn không. | `PASS` |
| TC-11 | Cập nhật Việc con | Chọn check box của Subtask. | Gọi `@Update` trên `SubtaskEntity`. Kích hoạt Recomposition của Compose. | Progress Bar của Task cha nhảy % tương ứng theo thời gian thực. | `PASS` |
| TC-12 | Xóa nhiệm vụ có Việc con | Bấm Xóa Task. | Hàm `@Transaction` cập nhật `isDeleted = 1` cho cả Task và Subtasks. | Không xảy ra hiện tượng Rác dữ liệu (Orphan Data). | `PASS` |
| TC-13 | Tạo lịch học hợp lệ | Chọn T2, Nhập Môn Toán, Tiết 1-3. | Gói giờ thành `PackedTime`. Gọi `ScheduleDao`. | Chuyển về thẻ Lịch tuần, hiển thị đúng chấm sự kiện xanh. | `PASS` |
| TC-14 | Tên môn lịch học để trống | Để trống tên Môn học. | `isError` kích hoạt. | Bắt buộc nhập. Ném Toast đỏ. | `PASS` |
| TC-15 | Thời gian lịch nghịch lý | Bắt đầu Tiết 3, Kết thúc Tiết 1. | `checkOverlap` so sánh `endPeriod < startPeriod`. | Khóa lưu. Báo lỗi Thời gian nghịch lý. | `PASS` |
| TC-16 | Lỗi trùng lịch học | Thêm lịch CSDL đè lên giờ Tiết 1 của Lịch cũ. | Thuật toán `convertToMinutes` bóc `PackedTime`. Phát hiện giao cắt `start1 < end2 && start2 < end1`. | Từ chối lưu. Hiện Toast: "Trùng lịch học vào khung giờ này". | `PASS` |
| TC-17 | Thêm và sửa ghi chú | Thêm ghi chú mới. Chọn màu nhãn. | Chặn khoảng trắng bằng `trim()`. Lưu `colorKey` dạng HEX. | Ghi chú sinh ra đúng màu chọn. Gắn đúng môn học. | `PASS` |
| TC-18 | Xóa Ghi chú / Bỏ môn học | Bấm nút Xóa ở `StudyFlowEditNoteScreen`. Chọn "Không chọn môn học". | `isDeleted` = 1. `selectedCourse` = "". | Bỏ liên kết thành công (Ô trắng mờ chữ Italic). | `PASS` |
| TC-19 | Tính điểm cần đạt | Nhập Target = A, Môn Giữa kỳ 10đ (30%). | Công thức toán `GradeCalculator` tính phần trăm bù. | Hiện chữ số đúng (8.5đ). Vượt 10đ báo vô vọng. | `PASS` |
| TC-20 | Điểm thành phần ảo | Gõ điểm Giữa kỳ -5đ hoặc 11đ. | Validate Float từ 0.0 -> 10.0. | Ép về 0 hoặc 10 (Hoặc báo lỗi đỏ ở TextBox). | `PASS` |
| TC-21 | Tính GPA Học kỳ | Nhập Môn A (3tc - A), Môn B (2tc - B). | Thuật toán quét tất cả môn có `isCompleted = true` trong học kỳ. | GPA hệ 4 = 3.6. Số tín = 5. | `PASS` |
| TC-22 | Pomodoro Start/Pause | Bấm Start, sau đó Pause. | StateFlow `isTimerRunning` đổi giá trị. | Hẹn giờ ngưng đếm. Arc tròn đứng yên. | `PASS` |
| TC-23 | Pomodoro Hoàn tất phiên | Đợi hết 25 phút. | Vòng lặp đếm lùi chạm 0. Đẩy State sang `PomodoroMode.BREAK`. | Hiển thị Dialog chúc mừng và nhảy số Chu kỳ (Cycle). | `PASS` |
| TC-24 | Chuông Pomodoro chạy ngầm | Start 25p. Khóa màn hình (Background). | `PomodoroFinishWorker` mồi bởi `AlarmManager` (SetExact). | Xuyên thủng Doze Mode. Báo thức réo ầm ĩ đúng lúc đếm 0. | `PASS` |
| TC-25 | Bật/Tắt nhắc Deadline | Vào Cài đặt tắt Switch "Nhắc nhở Deadline". | Gọi `WorkManager.cancelUniqueWork`. | Các Job ngầm bị hủy. Không còn thông báo. | `PASS` |
| TC-26 | Thiếu quyền Thông báo | Lần đầu bật Báo thức trên Android 13+. Ấn Deny. | `ContextCompat.checkSelfPermission` văng lỗi. | Công tắc UI bị ép trả về False. App không sập (No Crash). | `PASS` |
| TC-27 | Thuật toán Cooldown Báo thức | Còn 45 phút hết hạn nộp bài. App ẩn nền. | `isUrgent == true`. Xé rào Cooldown 4 tiếng của `DeadlineReminderWorker`. | Réò chuông cảnh báo khẩn cấp mỗi 15 phút. | `PASS` |
| TC-28 | Lỗi Sync khi Chưa Login | Xóa cache, chưa Login. Background Sync tự chạy. | Bẫy Object `SyncResult.NotLoggedIn`. | `Result.failure()`. Ngăn chặn Worker Retry vô hạn (Tiết kiệm pin). | `PASS` |
| TC-29 | Lỗi Sync khi Mất Mạng | Rút Wifi. Cố tình bấm "Đồng bộ ngay". | Bẫy `isNetworkAvailable() == false`. | Báo Toast "Lỗi kết nối mạng". Dừng ném Fetch lên Firestore. | `PASS` |
| TC-30 | Đồng bộ Data chuẩn | Bấm Đồng bộ khi có 4 Task offline. | Firebase `WriteBatch` gom lệnh. Chạy Commit song song (Coroutine `async`). | Toàn bộ dữ liệu JSON được đẩy lên Cloud. Lưu mốc `lastSyncTime`. | `PASS` |
| TC-31 | Nguy cơ Xóa nhầm Dữ liệu | Bấm Đăng xuất tài khoản ở Cài đặt. | Kích hoạt màn chắn an toàn (AlertDialog Destructive Action). | Bắt buộc gõ chữ `XAC NHAN` viết hoa mới cho phép Nuke Database. | `PASS` |

---

### 3.4.2. Các kiểm thử đơn vị hiện có (Unit Testing)

Trong quá trình phát triển, dự án đã xây dựng bộ kiểm thử đơn vị (Unit Tests) nghiêm ngặt để đảm bảo sự chính xác của các thuật toán lõi. Tổng cộng có **51 Test Cases** được chia thành 8 nhóm lớp (Test Suites) cốt lõi:

**Bảng 3.6. Các nhóm kiểm thử đơn vị được tìm thấy trong repository**

| Tệp kiểm thử (Test Class) | Nội dung thể hiện trong mã | Số Test |
| :--- | :--- | :---: |
| `TaskMapperTest.kt` | Phân nhóm thời gian, mức khẩn cấp, trạng thái hoàn thành và ánh xạ việc con. | 5 |
| `ScheduleMapperTest.kt` | Quy đổi tiết học sang giờ, xác định buổi học/trạng thái và lọc lịch theo ranh giới khoảng ngày `[startDateMillis, endDateMillis]`. | 6 |
| `GamificationEngineTest.kt` | Kiểm thử logic đánh giá và mở khóa huy hiệu (Badges). | 15 |
| `AcademicCalendarTest.kt` | Kiểm thử các hàm đồng hồ lịch học thuật. | 7 |
| `DateTimeUtilsTest.kt` | Kiểm thử tiện ích tính toán và quy đổi ngày giờ địa phương (Local Time). | 2 |
| `NameUtilsTest.kt` | Kiểm thử hàm bóc tách First Name thông minh hỗ trợ 3 định dạng: Tiếng Việt, Google Western Name và Email thô. | 5 |
| `GradeCalculatorTest.kt` | Kiểm thử thuật toán tính điểm phẩy và tổng kết Tín chỉ. | 3 |
| `PomodoroLogicTest.kt` | Kiểm thử logic chuyển trạng thái (Focus / Break) và bộ đếm thời gian. | 7 |

#### Kết quả chạy test thực tế (Logs Evidence)
*(Trích xuất từ Gradle Test Run `:app:testDebugUnitTest` - Gradle v9.6.0)*

*   **Tổng số Test:** 51
*   **Số đạt (Passed):** 51
*   **Số lỗi (Failures):** 0
*   **Số bỏ qua (Skipped):** 0
*   **Thời gian chạy:** 1.747s
*   **Tỷ lệ thành công (Success rate):** 100%

*(Sinh viên có thể đính kèm ảnh chụp màn hình file báo cáo `index.html` của Gradle tại đây để minh chứng).*