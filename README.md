<div align="center">

# Lab A11 — Menu, Dialog &amp; Snackbar: Thực đơn có Menu và Hộp thoại

**INT4211 — Lập trình trên các thiết bị di động**
**Sinh viên:** Trần Phước Vinh — **MSSV:** 231A290104 — **Lớp:** CNTT – LTDD

</div>

## Giới thiệu

Ứng dụng Android **A11_231A290104** (Java + XML, package `vn.edu.vhu.ltdd.a11dialog`) nâng cấp app thực đơn của Lab A9 thành app **một màn hình** có đầy đủ menu, hộp thoại và phản hồi:

- **Options menu trên Toolbar:** nút **Thêm món** (dấu +) và **Tìm món** (kính lúp, SearchView của NC1) luôn hiện; menu ba chấm gồm **Sắp xếp theo tên**, **Sắp xếp theo giá**, **Lọc theo mức giá (NC2)**, **Xóa tất cả**, **BottomSheet (NC4)**.
- **Context menu (giữ lâu một dòng):** **Sửa** / **Xóa**, lấy đúng vị trí món qua `AdapterView.AdapterContextMenuInfo.position`; tiêu đề menu là tên món đang chọn.
- **Hộp thoại thêm/sửa món (dialog tùy biến):** nhập tên, mô tả, giá; kiểm tra dữ liệu ngay trong dialog — thiếu tên, giá không phải số hoặc ≤ 0 thì hiện lỗi và **không đóng hộp thoại** (dùng `setPositiveButton(..., null)` rồi gắn lại listener sau `show()`).
- **Hộp thoại xác nhận xóa:** `MaterialAlertDialogBuilder` hỏi rõ tên món (“Bạn có chắc muốn xóa "Cơm tấm sườn" khỏi thực đơn?”); **Xóa** thì xóa món và hiện Snackbar **HOÀN TÁC** (6 giây) khôi phục món về **đúng vị trí cũ**; **Hủy** thì giữ nguyên. Thao tác thêm/sửa/sắp xếp/lọc/bật-tắt BottomSheet đều có **Toast** xác nhận.
- **Xóa tất cả:** hỏi xác nhận số món, danh sách trống hiện thông báo “Thực đơn trống…” kèm Snackbar **HOÀN TÁC** khôi phục cả danh sách.
- **Sắp xếp:** theo tên dùng `Collator.getInstance(new Locale("vi", "VN"))` (đúng thứ tự tiếng Việt: Bánh mì, Bún chả, Cơm tấm, Phở bò, Trà đào, Trà xanh); theo giá tăng dần.

App đồng thời hoàn thành **cả 4 bài nâng cao** NC1–NC4:

| Bài | Nội dung | Minh chứng |
| --- | --- | --- |
| **NC1** | `SearchView` trên options menu (`app:actionViewClass`), lọc danh sách ngay khi gõ theo tên **hoặc** mô tả, không phân biệt hoa/thường; xóa hết truy vấn thì hiện lại đủ danh sách; có thông báo “Không tìm thấy món phù hợp” | `MainActivity` (lọc trong `locVaHienThi`), ảnh `NC1_*` |
| **NC2** | Hộp thoại **Lọc theo mức giá** dùng `setSingleChoiceItems`: Tất cả / Dưới 30.000 đ / 30.000–45.000 đ / Trên 45.000 đ; kết hợp được với tìm kiếm | `MainActivity.hienDialogLocGia` + `locVaHienThi`, ảnh `NC2_*` |
| **NC3** | **Toàn bộ** hộp thoại dùng `MaterialAlertDialogBuilder` (thêm/sửa, xác nhận xóa, xóa hết, chi tiết món, chọn mức giá) | `MainActivity`, ảnh `05`, `08a`, `10`, `15`, `NC2_*` |
| **NC4** | `BottomSheetDialog` thay context menu (Sửa / Xóa / Đóng) — **bật/tắt** bằng mục **BottomSheet (NC4)** trong menu ba chấm để context menu mặc định vẫn thử được; trạng thái đang bật hiện trên dòng `tvCheDo` | `MainActivity.hienBottomSheet`, ảnh `NC4_*` |

> Ghi chú NC3/NC4: hướng dẫn ghi “tất cả dialog dùng `MaterialAlertDialogBuilder`” và “thay context menu bằng BottomSheet”. Để không phá kịch bản context menu bắt buộc, NC4 được làm dạng **tùy chọn bật/tắt** (mặc định vẫn là context menu); khi bật, giữ lâu sẽ mở BottomSheet và mọi hộp thoại bên trong vẫn là Material.

## Công nghệ &amp; môi trường kiểm thử

