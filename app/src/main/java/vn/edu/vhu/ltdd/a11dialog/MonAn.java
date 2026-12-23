package vn.edu.vhu.ltdd.a11dialog;

/**
 * Một món ăn trong thực đơn (kế thừa nguyên vẹn từ Lab A9, bổ sung setter cho chức năng Sửa).
 */
public class MonAn {
    private String ten;
    private String moTa;
    private int gia;        // Dùng int cho tiền tệ để tránh sai số làm tròn của double
    private int anhResId;   // R.drawable.xxx

    public MonAn(String ten, String moTa, int gia, int anhResId) {
        this.ten = ten;
        this.moTa = moTa;
        this.gia = gia;
        this.anhResId = anhResId;
    }

    public String getTen() { return ten; }
    public String getMoTa() { return moTa; }
    public int getGia() { return gia; }
    public int getAnhResId() { return anhResId; }

    public void setTen(String ten) { this.ten = ten; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public void setGia(int gia) { this.gia = gia; }

    /** Định dạng tiền tệ: 45000 -> "45.000 đ". */
    public static String dinhDangGia(int gia) {
        String s = String.valueOf(gia);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            if (i > 0 && (s.length() - i) % 3 == 0) sb.append('.');
            sb.append(s.charAt(i));
        }
        return sb + " đ";
    }
}
