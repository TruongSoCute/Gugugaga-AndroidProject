package vn.edu.vhu.ltdd.gugugaga.admin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import vn.edu.vhu.ltdd.gugugaga.admin.model.AddTraceabilityStepRequest;
import vn.edu.vhu.ltdd.gugugaga.admin.model.CreateBatchRequest;

/** Kiểm tra dữ liệu request tạo lô sản xuất và thêm bước truy xuất (Issue #2). */
public class BatchRequestTest {

    @Test
    public void taoLo_duTruongVaVungNguyenLieu() {
        CreateBatchRequest req = new CreateBatchRequest(
                12, "2026-03-01", "2027-03-01", 500, 3,
                "HTX Trà Xanh", "https://example.com/lo.jpg", "Lô đầu vụ");

        assertEquals(12, req.sanPhamId);
        assertEquals("2026-03-01", req.ngaySanXuat);
        assertEquals("2027-03-01", req.hanSuDung);
        assertEquals(500, req.soLuong);
        assertEquals(Integer.valueOf(3), req.vungNguyenLieuId);
        assertEquals("HTX Trà Xanh", req.nguoiSanXuat);
        assertEquals("https://example.com/lo.jpg", req.anhHienTruongUrl);
        assertEquals("Lô đầu vụ", req.ghiChu);
    }

    @Test
    public void taoLo_macDinhVungVaTruongTuyChonNull() {
        CreateBatchRequest req = new CreateBatchRequest(
                5, "2026-03-01", "2026-09-01", 100,
                "Nông hộ A", null, null);

        assertNull(req.vungNguyenLieuId);
        assertNull(req.anhHienTruongUrl);
        assertNull(req.ghiChu);
    }

    @Test
    public void themBuoc_giuDungThoiDiemVaAnh() {
        AddTraceabilityStepRequest step = new AddTraceabilityStepRequest(
                "Thu hoạch", "2026-03-01T07:30:00+07:00",
                "Thu hái thủ công", "https://example.com/buoc.jpg");

        assertEquals("Thu hoạch", step.tenBuoc);
        assertEquals("2026-03-01T07:30:00+07:00", step.thoiDiem);
        assertEquals("Thu hái thủ công", step.moTa);
        assertEquals("https://example.com/buoc.jpg", step.anhUrl);
    }

    @Test
    public void themBuoc_khongCoMoTaVaAnh() {
        AddTraceabilityStepRequest step = new AddTraceabilityStepRequest(
                "Đóng gói", "2026-03-02T14:00:00+07:00", null, null);

        assertEquals("Đóng gói", step.tenBuoc);
        assertNull(step.moTa);
        assertNull(step.anhUrl);
    }
}
