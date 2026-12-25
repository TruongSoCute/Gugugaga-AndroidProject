package vn.edu.vhu.ltdd.gugugaga.admin.ui.batch;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import vn.edu.vhu.ltdd.gugugaga.admin.R;
import vn.edu.vhu.ltdd.gugugaga.admin.model.TraceabilityStep;
import vn.edu.vhu.ltdd.gugugaga.admin.model.ProductionBatch;
import vn.edu.vhu.ltdd.gugugaga.admin.model.AddTraceabilityStepRequest;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.MainActivity;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.StatePanel;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.ScreenLayout;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.StatusBadge;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.UiState;
import vn.edu.vhu.ltdd.gugugaga.admin.util.Formatting;

/**
 * Chi tiết lô: ảnh QR vẽ từ duongDanTruyXuat để in lên bao bì, thông tin lô, ảnh hiện trường và
 * các bước truy xuất. Nút "Thêm bước" mở AddStepDialog; nút "Chia sẻ" gửi đường dẫn (Lab A5).
 */
public class BatchDetailsFragment extends Fragment {
    private static final String ARG_ID = "id";

    private BatchDetailsViewModel viewModel;
    private StatePanel khung;
    private View noiDung;
    private ImageView ivQr, ivAnhHienTruong;
    private TextView tvMa, tvDuongDan, tvTenSanPham, tvTrangThaiSanPham, tvNgay, tvSoLuong, tvVung,
            tvNguoiSanXuat, tvGhiChu, tvChuaCoBuoc;
    private LinearLayout dsBuoc;
    private Button btnThemBuoc, btnTaiAnhQr;

    public static BatchDetailsFragment newInstance(int id) {
        BatchDetailsFragment f = new BatchDetailsFragment();
        Bundle a = new Bundle();
        a.putInt(ARG_ID, id);
        f.setArguments(a);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_batch_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ((MainActivity) requireActivity()).datTieuDe(R.string.tieu_de_chi_tiet_lo);
        viewModel = new ViewModelProvider(this).get(BatchDetailsViewModel.class);
        anhXa(view);
        khung = new StatePanel(view, viewModel::taiLai);

        viewModel.getChiTiet().observe(getViewLifecycleOwner(), this::hienThi);
        viewModel.getDangGui().observe(getViewLifecycleOwner(), dangGui ->
                btnThemBuoc.setEnabled(!Boolean.TRUE.equals(dangGui)));
        viewModel.getDaThayDoi().observe(getViewLifecycleOwner(), sk -> {
            if (sk.layNeuChuaXuLy() != null) {
                getParentFragmentManager().setFragmentResult(BatchListFragment.KET_QUA_CAP_NHAT, new Bundle());
            }
        });
        ScreenLayout.quanSatChung(this, viewModel);

        getChildFragmentManager().setFragmentResultListener(AddStepDialog.REQUEST_KEY, getViewLifecycleOwner(),
                (k, b) -> viewModel.themBuoc(new AddTraceabilityStepRequest(b.getString(AddStepDialog.KEY_TEN_BUOC),
                        b.getString(AddStepDialog.KEY_THOI_DIEM), b.getString(AddStepDialog.KEY_MO_TA),
                        b.getString(AddStepDialog.KEY_ANH_URL))));
        btnThemBuoc.setOnClickListener(v -> new AddStepDialog().show(getChildFragmentManager(), "them_buoc"));
        btnTaiAnhQr.setOnClickListener(v -> taiAnhQr());
        view.findViewById(R.id.btnSaoChepDuongDan).setOnClickListener(v -> saoChepDuongDan());
        view.findViewById(R.id.khungDuongDan).setOnClickListener(v -> saoChepDuongDan());
        view.findViewById(R.id.btnChiaSe).setOnClickListener(v -> chiaSe());

        viewModel.batDau(requireArguments().getInt(ARG_ID));
    }

    private void anhXa(View v) {
        noiDung = v.findViewById(R.id.noiDung);
        ivQr = v.findViewById(R.id.ivQr);
        ivAnhHienTruong = v.findViewById(R.id.ivAnhHienTruong);
        tvMa = v.findViewById(R.id.tvMaTruyXuat);
        tvDuongDan = v.findViewById(R.id.tvDuongDan);
        tvTenSanPham = v.findViewById(R.id.tvTenSanPham);
        tvTrangThaiSanPham = v.findViewById(R.id.tvTrangThaiSanPham);
        tvNgay = v.findViewById(R.id.tvNgay);
        tvSoLuong = v.findViewById(R.id.tvSoLuong);
        tvVung = v.findViewById(R.id.tvVung);
        tvNguoiSanXuat = v.findViewById(R.id.tvNguoiSanXuat);
        tvGhiChu = v.findViewById(R.id.tvGhiChu);
        tvChuaCoBuoc = v.findViewById(R.id.tvChuaCoBuoc);
        dsBuoc = v.findViewById(R.id.dsBuoc);
        btnThemBuoc = v.findViewById(R.id.btnThemBuoc);
        btnTaiAnhQr = v.findViewById(R.id.btnTaiAnhQr);
    }

