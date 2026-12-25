package vn.edu.vhu.ltdd.gugugaga.admin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import vn.edu.vhu.ltdd.gugugaga.admin.model.ProductionBatch;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.batch.BatchFilter;

/** Kiểm tra logic lọc tìm kiếm danh sách lô sản xuất (không phân biệt dấu tiếng Việt). */
public class BatchFilterTest {

    private ProductionBatch taoLo(int id, String ma, String tenSp, String vung, String nguoiSx) {
        ProductionBatch lo = new ProductionBatch();
        lo.id = id;
        lo.maTruyXuat = ma;
        lo.tenSanPham = tenSp;
        lo.tenVung = vung;
        lo.nguoiSanXuat = nguoiSx;
        return lo;
    }

    @Test
    public void loc_tuKhoaRong_traVeTatCa() {
        List<ProductionBatch> ds = Arrays.asList(
                taoLo(1, "AAA111", "Trà xanh Đà Lạt", "Lâm Đồng", "HTX A"),
                taoLo(2, "BBB222", "Cà phê rang mộc", "Đắk Lắk", "HTX B"));

        assertEquals(2, BatchFilter.loc(ds, "").size());
        assertEquals(2, BatchFilter.loc(ds, "   ").size());
        assertEquals(2, BatchFilter.loc(ds, null).size());
    }

    @Test
    public void loc_khongPhanBietDauVaChuHoa() {
        List<ProductionBatch> ds = Arrays.asList(
                taoLo(1, "AAA111", "Trà xanh Đà Lạt", "Lâm Đồng", "HTX A"),
                taoLo(2, "BBB222", "Cà phê rang mộc", "Đắk Lắk", "HTX B"));

        assertEquals(1, BatchFilter.loc(ds, "tra xanh da lat").size());
        assertEquals(1, BatchFilter.loc(ds, "dak lak").size());
        assertEquals(1, BatchFilter.loc(ds, "aaa111").size());
        assertEquals(1, BatchFilter.loc(ds, "2").size());
    }

    @Test
    public void loc_khongCoKetQua() {
        List<ProductionBatch> ds = Arrays.asList(
                taoLo(1, "AAA111", "Trà xanh Đà Lạt", "Lâm Đồng", "HTX A"));

        assertTrue(BatchFilter.loc(ds, "mật ong").isEmpty());
    }
}