| Hạng mục | Giá trị |
| --- | --- |
| Ngôn ngữ / package | Java 11 / `vn.edu.vhu.ltdd.a11dialog` |
| compileSdk / targetSdk / minSdk | 37 / 37 / 24 |
| Android Gradle Plugin / Gradle | 9.4.1 / 9.6.0 (Gradle Wrapper có sẵn) |
| Thư viện chính | `material:1.14.0`, `appcompat:1.8.0` (Toolbar + `MaterialAlertDialogBuilder` + `BottomSheetDialog` + `Snackbar`), `activity-ktx:1.13.0`, `constraintlayout:2.2.2` |
| Thiết bị kiểm thử | AVD Pixel 6 — API 35 (Android 15), 1080 × 2400, 420 dpi, x86_64 |
| IDE | Android Studio AI-261.26222.65.2614.16204760 (JBR OpenJDK 25.0.3) |

## Cấu trúc mã nguồn

```text
A11_231A290104/
├─ app/src/main/
│  ├─ java/vn/edu/vhu/ltdd/a11dialog/
│  │  ├─ MainActivity.java        # Toolbar + options menu, context menu, dialog thêm/sửa, xác nhận xóa,
│  │  │                           # Snackbar Hoàn tác, Toast, NC1 SearchView, NC2 lọc giá, NC4 BottomSheet
│  │  ├─ MonAn.java               # Đối tượng món ăn: tên, mô tả, giá, ảnh
│  │  └─ MonAnAdapter.java        # Adapter cho ListView (ảnh, tên, mô tả, giá)
│  ├─ res/
│  │  ├─ layout/                  # activity_main, item_mon_an, dialog_mon_an, bottom_sheet_dong_tac
│  │  ├─ menu/                    # menu_main.xml (options menu), menu_context.xml (Sửa/Xóa)
│  │  ├─ drawable/                # mon1..mon5.png (ảnh món), ic_them, ic_tim_kiem
│  │  └─ values/                  # strings.xml, colors.xml, themes.xml (+ values-night)
├─ docs/
│  ├─ BaoCao_LabA11_TranPhuocVinh_231A290104.docx / .pdf   # Báo cáo đầy đủ (35 trang)
│  ├─ A11_231A290104_demo.mp4     # Video demo (79 giây, 720 × 1720)
│  ├─ logcat_A11_231A290104.txt   # Logcat phiên chạy end-to-end (45 dòng)
│  └─ screenshots/                # 29 ảnh minh chứng (01–17, 08a/08b, 07a/07b, NC1–NC4)
├─ gradle/libs.versions.toml
├─ build.gradle.kts / settings.gradle.kts
└─ README.md
```

## Cách build &amp; chạy

