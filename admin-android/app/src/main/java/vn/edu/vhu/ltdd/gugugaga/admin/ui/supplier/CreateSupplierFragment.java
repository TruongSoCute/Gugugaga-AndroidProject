package vn.edu.vhu.ltdd.gugugaga.admin.ui.supplier;

import android.app.DatePickerDialog;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.os.BundleCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import vn.edu.vhu.ltdd.gugugaga.admin.R;
import vn.edu.vhu.ltdd.gugugaga.admin.data.ImageRepository;
import vn.edu.vhu.ltdd.gugugaga.admin.data.ApiResult;
import vn.edu.vhu.ltdd.gugugaga.admin.model.SourcingRegion;
import vn.edu.vhu.ltdd.gugugaga.admin.model.CreateSupplierRequest;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.MainActivity;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.StatePanel;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.ScreenLayout;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.UiState;
import vn.edu.vhu.ltdd.gugugaga.admin.util.FormValidation;

/**
 * Form tạo hồ sơ nhà cung cấp kèm chứng nhận (Issue #13).
 * Giữ dữ liệu khi xoay màn hình bằng EditText ID + onSaveInstanceState (Lab A2).
 */
public class CreateSupplierFragment extends Fragment {
    private static final int SO_CHUNG_NHAN_TOI_DA = 10;
    private static final String KEY_CHUNG_NHAN = "chung_nhan";
    private static final String KEY_VUNG_ID = "vung_id";
    private static final String KEY_NGAY_CAP = "ngay_cap";
    private static final String KEY_NGAY_HET_HAN = "ngay_het_han";

    private CreateSupplierViewModel viewModel;
    private ImageRepository anhRepo;
    private StatePanel khung;
    private View noiDung;
    private Spinner spVung;
    private TextView tvLoiVung;
    private TextInputLayout tilTen, tilNguoiDaiDien, tilSoDienThoai, tilDiaChi, tilAnhCoSo;
    private TextInputLayout tilLoaiCn, tilSoHieuCn, tilNgayCap, tilNgayHetHan, tilAnhCn;
    private TextInputEditText edtTen, edtNguoiDaiDien, edtSoDienThoai, edtDiaChi, edtAnhCoSo;
    private TextInputEditText edtLoaiCn, edtSoHieuCn, edtNgayCap, edtNgayHetHan, edtAnhCn;
    private Button btnChonAnhCoSo, btnChonAnhCn, btnThemChungNhan, btnLuu;
    private ChipGroup nhomChungNhan;
    private ProgressBar progressAnhCoSo, progressAnhCn, progressLuu;
    private ImageView ivAnhCoSo, ivAnhCn;

    private final List<Integer> idVung = new ArrayList<>();
    private final List<CreateSupplierRequest.Certificate> chungNhanDaThem = new ArrayList<>();
    private int vungIdDaChon = -1;
    private String ngayCap;
    private String ngayHetHan;
    private boolean dangLuu;

    private final ActivityResultLauncher<PickVisualMediaRequest> chonAnhCoSoLauncher =
            registerForActivityResult(new PickVisualMedia(), uri -> taiAnh(uri, true));
    private final ActivityResultLauncher<PickVisualMediaRequest> chonAnhCnLauncher =
            registerForActivityResult(new PickVisualMedia(), uri -> taiAnh(uri, false));

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create_supplier, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        ((MainActivity) requireActivity()).datTieuDe(R.string.tieu_de_tao_nha_cung_cap);
        if (savedInstanceState != null) {
            vungIdDaChon = savedInstanceState.getInt(KEY_VUNG_ID, -1);
            ngayCap = savedInstanceState.getString(KEY_NGAY_CAP);
            ngayHetHan = savedInstanceState.getString(KEY_NGAY_HET_HAN);
            var chungNhan = BundleCompat.getParcelableArrayList(savedInstanceState, KEY_CHUNG_NHAN, Bundle.class);
            if (chungNhan != null) {
                chungNhanDaThem.clear();
                for (Bundle cn : chungNhan) {
                    chungNhanDaThem.add(new CreateSupplierRequest.Certificate(
                            cn.getString("loai"), cn.getString("soHieu"), cn.getString(KEY_NGAY_CAP),
                            cn.getString(KEY_NGAY_HET_HAN), cn.getString("anhUrl")));
                }
            }
        }

        anhXa(view);
        anhRepo = new ImageRepository(requireContext());
        viewModel = new ViewModelProvider(this).get(CreateSupplierViewModel.class);
        khung = new StatePanel(view, viewModel::taiVung);

