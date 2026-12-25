package vn.edu.vhu.ltdd.gugugaga.admin.ui.batch;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import vn.edu.vhu.ltdd.gugugaga.admin.model.ProductionBatch;

/** Lọc danh sách lô sản xuất theo tên sản phẩm, mã truy xuất, vùng, người sản xuất hoặc ID (không phân biệt dấu). */
public final class BatchFilter {
    private BatchFilter() { }

    public static List<ProductionBatch> loc(List<ProductionBatch> nguon, String tuKhoa) {
        if (nguon == null || nguon.isEmpty()) return new ArrayList<>();
        String q = chuanHoa(tuKhoa);
        if (q.isEmpty()) return new ArrayList<>(nguon);

        List<ProductionBatch> ketQua = new ArrayList<>();
        for (ProductionBatch lo : nguon) {
            if (lo == null) continue;
            if (chua(lo.tenSanPham, q)
                    || chua(lo.maTruyXuat, q)
                    || chua(lo.tenVung, q)
                    || chua(lo.nguoiSanXuat, q)
                    || String.valueOf(lo.id).contains(q)) {
                ketQua.add(lo);
            }
        }
        return ketQua;
    }

    private static boolean chua(String giaTri, String tuKhoaDaChuanHoa) {
        return giaTri != null && chuanHoa(giaTri).contains(tuKhoaDaChuanHoa);
    }

    /** Chuyển chữ thường và bỏ dấu tiếng Việt (kể cả đ/Đ) để tìm kiếm linh hoạt hơn. */
    static String chuanHoa(String s) {
        if (s == null) return "";
        String lower = s.trim().toLowerCase(Locale.ROOT).replace('đ', 'd');
        String decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
}