1. Mở thư mục `A11_231A290104` bằng Android Studio, để Gradle tự đồng bộ (hoặc chạy `gradlew.bat assembleDebug`).
2. Bật một AVD (đã kiểm thử với Pixel 6 API 35) rồi bấm **Run**.
3. Hoặc build &amp; cài bằng dòng lệnh:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n vn.edu.vhu.ltdd.a11dialog/.MainActivity
adb logcat -s A11_231A290104:D
```

> Lưu ý khi chạy AVD trong môi trường không có màn hình đồ họa: có thể khởi động emulator với `-no-window -gpu swiftshader_indirect` (xem phụ lục xử lý sự cố trong báo cáo).

## Kết quả kiểm thử (8 kịch bản)

| # | Thao tác | Kết quả quan sát |
| --- | --- | --- |
| 1 | Mở app | 5 món mẫu hiển thị đủ ảnh, tên, mô tả, giá; dòng hướng dẫn và chế độ “Giữ lâu: Context menu (mặc định)”; log `MainActivity onCreate: tatCa=5, hienThi=5, bottomSheet=false` |
| 2 | Bấm menu ba chấm → **Sắp xếp theo giá** (và **theo tên**) | Giá tăng dần 25k → 30k → 40k → 45k → 50k; theo tên đúng thứ tự tiếng Việt; Toast xác nhận |
| 3 | Giữ lâu “Cơm tấm sườn” → **Sửa** → nhập tên trống → **Lưu** | Context menu tiêu đề “Cơm tấm sườn”; dialog Sửa mở; lỗi “Chưa nhập tên món” hiện ngay dưới ô nhập, **hộp thoại không đóng**; nhập hợp lệ → cập nhật và Toast “Đã cập nhật món” |
| 4 | Giữ lâu “Cơm tấm sườn” → **Xóa** → **Hủy** | Hộp thoại xác nhận nêu đúng tên món; bấm Hủy: món vẫn còn nguyên |
| 5 | Lặp lại → **Xóa** → **Xóa** | Món bị xóa khỏi danh sách (còn 4), Snackbar “Đã xóa Cơm tấm sườn” + nút **HOÀN TÁC**; log `viTri=2 (trong tatCa=2), còn 4 món` |
| 6 | Bấm **HOÀN TÁC** trên Snackbar | “Cơm tấm sườn” quay lại **đúng vị trí cũ** (giữa Bún chả và Bánh mì), không bị xuống cuối; log `Hoàn tác: thêm lại 'Cơm tấm sườn' tại viTri=2` |
| 7 | **Thêm món** → bỏ trống tên → **Lưu**; nhập đủ → **Lưu** | Thiếu tên: báo lỗi, không đóng; nhập “Trà xanh matcha”, 35000: thêm vào đầu danh sách, Toast “Đã thêm món”, tổng 6 món |
| 8 | Menu ba chấm → **Xóa tất cả** → xác nhận; rồi **HOÀN TÁC** | Hỏi “Xóa toàn bộ 6 món…?”; đồng ý → danh sách trống + thông báo “Thực đơn trống…” + Snackbar Hoàn tác; bấm Hoàn tác → khôi phục đủ 6 món; log `Xóa hết 6 món` / `khôi phục 6 món` |

Kết quả NC1–NC4 (chi tiết trong báo cáo):

| Bài | Thao tác | Kết quả |
| --- | --- | --- |
| NC1 | Bấm kính lúp, gõ `t` → `tr` → xóa trắng | `t`: 5 món chứa “t”; `tr`: còn 1 món (Trà đào cam sả); xóa trắng: hiện lại đủ 5; gõ chuỗi không khớp: “Không tìm thấy món phù hợp” |
| NC2 | **Lọc theo mức giá** → “Trên 45.000 đ” → “Tất cả mức giá” | Radio chọn đúng mức; danh sách còn 1 món (Bún chả Hà Nội 50k); về “Tất cả” hiện lại 5 món |
| NC4 | Bật **BottomSheet (NC4)** → giữ lâu “Cơm tấm sườn” → **Xóa** → **Hủy**; tắt lại | BottomSheet hiện tên món + Sửa/Xóa/Đóng; xóa vẫn hỏi xác nhận và Hủy thì giữ nguyên; tắt chế độ → giữ lâu mở lại context menu |

## Ảnh minh chứng tiêu biểu

| ![](docs/screenshots/01_mo_app.png) | ![](docs/screenshots/02_menu_ba_cham.png) | ![](docs/screenshots/04_context_menu.png) | ![](docs/screenshots/05_xac_nhan_xoa.png) |
| :---: | :---: | :---: | :---: |
| Mở app — 5 món mẫu | Menu ba chấm | Context menu Sửa/Xóa | Xác nhận xóa có tên món |
| ![](docs/screenshots/07a_da_xoa_snackbar.png) | ![](docs/screenshots/07b_hoan_tac_vi_tri_cu.png) | ![](docs/screenshots/11_them_mon_loi_ten.png) | ![](docs/screenshots/08b_loi_ten_khong_dong.png) |
| Snackbar Hoàn tác | Hoàn tác về đúng vị trí cũ | Thêm món — lỗi thiếu tên | Sửa món — lỗi không đóng |
| ![](docs/screenshots/NC1_searchview_loc_tr.png) | ![](docs/screenshots/NC2_dialog_da_chon.png) | ![](docs/screenshots/NC4_bottom_sheet_dong_tac.png) | ![](docs/screenshots/16_xoa_het_empty_snackbar.png) |
| NC1: SearchView lọc “tr” | NC2: chọn mức giá | NC4: BottomSheet thao tác | Xóa hết — danh sách trống |

Toàn bộ 29 ảnh nằm trong [`docs/screenshots/`](docs/screenshots/).

## Minh chứng &amp; báo cáo

- **Báo cáo đầy đủ (Word/PDF, 35 trang):** [`docs/BaoCao_LabA11_TranPhuocVinh_231A290104.docx`](docs/BaoCao_LabA11_TranPhuocVinh_231A290104.docx) · [`docs/BaoCao_LabA11_TranPhuocVinh_231A290104.pdf`](docs/BaoCao_LabA11_TranPhuocVinh_231A290104.pdf) — gồm Checkpoint 1–4, bảng 8 kịch bản kèm ảnh, bảng phân tích, 3 câu hỏi phân tích, mô tả NC1–NC4, câu hỏi ôn tập, phụ lục logcat (45 dòng) và xử lý sự cố.
- **Video demo (79 giây, 22 cảnh):** [`docs/A11_231A290104_demo.mp4`](docs/A11_231A290104_demo.mp4) — dựng từ chính 29 ảnh chụp màn hình thật của app (mỗi cảnh thao tác 3,6 giây + phụ đề tiếng Việt), trình bày dạng slideshow vì máy ảo headless chỉ quay được 5–7 hình/giây bằng `adb shell screenrecord`.
- **Logcat:** [`docs/logcat_A11_231A290104.txt`](docs/logcat_A11_231A290104.txt) — 45 dòng log của một phiên chạy end-to-end (tag `A11_231A290104`).

## Tham khảo

- Hướng dẫn thực hành Lab A11 — INT4211, Khoa CNTT, Đại học Văn Hiến.
- Mã nguồn app Lab A9 (nền tảng danh sách món ăn).
- Tài liệu Android Developers: Menus (options menu, context menu), Dialogs, `SearchView`, `Snackbar`; Material Components for Android: `MaterialAlertDialogBuilder`, `BottomSheetDialog`.