        if (ngayCap != null) edtNgayCap.setText(ngayCap);
        if (ngayHetHan != null) edtNgayHetHan.setText(ngayHetHan);

        edtNgayCap.setOnClickListener(v -> chonNgay(true));
        edtNgayHetHan.setOnClickListener(v -> chonNgay(false));
        btnChonAnhCoSo.setOnClickListener(v -> chonAnhCoSoLauncher.launch(
                new PickVisualMediaRequest.Builder().setMediaType(PickVisualMedia.ImageOnly.INSTANCE).build()));
        btnChonAnhCn.setOnClickListener(v -> chonAnhCnLauncher.launch(
                new PickVisualMediaRequest.Builder().setMediaType(PickVisualMedia.ImageOnly.INSTANCE).build()));
        btnThemChungNhan.setOnClickListener(v -> themChungNhan());
        btnLuu.setOnClickListener(v -> gui());
        hienChungNhanDaThem();

        viewModel.getDangTao().observe(getViewLifecycleOwner(), dangTao -> {
            dangLuu = Boolean.TRUE.equals(dangTao);
            progressLuu.setVisibility(dangLuu ? View.VISIBLE : View.GONE);
            capNhatNut();
            hienChungNhanDaThem();
        });

        viewModel.getDsVung().observe(getViewLifecycleOwner(), this::hienThiVung);
        viewModel.getDaTao().observe(getViewLifecycleOwner(), sk -> {
            if (sk == null) return;
            var ncc = sk.layNeuChuaXuLy();
            if (ncc == null) return;
            Bundle b = new Bundle();
            b.putString(SupplierListFragment.KEY_THONG_BAO, getString(R.string.da_tao_ncc, ncc.ten));
            getParentFragmentManager().setFragmentResult(SupplierListFragment.KET_QUA_CAP_NHAT, b);
            getParentFragmentManager().popBackStack();
        });
        viewModel.getLoiGui().observe(getViewLifecycleOwner(), sk -> {
            if (sk == null) return;
            CreateSupplierViewModel.LoiGui loi = sk.layNeuChuaXuLy();
            if (loi == null) return;
            hienLoiBackend(loi);
        });
        ScreenLayout.quanSatChung(this, viewModel);
        viewModel.taiVungLanDau();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_VUNG_ID, vungIdDaChon);
        outState.putString(KEY_NGAY_CAP, ngayCap);
        outState.putString(KEY_NGAY_HET_HAN, ngayHetHan);
        ArrayList<Bundle> chungNhan = new ArrayList<>();
        for (CreateSupplierRequest.Certificate cn : chungNhanDaThem) {
            Bundle duLieu = new Bundle();
            duLieu.putString("loai", cn.loai);
            duLieu.putString("soHieu", cn.soHieu);
            duLieu.putString(KEY_NGAY_CAP, cn.ngayCap);
            duLieu.putString(KEY_NGAY_HET_HAN, cn.ngayHetHan);
            duLieu.putString("anhUrl", cn.anhUrl);
            chungNhan.add(duLieu);
        }
        outState.putParcelableArrayList(KEY_CHUNG_NHAN, chungNhan);
    }

    private void anhXa(View v) {
        noiDung = v.findViewById(R.id.noiDung);
        spVung = v.findViewById(R.id.spVung);
        tvLoiVung = v.findViewById(R.id.tvLoiVung);
        tilTen = v.findViewById(R.id.tilTen);
        tilNguoiDaiDien = v.findViewById(R.id.tilNguoiDaiDien);
        tilSoDienThoai = v.findViewById(R.id.tilSoDienThoai);
        tilDiaChi = v.findViewById(R.id.tilDiaChi);
        tilAnhCoSo = v.findViewById(R.id.tilAnhCoSo);
        tilLoaiCn = v.findViewById(R.id.tilLoaiCn);
        tilSoHieuCn = v.findViewById(R.id.tilSoHieuCn);
        tilNgayCap = v.findViewById(R.id.tilNgayCap);
        tilNgayHetHan = v.findViewById(R.id.tilNgayHetHan);
        tilAnhCn = v.findViewById(R.id.tilAnhCn);

        edtTen = v.findViewById(R.id.edtTen);
        edtNguoiDaiDien = v.findViewById(R.id.edtNguoiDaiDien);
        edtSoDienThoai = v.findViewById(R.id.edtSoDienThoai);
        edtDiaChi = v.findViewById(R.id.edtDiaChi);
        edtAnhCoSo = v.findViewById(R.id.edtAnhCoSo);
        edtLoaiCn = v.findViewById(R.id.edtLoaiCn);
        edtSoHieuCn = v.findViewById(R.id.edtSoHieuCn);
        edtNgayCap = v.findViewById(R.id.edtNgayCap);
        edtNgayHetHan = v.findViewById(R.id.edtNgayHetHan);
        edtAnhCn = v.findViewById(R.id.edtAnhCn);

        btnChonAnhCoSo = v.findViewById(R.id.btnChonAnhCoSo);
        btnChonAnhCn = v.findViewById(R.id.btnChonAnhCn);
        btnThemChungNhan = v.findViewById(R.id.btnThemChungNhan);
        nhomChungNhan = v.findViewById(R.id.nhomChungNhan);
        btnLuu = v.findViewById(R.id.btnLuu);
        progressAnhCoSo = v.findViewById(R.id.progressAnhCoSo);
        progressAnhCn = v.findViewById(R.id.progressAnhCn);
        progressLuu = v.findViewById(R.id.progressLuu);
        ivAnhCoSo = v.findViewById(R.id.ivAnhCoSo);
        ivAnhCn = v.findViewById(R.id.ivAnhCn);
    }

    private void hienThiVung(UiState<List<SourcingRegion>> tt) {
        khung.hien(tt, noiDung, tt.duLieu != null && tt.duLieu.isEmpty());
        if (tt.loai != UiState.Loai.THANH_CONG || tt.duLieu == null) return;

        List<String> nhan = new ArrayList<>();
        idVung.clear();
        nhan.add(getString(R.string.chon_vung));
        idVung.add(-1);
        int chon = 0;
        for (SourcingRegion v : tt.duLieu) {
            nhan.add(v.ten);
            idVung.add(v.id);
            if (v.id == vungIdDaChon) chon = idVung.size() - 1;
        }
        ArrayAdapter<String> a = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, nhan);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spVung.setAdapter(a);
        spVung.setSelection(chon);
        spVung.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                vungIdDaChon = idVung.get(pos);
                tvLoiVung.setVisibility(View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void chonNgay(boolean laNgayCap) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (dp, y, m, d) -> {
            String ngay = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
            if (laNgayCap) {
                ngayCap = ngay;
                edtNgayCap.setText(ngay);
                tilNgayCap.setError(null);
            } else {
                ngayHetHan = ngay;
                edtNgayHetHan.setText(ngay);
                tilNgayHetHan.setError(null);
            }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void taiAnh(Uri uri, boolean laCoSo) {
        if (uri == null) return;
        ProgressBar p = laCoSo ? progressAnhCoSo : progressAnhCn;
        View view = getView();
        TextInputEditText edt = laCoSo ? edtAnhCoSo : edtAnhCn;
        ImageView iv = laCoSo ? ivAnhCoSo : ivAnhCn;

        p.setVisibility(View.VISIBLE);
        capNhatNut();
        anhRepo.taiLen(uri, "nha-cung-cap", new ApiResult<String>() {
            @Override
            public void thanhCong(String url) {
                if (!isAdded() || getView() != view) return;
                p.setVisibility(View.GONE);
                capNhatNut();
                edt.setText(url);
                xemTruocAnh(url, edt, iv);
            }

            @Override
            public void hetPhien() {
                if (isAdded()) ((MainActivity) requireActivity()).dangXuat(true);
            }

            @Override
            public void loi(String thongDiep) {
                if (!isAdded() || getView() != view) return;
                p.setVisibility(View.GONE);
                capNhatNut();
                ScreenLayout.baoSnackbar(CreateSupplierFragment.this, thongDiep);
            }
        });
    }

    private void xemTruocAnh(String url, TextInputEditText edt, ImageView iv) {
        if (!FormValidation.laUrlWeb(url)) {
            iv.setVisibility(View.GONE);
            return;
        }
        anhRepo.tai(url, new ApiResult<Bitmap>() {
            @Override
            public void thanhCong(Bitmap bmp) {
                if (!isAdded() || !url.equals(chuoi(edt))) return;
                iv.setImageBitmap(bmp);
                iv.setVisibility(View.VISIBLE);
            }

            @Override
            public void loi(String thongDiep) { }

            @Override
            public void hetPhien() { }
        });
    }

    private void gui() {
        if (!btnLuu.isEnabled()) return;
        xoaLoi();

        String ten = chuoi(edtTen);
        String daiDien = chuoi(edtNguoiDaiDien);
        String sdt = chuoi(edtSoDienThoai);
        String diaChi = chuoi(edtDiaChi);
        String anhCoSo = chuoi(edtAnhCoSo);

        if (ten.isEmpty()) {
            tilTen.setError(getString(R.string.loi_ten_ncc_trong));
            edtTen.requestFocus();
            return;
        }
        if (daiDien.isEmpty()) {
            tilNguoiDaiDien.setError(getString(R.string.loi_nguoi_dai_dien_trong));
            edtNguoiDaiDien.requestFocus();
            return;
        }
        if (!sdt.matches("^[0-9]{9,15}$")) {
            tilSoDienThoai.setError(getString(R.string.loi_sdt_sai));
            edtSoDienThoai.requestFocus();
            return;
        }
        if (diaChi.isEmpty()) {
            tilDiaChi.setError(getString(R.string.loi_dia_chi_trong));
            edtDiaChi.requestFocus();
            return;
        }
        if (vungIdDaChon <= 0) {
            tvLoiVung.setText(R.string.loi_chua_chon_vung);
            tvLoiVung.setVisibility(View.VISIBLE);
            spVung.requestFocus();
            return;
        }
        if (!anhCoSo.isEmpty() && !FormValidation.laUrlWeb(anhCoSo)) {
            tilAnhCoSo.setError(getString(R.string.loi_anh_url_sai));
            edtAnhCoSo.requestFocus();
            return;
        }

        List<CreateSupplierRequest.Certificate> dsCn = new ArrayList<>(chungNhanDaThem);
        if (coChungNhanDangNhap()) {
            if (dsCn.size() >= SO_CHUNG_NHAN_TOI_DA) {
                ScreenLayout.baoSnackbar(this, getString(R.string.loi_so_chung_nhan_toi_da, SO_CHUNG_NHAN_TOI_DA));
                return;
            }
            CreateSupplierRequest.Certificate cn = docChungNhan();
            if (cn == null) return;
            dsCn.add(cn);
        }

        viewModel.tao(new CreateSupplierRequest(
                ten, daiDien, sdt, diaChi, vungIdDaChon,
                anhCoSo.isEmpty() ? null : anhCoSo,
                dsCn));
    }

    private boolean coChungNhanDangNhap() {
        String loai = chuoi(edtLoaiCn);
        return (!loai.isEmpty() && !loai.equals(getString(R.string.loai_cn_mac_dinh)))
                || !chuoi(edtSoHieuCn).isEmpty() || ngayCap != null || ngayHetHan != null
                || !chuoi(edtAnhCn).isEmpty();
    }

    @Nullable
    private CreateSupplierRequest.Certificate docChungNhan() {
        String loai = chuoi(edtLoaiCn);
        String soHieu = chuoi(edtSoHieuCn);
        String anh = chuoi(edtAnhCn);
        if (loai.isEmpty()) {
            tilLoaiCn.setError(getString(R.string.loi_loai_cn_trong));
            edtLoaiCn.requestFocus();
            return null;
        }
        if (soHieu.isEmpty()) {
            tilSoHieuCn.setError(getString(R.string.loi_so_hieu_cn_trong));
            edtSoHieuCn.requestFocus();
            return null;
        }
        for (CreateSupplierRequest.Certificate cn : chungNhanDaThem) {
            if (cn.loai.equals(loai) && cn.soHieu.equals(soHieu)) {
                tilSoHieuCn.setError(getString(R.string.loi_chung_nhan_trung));
                edtSoHieuCn.requestFocus();
                return null;
            }
        }
        if (ngayCap == null) {
            tilNgayCap.setError(getString(R.string.loi_ngay_cap_trong));
            return null;
        }
        if (ngayHetHan != null && !FormValidation.sauNgay(ngayHetHan, ngayCap)) {
            tilNgayHetHan.setError(getString(R.string.loi_het_han_truoc_ngay_cap));
            return null;
        }
        if (!anh.isEmpty() && !FormValidation.laUrlWeb(anh)) {
            tilAnhCn.setError(getString(R.string.loi_anh_url_sai));
            edtAnhCn.requestFocus();
            return null;
        }
        return new CreateSupplierRequest.Certificate(loai, soHieu, ngayCap, ngayHetHan, anh.isEmpty() ? null : anh);
    }

    private void themChungNhan() {
        xoaLoiChungNhan();
        if (chungNhanDaThem.size() >= SO_CHUNG_NHAN_TOI_DA) {
            ScreenLayout.baoSnackbar(this, getString(R.string.loi_so_chung_nhan_toi_da, SO_CHUNG_NHAN_TOI_DA));
            return;
        }
        CreateSupplierRequest.Certificate cn = docChungNhan();
        if (cn == null) return;
        chungNhanDaThem.add(cn);
        ngayCap = null;
        ngayHetHan = null;
        edtLoaiCn.setText(R.string.loai_cn_mac_dinh);
        edtSoHieuCn.setText(null);
        edtNgayCap.setText(null);
        edtNgayHetHan.setText(null);
        edtAnhCn.setText(null);
        ivAnhCn.setImageDrawable(null);
        ivAnhCn.setVisibility(View.GONE);
        hienChungNhanDaThem();
    }

    private void hienChungNhanDaThem() {
        nhomChungNhan.removeAllViews();
        for (CreateSupplierRequest.Certificate cn : chungNhanDaThem) {
            Chip chip = new Chip(requireContext());
            chip.setText(getString(R.string.nhan_chung_nhan_da_them, cn.loai, cn.soHieu));
            chip.setCheckable(false);
            chip.setCloseIconVisible(true);
            chip.setCloseIconContentDescription(getString(R.string.xoa_chung_nhan, cn.soHieu));
            chip.setEnabled(!dangLuu);
            chip.setOnCloseIconClickListener(v -> {
                chungNhanDaThem.remove(cn);
                hienChungNhanDaThem();
            });
            nhomChungNhan.addView(chip);
        }
    }

    private void hienLoiBackend(CreateSupplierViewModel.LoiGui loi) {
        Map<String, String> m = loi.loiTheoTruong;
        if (m.containsKey("ten")) tilTen.setError(m.get("ten"));
        if (m.containsKey("nguoiDaiDien")) tilNguoiDaiDien.setError(m.get("nguoiDaiDien"));
        if (m.containsKey("soDienThoai")) tilSoDienThoai.setError(m.get("soDienThoai"));
        if (m.containsKey("diaChi")) tilDiaChi.setError(m.get("diaChi"));
        if (m.containsKey("vungId")) {
            tvLoiVung.setText(m.get("vungId"));
            tvLoiVung.setVisibility(View.VISIBLE);
        }
        if (m.containsKey("anhCoSoUrl")) tilAnhCoSo.setError(m.get("anhCoSoUrl"));
        String truongCn = "chungNhan[" + chungNhanDaThem.size() + "].";
        if (m.containsKey(truongCn + "loai")) tilLoaiCn.setError(m.get(truongCn + "loai"));
        if (m.containsKey(truongCn + "soHieu")) tilSoHieuCn.setError(m.get(truongCn + "soHieu"));
        if (m.containsKey(truongCn + "ngayCap")) tilNgayCap.setError(m.get(truongCn + "ngayCap"));
        if (m.containsKey(truongCn + "ngayHetHan")) tilNgayHetHan.setError(m.get(truongCn + "ngayHetHan"));
        if (m.containsKey(truongCn + "anhUrl")) tilAnhCn.setError(m.get(truongCn + "anhUrl"));
        if (m.isEmpty() && loi.thongDiep != null) {
            ScreenLayout.baoSnackbar(this, loi.thongDiep);
        } else {
            for (Map.Entry<String, String> loiTruong : m.entrySet()) {
                if (loiTruong.getKey().startsWith("chungNhan") && !loiTruong.getKey().startsWith(truongCn)) {
                    ScreenLayout.baoSnackbar(this, loiTruong.getValue());
                    break;
                }
            }
        }
    }

    private void xoaLoi() {
        tilTen.setError(null);
        tilNguoiDaiDien.setError(null);
        tilSoDienThoai.setError(null);
        tilDiaChi.setError(null);
        tvLoiVung.setVisibility(View.GONE);
        tilAnhCoSo.setError(null);
        xoaLoiChungNhan();
    }

    private void xoaLoiChungNhan() {
        tilLoaiCn.setError(null);
        tilSoHieuCn.setError(null);
        tilNgayCap.setError(null);
        tilNgayHetHan.setError(null);
        tilAnhCn.setError(null);
    }

    private void capNhatNut() {
        boolean dangTaiAnhCoSo = progressAnhCoSo.getVisibility() == View.VISIBLE;
        boolean dangTaiAnhCn = progressAnhCn.getVisibility() == View.VISIBLE;
        btnChonAnhCoSo.setEnabled(!dangLuu && !dangTaiAnhCoSo);
        btnChonAnhCn.setEnabled(!dangLuu && !dangTaiAnhCn);
        btnThemChungNhan.setEnabled(!dangLuu && !dangTaiAnhCn);
        btnLuu.setEnabled(!dangLuu && !dangTaiAnhCoSo && !dangTaiAnhCn);
    }

    private String chuoi(TextInputEditText edt) {
        return edt.getText() == null ? "" : edt.getText().toString().trim();
    }
}
