package vn.edu.vhu.ltdd.a11dialog;

import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Lab A11 — nâng cấp app A9 bằng Options menu, Context menu, AlertDialog tự thiết kế,
 * Toast, Snackbar Hoàn tác, và 4 bài nâng cao:
 *   NC1 SearchView lọc danh sách khi gõ
 *   NC2 Dialog chọn mức giá bằng setSingleChoiceItems
 *   NC3 Dùng MaterialAlertDialogBuilder (Material 3) thay AlertDialog.Builder
 *   NC4 BottomSheetDialog thay context menu (bật/tắt trong menu ba chấm)
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "A11_231A290104";

    private static final int MUC_GIA_TAT_CA = 0;

    /** Để Snackbar đủ lâu cho người dùng đọc và bấm HOÀN TÁC (LENGTH_LONG mặc định chỉ ~2,75 giây). */
    private static final int THOI_GIAN_HOAN_TAC_MS = 6000;

    /** Nguồn dữ liệu đầy đủ — mọi thao tác thêm/sửa/xóa/sắp xếp đều áp dụng lên danh sách này. */
    private final List<MonAn> tatCa = new ArrayList<>();
    /** Danh sách đang hiển thị = tatCa sau khi áp dụng bộ lọc tìm kiếm (NC1) và mức giá (NC2). */
    private final List<MonAn> danhSach = new ArrayList<>();

    private MonAnAdapter adapter;
    private ListView lvMonAn;
    private TextView tvTrong, tvCheDo;
    private SearchView searchView;

    private String truyVan = "";
    private int mucGia = MUC_GIA_TAT_CA;
    private boolean dungBottomSheet = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        lvMonAn = findViewById(R.id.lvMonAn);
        tvTrong = findViewById(R.id.tvTrong);
        tvCheDo = findViewById(R.id.tvCheDo);

        taoDuLieuMau();
        adapter = new MonAnAdapter(this, danhSach);
        lvMonAn.setAdapter(adapter);

        // Hiển thị view thông báo khi danh sách đang hiển thị rỗng
        lvMonAn.setEmptyView(tvTrong);

        // Đăng ký context menu: từ đây, giữ lâu một dòng sẽ mở menu ngữ cảnh (chế độ mặc định)
        registerForContextMenu(lvMonAn);

        lvMonAn.setOnItemClickListener((parent, view, position, id) ->
                hienChiTiet(danhSach.get(position)));

        // NC4: chỉ nuốt sự kiện giữ lâu khi đang bật BottomSheet; trả false để context menu hoạt động
        lvMonAn.setOnItemLongClickListener((parent, view, position, id) -> {
            if (!dungBottomSheet) return false;
            hienBottomSheet(position);
            return true;
        });

        locVaHienThi();
        Log.d(TAG, "MainActivity onCreate: tatCa=" + tatCa.size() + ", hienThi=" + danhSach.size()
                + ", bottomSheet=" + dungBottomSheet);
    }

    private void taoDuLieuMau() {
        tatCa.add(new MonAn("Phở bò tái", "Nước dùng ninh xương 8 giờ", 45000, R.drawable.mon1));
        tatCa.add(new MonAn("Bún chả Hà Nội", "Chả nướng than hoa", 50000, R.drawable.mon2));
        tatCa.add(new MonAn("Cơm tấm sườn", "Sườn nướng mật ong", 40000, R.drawable.mon3));
        tatCa.add(new MonAn("Bánh mì thịt nguội", "Pate nhà làm", 25000, R.drawable.mon4));
        tatCa.add(new MonAn("Trà đào cam sả", "Mát lạnh, ít đường", 30000, R.drawable.mon5));
    }

    // ===================================================================
    // TÌM KIẾM (NC1) + LỌC GIÁ (NC2) → danh sách hiển thị
    // ===================================================================

    private boolean khopMucGia(int gia) {
        switch (mucGia) {
            case 1: return gia < 30000;                              // Dưới 30.000 đ
            case 2: return gia >= 30000 && gia <= 45000;             // 30.000 – 45.000 đ
            case 3: return gia > 45000;                              // Trên 45.000 đ
            default: return true;                                    // Mọi mức giá
        }
    }

    /** Dựng lại danhSach từ tatCa theo truy vấn tìm kiếm và mức giá đang chọn. */
    private void locVaHienThi() {
        String q = truyVan == null ? "" : truyVan.trim().toLowerCase(Locale.ROOT);
        danhSach.clear();
        for (MonAn mon : tatCa) {
            boolean khopTen = q.isEmpty()
                    || mon.getTen().toLowerCase(Locale.ROOT).contains(q)
                    || mon.getMoTa().toLowerCase(Locale.ROOT).contains(q);
            if (khopTen && khopMucGia(mon.getGia())) {
                danhSach.add(mon);
            }
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        if (tvTrong != null) {
            tvTrong.setText(tatCa.isEmpty() ? R.string.danh_sach_trong : R.string.khong_tim_thay);
        }
        Log.d(TAG, "locVaHienThi: tatCa=" + tatCa.size() + ", hienThi=" + danhSach.size()
                + ", truyVan='" + q + "', mucGia=" + mucGia);
    }

    // ===================================================================
    // 1. OPTIONS MENU — menu của cả màn hình, nằm trên thanh tiêu đề
    // ===================================================================

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        // NC1: SearchView lấy từ actionViewClass trong menu_main.xml
        MenuItem itemTim = menu.findItem(R.id.action_tim_kiem);
        if (itemTim != null) {
            searchView = (SearchView) itemTim.getActionView();
            if (searchView != null) {
                searchView.setQueryHint(getString(R.string.hint_tim_kiem));
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        searchView.clearFocus();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        truyVan = newText == null ? "" : newText;
                        Log.d(TAG, "SearchView onQueryTextChange: '" + truyVan + "'");
                        locVaHienThi();
                        return true;
                    }
                });
            }
            // Khi thu gọn ô tìm kiếm thì xóa bộ lọc tìm kiếm để danh sách trở lại đầy đủ
            itemTim.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
                @Override
                public boolean onMenuItemActionExpand(@NonNull MenuItem item) { return true; }

                @Override
                public boolean onMenuItemActionCollapse(@NonNull MenuItem item) {
                    if (searchView != null) searchView.setQuery("", false);
                    return true;
                }
            });
        }

        MenuItem itemBottomSheet = menu.findItem(R.id.action_bottom_sheet);
        if (itemBottomSheet != null) itemBottomSheet.setChecked(dungBottomSheet);

        return true;    // true = hiện menu; trả false thì menu không xuất hiện
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        // Dùng if–else, KHÔNG dùng switch: từ AGP 8, R.id không còn là hằng số biên dịch
        if (id == R.id.action_them) {
            Log.d(TAG, "Menu: Thêm món");
            hienDialogThemSua(-1);
            return true;
        } else if (id == R.id.action_sap_xep_ten) {
            // Collator tiếng Việt: "Trà đào" đứng trước "Trà xanh" đúng thứ tự bảng chữ cái Việt
            // (Comparator.comparing(MonAn::getTen) so theo mã Unicode sẽ xếp "Trà xanh" trước).
            Collator collatorVi = Collator.getInstance(new Locale("vi", "VN"));
            Collections.sort(tatCa, (a, b) -> collatorVi.compare(a.getTen(), b.getTen()));
            locVaHienThi();
            Toast.makeText(this, R.string.da_sap_xep_ten, Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Menu: Sắp xếp theo tên (Collator vi_VN) → " + tenCacMon());
            return true;
        } else if (id == R.id.action_sap_xep_gia) {
            Collections.sort(tatCa, (a, b) -> Integer.compare(a.getGia(), b.getGia()));
            locVaHienThi();
            Toast.makeText(this, R.string.da_sap_xep_gia, Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Menu: Sắp xếp theo giá → " + tenCacMon());
            return true;
        } else if (id == R.id.action_xoa_het) {
            xacNhanXoaHet();
            return true;
        } else if (id == R.id.action_loc_gia) {
            Log.d(TAG, "Menu: Lọc theo mức giá (NC2)");
            hienDialogLocGia();
            return true;
        } else if (id == R.id.action_bottom_sheet) {
            dungBottomSheet = !dungBottomSheet;
            item.setChecked(dungBottomSheet);
            tvCheDo.setText(dungBottomSheet ? R.string.che_do_bottom_sheet : R.string.che_do_context);
            Toast.makeText(this,
                    dungBottomSheet ? R.string.da_bat_bottom_sheet : R.string.da_tat_bottom_sheet,
                    Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Menu: BottomSheet mode = " + dungBottomSheet);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private String tenCacMon() {
        StringBuilder sb = new StringBuilder();
        for (MonAn mon : danhSach) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append(mon.getTen());
        }
        return sb.toString();
    }

    // ===================================================================
    // 2. CONTEXT MENU — menu của MỘT dòng, mở bằng cách giữ lâu
    // ===================================================================

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, v, info);
        if (v.getId() == R.id.lvMonAn && info instanceof AdapterView.AdapterContextMenuInfo) {
            AdapterView.AdapterContextMenuInfo i = (AdapterView.AdapterContextMenuInfo) info;
            if (i.position < 0 || i.position >= danhSach.size()) return;
            MonAn mon = danhSach.get(i.position);
            menu.setHeaderTitle(mon.getTen());
            getMenuInflater().inflate(R.menu.menu_context, menu);
            Log.d(TAG, "onCreateContextMenu: viTri=" + i.position + ", tieuDe='" + mon.getTen() + "'");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        // Vị trí dòng được giữ lâu nằm trong ContextMenuInfo, không phải trong item
        ContextMenu.ContextMenuInfo raw = item.getMenuInfo();
        if (!(raw instanceof AdapterView.AdapterContextMenuInfo)) {
            return super.onContextItemSelected(item);
        }
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) raw;
        int viTri = info.position;
        if (viTri < 0 || viTri >= danhSach.size()) {
            return super.onContextItemSelected(item);
        }

        int id = item.getItemId();
        Log.d(TAG, "onContextItemSelected: '" + item.getTitle() + "' tại viTri=" + viTri
                + " (" + danhSach.get(viTri).getTen() + ")");
        if (id == R.id.ctx_sua) {
            hienDialogThemSua(viTri);
            return true;
        } else if (id == R.id.ctx_xoa) {
            xacNhanXoaMot(viTri);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // ===================================================================
    // 3. DIALOG (NC3: MaterialAlertDialogBuilder thay cho AlertDialog.Builder)
    // ===================================================================

    /** Hộp thoại thông báo đơn giản: chỉ có nội dung và một nút Đóng. */
    private void hienChiTiet(MonAn mon) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(mon.getTen())
                .setMessage(getString(R.string.chi_tiet_format,
                        mon.getMoTa(), MonAn.dinhDangGia(mon.getGia())))
                .setPositiveButton(R.string.dong, null)   // null = chỉ đóng hộp thoại
                .show();
        Log.d(TAG, "hienChiTiet: " + mon.getTen());
    }

    /** Hộp thoại xác nhận: việc xóa chỉ xảy ra khi người dùng bấm Xóa. */
    private void xacNhanXoaMot(int viTri) {
        if (viTri < 0 || viTri >= danhSach.size()) return;
        MonAn mon = danhSach.get(viTri);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.xac_nhan_xoa)
                .setMessage(getString(R.string.hoi_xoa, mon.getTen()))
                .setPositiveButton(R.string.xoa, (d, w) -> xoaCoHoanTac(viTri))
                .setNegativeButton(R.string.huy, (d, w) -> Log.d(TAG, "Hủy xóa: giữ nguyên " + mon.getTen()))
                .show();
        Log.d(TAG, "xacNhanXoaMot: hỏi xóa viTri=" + viTri + ", mon='" + mon.getTen() + "'");
    }

    private void xacNhanXoaHet() {
        if (tatCa.isEmpty()) {
            Toast.makeText(this, R.string.danh_sach_trong, Toast.LENGTH_SHORT).show();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.xac_nhan_xoa)
                .setMessage(getString(R.string.hoi_xoa_het, tatCa.size()))
                .setPositiveButton(R.string.xoa_het, (d, w) -> {
                    List<MonAn> banSaoLuu = new ArrayList<>(tatCa);
                    int soLuong = tatCa.size();
                    tatCa.clear();
                    locVaHienThi();
                    Log.d(TAG, "Đã xóa hết " + soLuong + " món");
                    Snackbar.make(findViewById(R.id.main), R.string.da_xoa_het, Snackbar.LENGTH_LONG)
                            .setDuration(THOI_GIAN_HOAN_TAC_MS)
                            .setAction(R.string.hoan_tac, v -> {
                                tatCa.addAll(banSaoLuu);
                                locVaHienThi();
                                Log.d(TAG, "Hoàn tác xóa hết: khôi phục " + soLuong + " món");
                            })
                            .show();
                })
                .setNegativeButton(R.string.huy, null)
                .show();
        Log.d(TAG, "xacNhanXoaHet: hỏi xóa " + tatCa.size() + " món");
    }

    /** Xóa một món nhưng cho phép hoàn tác trong vài giây. */
    private void xoaCoHoanTac(int viTri) {
        if (viTri < 0 || viTri >= danhSach.size()) return;
        MonAn daXoa = danhSach.get(viTri);
        int viTriTrongTatCa = tatCa.indexOf(daXoa);
        danhSach.remove(viTri);
        if (viTriTrongTatCa >= 0) tatCa.remove(viTriTrongTatCa);
        adapter.notifyDataSetChanged();
        Log.d(TAG, "Đã xóa '" + daXoa.getTen() + "' tại viTri=" + viTri
                + " (trong tatCa=" + viTriTrongTatCa + "), còn " + danhSach.size() + " món");

        Snackbar.make(findViewById(R.id.main), getString(R.string.da_xoa, daXoa.getTen()),
                        Snackbar.LENGTH_LONG)
                .setDuration(THOI_GIAN_HOAN_TAC_MS)
                .setAction(R.string.hoan_tac, v -> {
                    // Trả về đúng vị trí cũ ở cả danh sách gốc lẫn danh sách đang hiển thị
                    if (viTriTrongTatCa >= 0 && viTriTrongTatCa <= tatCa.size()) {
                        tatCa.add(viTriTrongTatCa, daXoa);
                    } else {
                        tatCa.add(daXoa);
                    }
                    danhSach.add(Math.min(viTri, danhSach.size()), daXoa);
                    adapter.notifyDataSetChanged();
                    if (viTri >= 0 && viTri < danhSach.size()) lvMonAn.smoothScrollToPosition(viTri);
                    Log.d(TAG, "Hoàn tác: thêm lại '" + daXoa.getTen() + "' tại viTri=" + viTri);
                })
                .show();
    }

    /**
     * Hộp thoại tự thiết kế: dùng setView để nhét một layout riêng vào.
     * viTri == -1 nghĩa là thêm mới, ngược lại là sửa món tại vị trí đó.
     */
    private void hienDialogThemSua(int viTri) {
        final boolean themMoi = (viTri < 0);
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_mon_an, null, false);
        EditText edtTen = v.findViewById(R.id.edtTen);
        EditText edtMoTa = v.findViewById(R.id.edtMoTa);
        EditText edtGia = v.findViewById(R.id.edtGia);

        if (!themMoi) {
            MonAn mon = danhSach.get(viTri);
            edtTen.setText(mon.getTen());
            edtMoTa.setText(mon.getMoTa());
            edtGia.setText(String.valueOf(mon.getGia()));
            edtTen.setSelection(edtTen.getText().length());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(themMoi ? R.string.them_mon : R.string.sua_mon)
                .setView(v)
                .setPositiveButton(R.string.luu, null)   // gán null rồi ghi đè ở dưới
                .setNegativeButton(R.string.huy, null)
                .create();

        dialog.show();

        // Mẹo quan trọng: gán lại OnClickListener SAU khi show() thì hộp thoại
        // sẽ KHÔNG tự đóng khi dữ liệu nhập chưa hợp lệ.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(btn -> {
            String ten = edtTen.getText().toString().trim();
            String moTa = edtMoTa.getText().toString().trim();
            String giaStr = edtGia.getText().toString().trim();

            if (ten.isEmpty()) {
                edtTen.setError(getString(R.string.err_ten));
                edtTen.requestFocus();
                Log.d(TAG, "Validate dialog: thiếu tên → KHÔNG đóng hộp thoại");
                return;      // không đóng hộp thoại
            }
            int gia;
            try {
                gia = Integer.parseInt(giaStr);
            } catch (NumberFormatException e) {
                edtGia.setError(getString(R.string.err_gia));
                edtGia.requestFocus();
                Log.d(TAG, "Validate dialog: giá không phải số → KHÔNG đóng hộp thoại");
                return;
            }
            if (gia <= 0) {
                edtGia.setError(getString(R.string.err_gia_duong));
                edtGia.requestFocus();
                Log.d(TAG, "Validate dialog: giá <= 0 → KHÔNG đóng hộp thoại");
                return;
            }

            if (themMoi) {
                tatCa.add(0, new MonAn(ten, moTa, gia, R.drawable.mon1));
            } else {
                MonAn mon = danhSach.get(viTri);
                mon.setTen(ten);
                mon.setMoTa(moTa);
                mon.setGia(gia);
            }
            locVaHienThi();
            dialog.dismiss();   // tự tay đóng khi mọi thứ đã hợp lệ
            Toast.makeText(this, themMoi ? R.string.da_them : R.string.da_sua,
                    Toast.LENGTH_SHORT).show();
            Log.d(TAG, (themMoi ? "Đã thêm món: '" : "Đã sửa món: '") + ten + "', giá=" + gia);
        });

        Log.d(TAG, "Mở dialog " + (themMoi ? "Thêm món" : "Sửa món tại viTri=" + viTri));
    }

    // ===================================================================
    // 4. NC2 — hộp thoại chọn mức giá bằng setSingleChoiceItems
    // ===================================================================

    private void hienDialogLocGia() {
        final String[] muc = {
                getString(R.string.muc_gia_0),
                getString(R.string.muc_gia_1),
                getString(R.string.muc_gia_2),
                getString(R.string.muc_gia_3)
        };
        final int[] chon = { mucGia };

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.loc_gia_tieu_de)
                .setSingleChoiceItems(muc, mucGia, (d, which) -> {
                    chon[0] = which;
                    Log.d(TAG, "Chọn mức giá: " + which + " – " + muc[which]);
                })
                .setPositiveButton(R.string.ap_dung, (d, w) -> {
                    mucGia = chon[0];
                    locVaHienThi();
                    Toast.makeText(this,
                            getString(R.string.da_loc_gia, muc[mucGia], danhSach.size()),
                            Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Áp dụng lọc giá: mucGia=" + mucGia + ", soMon=" + danhSach.size());
                })
                .setNegativeButton(R.string.huy, null)
                .show();
    }

    // ===================================================================
    // 5. NC4 — BottomSheetDialog thay context menu
    // ===================================================================

    private void hienBottomSheet(int viTri) {
        if (viTri < 0 || viTri >= danhSach.size()) return;
        MonAn mon = danhSach.get(viTri);

        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View v = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_dong_tac, null, false);
        sheet.setContentView(v);

        TextView tvTen = v.findViewById(R.id.tvTenBottom);
        tvTen.setText(mon.getTen());

        v.findViewById(R.id.rowSua).setOnClickListener(x -> {
            sheet.dismiss();
            hienDialogThemSua(viTri);
        });
        v.findViewById(R.id.rowXoa).setOnClickListener(x -> {
            sheet.dismiss();
            xacNhanXoaMot(viTri);
        });
        v.findViewById(R.id.rowDong).setOnClickListener(x -> sheet.dismiss());

        sheet.show();
        Log.d(TAG, "BottomSheet mở cho viTri=" + viTri + ", mon='" + mon.getTen() + "'");
    }
}
