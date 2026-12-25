package vn.edu.vhu.ltdd.gugugaga.admin.ui.batch;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Collections;
import java.util.List;

import vn.edu.vhu.ltdd.gugugaga.admin.R;
import vn.edu.vhu.ltdd.gugugaga.admin.model.ProductionBatch;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.MainActivity;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.LoadMoreFooter;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.Animations;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.StatePanel;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.ScreenLayout;
import vn.edu.vhu.ltdd.gugugaga.admin.ui.common.UiState;

/**
 * Tab Lô: danh sách lô sản xuất mới nhất. Nút "Tạo lô" mở form; bấm một lô mở chi tiết có ảnh QR.
 * Form và chi tiết báo kết quả về đây bằng Fragment Result API để tải lại (Lab A8).
 */
public class BatchListFragment extends Fragment {
    public static final String KET_QUA_CAP_NHAT = "cap_nhat_lo";
    /** Thông báo kèm kết quả (vd "Đã tạo lô ..."), hiện bằng Snackbar ở danh sách. */
    public static final String KEY_THONG_BAO = "thong_bao";
    /** Đợi người dùng ngừng gõ 350ms rồi mới lọc để tránh xử lý liên tục từng phím bấm. */
    private static final long DEBOUNCE_TIM_KIEM_MS = 350L;

    private final Handler timKiemHandler = new Handler(Looper.getMainLooper());
    private Runnable timKiemRunnable;
    private String tuKhoaHienTai = "";
    private List<ProductionBatch> danhSachGoc = Collections.emptyList();

    private BatchListViewModel viewModel;
    private BatchAdapter adapter;
    private RecyclerView rv;
    private StatePanel khung;
    private TextInputEditText edtTimKiem;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_batch_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        MainActivity main = (MainActivity) requireActivity();
        main.datTieuDe(R.string.tieu_de_lo);
        viewModel = new ViewModelProvider(this).get(BatchListViewModel.class);

        edtTimKiem = view.findViewById(R.id.edtTimKiemLo);
        ExtendedFloatingActionButton fab = view.findViewById(R.id.fabThem);
        fab.setText(R.string.nut_tao_lo);
        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(v -> main.moManHinh(new CreateBatchFragment()));
        Animations.ganNhanNhe(fab);

        rv = view.findViewById(R.id.rvDanhSach);
        Animations.ganThuGonFab(rv, fab);
        khung = new StatePanel(view, viewModel::taiLai);
        khung.datChuTrong(R.string.trong_lo);
        adapter = new BatchAdapter(lo -> main.moManHinh(BatchDetailsFragment.newInstance(lo.id)));
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
        LoadMoreFooter.gan(this, view, rv, viewModel); // cuộn gần cuối thì tải trang sau

        ganTimKiem();
        viewModel.getDanhSach().observe(getViewLifecycleOwner(), this::hienThi);
        ScreenLayout.quanSatChung(this, viewModel);
        getParentFragmentManager().setFragmentResultListener(KET_QUA_CAP_NHAT, getViewLifecycleOwner(), (k, b) -> {
            String tb = b.getString(KEY_THONG_BAO);
            if (tb != null) ScreenLayout.baoSnackbar(this, tb);
            viewModel.taiLai();
        });
        viewModel.taiLanDau();
    }

    @Override
    public void onDestroyView() {
        if (timKiemRunnable != null) timKiemHandler.removeCallbacks(timKiemRunnable);
        super.onDestroyView();
    }

    private void ganTimKiem() {
        timKiemRunnable = () -> {
            if (!isAdded() || getView() == null) return;
            String moi = edtTimKiem.getText() == null ? "" : edtTimKiem.getText().toString().trim();
            tuKhoaHienTai = moi;
            apDungLocVaHienThi();
        };
        if (edtTimKiem.getText() != null) {
            tuKhoaHienTai = edtTimKiem.getText().toString().trim();
        }
        edtTimKiem.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                timKiemHandler.removeCallbacks(timKiemRunnable);
                timKiemHandler.postDelayed(timKiemRunnable, DEBOUNCE_TIM_KIEM_MS);
            }
        });
    }

    private void hienThi(UiState<List<ProductionBatch>> tt) {
        if (tt.loai == UiState.Loai.THANH_CONG) {
            danhSachGoc = tt.duLieu == null ? Collections.emptyList() : tt.duLieu;
            apDungLocVaHienThi();
            return;
        }
        khung.datChuTrong(R.string.trong_lo);
        khung.hien(tt, rv, tt.duLieu == null || tt.duLieu.isEmpty());
    }

    private void apDungLocVaHienThi() {
        List<ProductionBatch> hien = BatchFilter.loc(danhSachGoc, tuKhoaHienTai);
        adapter.capNhat(hien);
        khung.datChuTrong(tuKhoaHienTai.isEmpty() ? R.string.trong_lo : R.string.khong_tim_thay_lo);
        khung.hien(UiState.thanhCong(hien), rv, hien.isEmpty());
    }
}
