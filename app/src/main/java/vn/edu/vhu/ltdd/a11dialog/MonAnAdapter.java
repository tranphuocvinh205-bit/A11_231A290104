package vn.edu.vhu.ltdd.a11dialog;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

/**
 * Adapter của ListView thực đơn — giữ nguyên từ Lab A9 (BaseAdapter + ViewHolder tự viết
 * bằng setTag/getTag), chỉ dùng lại cho danh sách đã lọc.
 */
public class MonAnAdapter extends BaseAdapter {

    private static class ViewHolder {
        ImageView imgAnh;
        TextView tvTen, tvMoTa, tvGia;
    }

    private final LayoutInflater inflater;
    private final List<MonAn> danhSach;

    public MonAnAdapter(Context context, List<MonAn> danhSach) {
        this.inflater = LayoutInflater.from(context);
        this.danhSach = danhSach;
    }

    @Override
    public int getCount() { return danhSach.size(); }

    @Override
    public Object getItem(int position) { return danhSach.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            // Tham số thứ 3 PHẢI LÀ FALSE để tránh crash
            convertView = inflater.inflate(R.layout.item_mon_an, parent, false);
            holder = new ViewHolder();
            holder.imgAnh = convertView.findViewById(R.id.imgAnh);
            holder.tvTen = convertView.findViewById(R.id.tvTen);
            holder.tvMoTa = convertView.findViewById(R.id.tvMoTa);
            holder.tvGia = convertView.findViewById(R.id.tvGia);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        // Gán dữ liệu nằm ngoài nhánh if để tránh lặp dữ liệu khi cuộn
        MonAn mon = danhSach.get(position);
        holder.imgAnh.setImageResource(mon.getAnhResId());
        holder.tvTen.setText(mon.getTen());
        holder.tvMoTa.setText(mon.getMoTa());
        holder.tvGia.setText(MonAn.dinhDangGia(mon.getGia()));

        return convertView;
    }
}