    private void hienThi(UiState<ProductionBatch> tt) {
        khung.hien(tt, noiDung, false);
        if (tt.loai != UiState.Loai.THANH_CONG) return;
        ProductionBatch lo = tt.duLieu;

        // Vẽ QR theo kích thước thật của ImageView (dp -> px) để ảnh nét.
        Bitmap qr = QrCode.tao(lo.duongDanTruyXuat, getResources().getDimensionPixelSize(R.dimen.kich_thuoc_qr));
        ivQr.setImageBitmap(qr);
        ivQr.setContentDescription(getString(R.string.mo_ta_qr, lo.maTruyXuat));
        tvMa.setText(lo.maTruyXuat);
        tvDuongDan.setText(lo.duongDanTruyXuat);

        tvTenSanPham.setText(lo.tenSanPham);
        StatusBadge.gan(tvTrangThaiSanPham, lo.trangThaiSanPham);
        tvNgay.setText(getString(R.string.nsx_hsd, Formatting.ngay(lo.ngaySanXuat), Formatting.ngay(lo.hanSuDung)));
        tvSoLuong.setText(getString(R.string.so_luong_con, lo.soLuongCon, lo.soLuong));
        boolean coVung = lo.tenVung != null && !lo.tenVung.trim().isEmpty();
        tvVung.setVisibility(coVung ? View.VISIBLE : View.GONE);
        if (coVung) tvVung.setText(getString(R.string.vung_nguyen_lieu, lo.tenVung));
        tvNguoiSanXuat.setText(getString(R.string.nguoi_san_xuat, lo.nguoiSanXuat));
        boolean coGhiChu = lo.ghiChu != null && !lo.ghiChu.isEmpty();
        tvGhiChu.setVisibility(coGhiChu ? View.VISIBLE : View.GONE);
        tvGhiChu.setText(getString(R.string.ghi_chu_lo, lo.ghiChu));
        ScreenLayout.hienAnh(this, ivAnhHienTruong, lo.anhHienTruongUrl);

        veBuoc(lo);
    }

    private void veBuoc(ProductionBatch lo) {
        dsBuoc.removeAllViews();
        boolean co = lo.cacBuoc != null && !lo.cacBuoc.isEmpty();
        tvChuaCoBuoc.setVisibility(co ? View.GONE : View.VISIBLE);
        if (!co) return;
        LayoutInflater inf = getLayoutInflater();
        for (TraceabilityStep b : lo.cacBuoc) {
            View v = inf.inflate(R.layout.item_traceability_step, dsBuoc, false);
            ((TextView) v.findViewById(R.id.tvThuTu)).setText(String.valueOf(b.thuTu));
            ((TextView) v.findViewById(R.id.tvTenBuoc)).setText(b.tenBuoc);
            ((TextView) v.findViewById(R.id.tvThoiDiemBuoc)).setText(Formatting.thoiDiem(b.thoiDiem));
            TextView tvMoTa = v.findViewById(R.id.tvMoTaBuoc);
            boolean coMoTa = b.moTa != null && !b.moTa.trim().isEmpty();
            tvMoTa.setVisibility(coMoTa ? View.VISIBLE : View.GONE);
            tvMoTa.setText(coMoTa ? b.moTa.trim() : "");
            ScreenLayout.hienAnh(this, v.findViewById(R.id.ivAnhBuoc), b.anhUrl);
            dsBuoc.addView(v);
        }
    }

    /** Sao chép đường dẫn truy xuất của lô vào bộ nhớ tạm và báo kết quả. */
    private void saoChepDuongDan() {
        UiState<ProductionBatch> tt = viewModel.getChiTiet().getValue();
        if (tt == null || tt.duLieu == null || tt.duLieu.duongDanTruyXuat == null) return;
        ClipboardManager cb = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (cb != null) {
            cb.setPrimaryClip(ClipData.newPlainText(
                    getString(R.string.mo_ta_sao_chep_duong_dan),
                    tt.duLieu.duongDanTruyXuat));
            ScreenLayout.baoSnackbar(this, getString(R.string.da_sao_chep_duong_dan));
        }
    }

    /** Vẽ thẻ QR (QR, tên sản phẩm, ID lô, mã truy xuất) và lưu thành ảnh PNG trên máy. */
    private void taiAnhQr() {
        UiState<ProductionBatch> tt = viewModel.getChiTiet().getValue();
        if (tt == null || tt.duLieu == null) return;
        ProductionBatch lo = tt.duLieu;
        android.content.Context appCtx = requireContext().getApplicationContext();
        btnTaiAnhQr.setEnabled(false);
        new Thread(() -> {
            Bitmap theQr = BatchQrCard.taoAnhThe(appCtx, lo);
            String tenTep = BatchQrCard.taoTenTep(lo.id, lo.maTruyXuat);
            String duongDan = theQr == null ? null : BatchQrCard.luuVaoThietBi(appCtx, theQr, tenTep);
            if (theQr != null) theQr.recycle();
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                if (!isAdded() || getView() == null) return;
                btnTaiAnhQr.setEnabled(true);
                if (duongDan != null) {
                    ScreenLayout.baoSnackbar(this, getString(R.string.da_tai_anh_qr, duongDan));
                } else {
                    ScreenLayout.baoSnackbar(this, getString(R.string.loi_tai_anh_qr));
                }
            });
        }).start();
    }

    /** Intent ngầm định ACTION_SEND bọc createChooser và try-catch (Lab A5). */
    private void chiaSe() {
        UiState<ProductionBatch> tt = viewModel.getChiTiet().getValue();
        if (tt == null || tt.duLieu == null) return;
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, getString(R.string.noi_dung_chia_se_lo,
                tt.duLieu.tenSanPham, tt.duLieu.duongDanTruyXuat));
        try {
            startActivity(Intent.createChooser(i, getString(R.string.nut_chia_se)));
        } catch (ActivityNotFoundException e) {
            ScreenLayout.baoSnackbar(this, getString(R.string.loi_khong_co_ung_dung));
        }
    }
}
