package vn.edu.vhu.ltdd.gugugaga.admin;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import vn.edu.vhu.ltdd.gugugaga.admin.ui.batch.BatchQrCard;

/** Kiểm tra tạo tên tệp ảnh thẻ QR an toàn cho lô sản xuất. */
public class BatchQrCardTest {

    @Test
    public void taoTenTep_hopLe() {
        assertEquals("ocop_qr_lo_12_a1b2c3d4.png", BatchQrCard.taoTenTep(12, "a1b2c3d4"));
    }

    @Test
    public void taoTenTep_locKyTuDacBiet() {
        assertEquals("ocop_qr_lo_5_ab12_cd.png", BatchQrCard.taoTenTep(5, " ab/12?_cd! "));
    }

    @Test
    public void taoTenTep_maRongHoacNull() {
        assertEquals("ocop_qr_lo_7.png", BatchQrCard.taoTenTep(7, null));
        assertEquals("ocop_qr_lo_0.png", BatchQrCard.taoTenTep(-3, "   "));
    }
}
