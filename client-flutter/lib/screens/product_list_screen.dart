import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../data/api_client.dart';
import '../data/auth_session.dart';
import '../data/order_repository.dart';
import '../data/product_repository.dart';
import '../models/product.dart';
import '../models/sourcing_region.dart';
import '../utils/formatting.dart';
import '../widgets/network_image_view.dart';
import '../widgets/animations.dart';
import '../widgets/theme_widgets.dart';
import '../widgets/error_state.dart';
import '../widgets/empty_state.dart';
import '../widgets/dialogs.dart';
import 'cart_screen.dart';
import 'nem_chua_thanh_hoa_screen.dart';
import 'region_map_screen.dart';
import 'product_details_screen.dart';
import 'require_login.dart';

/// Màn hình 1: duyệt sản phẩm OCOP đã được duyệt, lọc theo vùng và hạng sao.
/// Thiết kế tối giản chuẩn Mobbin / 21st: không viền, thoáng rộng, chỉ hiện đúng thông tin cần thiết.
class ProductListScreen extends StatefulWidget {
  const ProductListScreen({super.key, this.repository, this.donHangRepository});

  final ProductRepository? repository;
  final OrderRepository? donHangRepository;

  @override
  State<ProductListScreen> createState() => _ProductListScreenState();
}

class _ProductListScreenState extends State<ProductListScreen> {
  late final ProductRepository _repo = widget.repository ?? ProductRepository(ApiClient());

  late final OrderRepository _donRepo = widget.donHangRepository ?? OrderRepository(ApiClient.macDinh);

  static const _thoiGianChoGo = Duration(milliseconds: 400);

  List<SourcingRegion> _vung = const [];
  int? _vungId;
  int? _hangSao;
  String? _tuKhoa;
  Timer? _henGioTim;
  int _lanTai = 0;
  int? _dangThemSanPhamId;

  bool _dangTai = true;
  String? _loi;
  ProductPage? _ketQua;

  @override
  void initState() {
    super.initState();
    _taiVung();
    _taiSanPham();
  }

  @override
  void dispose() {
    _henGioTim?.cancel();
    super.dispose();
  }

  Future<void> _taiVung() async {
    try {
      final ds = await _repo.dsVung();
      if (!mounted) return;
      setState(() => _vung = ds);
    } on ApiException {
      // Bộ lọc vùng là phụ.
    }
  }

  Future<void> _taiSanPham() async {
    final lan = ++_lanTai;
    setState(() {
      _dangTai = true;
      _loi = null;
    });
    try {
      final kq = await _repo.dsSanPham(vungId: _vungId, hangSao: _hangSao, tuKhoa: _tuKhoa);
      if (!mounted || lan != _lanTai) return;
      setState(() {
        _ketQua = kq;
        _dangTai = false;
      });
    } on ApiException catch (e) {
      if (!mounted || lan != _lanTai) return;
      setState(() {
        _loi = e.thongDiep;
        _dangTai = false;
      });
    }
  }

  void _khiGoTuKhoa(String value) {
    _tuKhoa = value;
    _henGioTim?.cancel();
    _henGioTim = Timer(_thoiGianChoGo, _taiSanPham);
  }

  String _tenVung(int? id) {
    for (final v in _vung) {
      if (v.id == id) return v.ten;
    }
    return 'Tất cả vùng';
  }

  Future<void> _moBottomSheetChonVung() async {
    var tuKhoaVung = '';
    var vungDangChon = _vungId;

    final daApDung = await showModalBottomSheet<bool>(
      context: context,
      isScrollControlled: true,
      builder: (sheetContext) {
        return StatefulBuilder(
          builder: (sheetContext, setStateSheet) {
            final tim = tuKhoaVung.toLowerCase();
            final vungHienThi = _vung.where((v) => v.ten.toLowerCase().contains(tim)).toList();

            Widget dongVung(int? id, String ten) {
              final dangChon = vungDangChon == id;
              return InkWell(
                borderRadius: BorderRadius.circular(12),
                onTap: () => setStateSheet(() => vungDangChon = id),
                child: Container(
                  padding: const EdgeInsets.symmetric(vertical: 8, horizontal: 10),
                  decoration: BoxDecoration(
                    color: dangChon ? OcopColors.xanhNhat : Colors.transparent,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Row(
                    children: [
                      Radio<int?>(value: id),
                      const SizedBox(width: 6),
                      Expanded(
                        child: Text(
                          ten,
                          style: TextStyle(
                            fontSize: 15,
                            fontWeight: dangChon ? FontWeight.w700 : FontWeight.w500,
                            color: dangChon ? OcopColors.xanhOcop : OcopColors.chuChinh,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              );
            }

            return Padding(
              padding: EdgeInsets.only(
                bottom: MediaQuery.of(sheetContext).viewInsets.bottom,
                left: 20,
                right: 20,
                top: 4,
              ),
              child: SizedBox(
                height: MediaQuery.of(sheetContext).size.height * 0.62,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Text('Chọn vùng nguyên liệu', style: Theme.of(sheetContext).textTheme.titleLarge),
                        IconButton(
                          icon: const Icon(Icons.close_rounded),
                          onPressed: () => Navigator.pop(sheetContext, false),
                        ),
                      ],
                    ),
                    const SizedBox(height: 10),
                    TextField(
                      decoration: const InputDecoration(
                        hintText: 'Tìm vùng nguyên liệu...',
                        prefixIcon: Icon(Icons.search_rounded),
                        isDense: true,
                      ),
                      onChanged: (value) => setStateSheet(() => tuKhoaVung = value),
                    ),
                    const SizedBox(height: 12),
                    Expanded(
                      child: RadioGroup<int?>(
                        groupValue: vungDangChon,
                        onChanged: (id) => setStateSheet(() => vungDangChon = id),
                        child: ListView(
                          children: [
                            dongVung(null, 'Tất cả vùng'),
                            for (final v in vungHienThi) dongVung(v.id, v.ten),
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(height: 12),
                    SizedBox(
                      width: double.infinity,
                      child: FilledButton(
                        onPressed: () => Navigator.pop(sheetContext, true),
                        child: const Text('Áp dụng'),
                      ),
                    ),
                    const SizedBox(height: 16),
                  ],
                ),
              ),
            );
          },
        );
      },
    );

    if (!mounted || daApDung != true || vungDangChon == _vungId) return;
    setState(() => _vungId = vungDangChon);
    _taiSanPham();
  }

  Future<void> _themNhanhVaoGio(Product sp) async {
    if (_dangThemSanPhamId != null) return;
    setState(() => _dangThemSanPhamId = sp.id);
    try {
      if (!await canKhach(context, lyDo: 'Đăng nhập để thêm sản phẩm vào giỏ.') || !mounted) return;
      final gio = await _donRepo.themVaoGio(sp.id, 1);
      if (!mounted) return;
      thongBao(
        context,
        'Đã thêm vào giỏ (trong giỏ: ${gio.soLuongCua(sp.id)}).',
        action: SnackBarAction(
          label: 'Xem giỏ',
          onPressed: () => Navigator.push(context, MaterialPageRoute<void>(builder: (_) => const CartScreen())),
        ),
      );
    } on ApiException catch (e) {
      if (mounted) thongBao(context, e.thongDiepDayDu);
    } finally {
      if (mounted) setState(() => _dangThemSanPhamId = null);
    }
  }

  Future<void> _moBanDoVung() async {
    final chon = await Navigator.push<int>(
      context,
      MaterialPageRoute(
        builder: (_) => RegionMapScreen(dsVung: _vung, vungIdChonSan: _vungId, choPhepLoc: true),
      ),
    );
    if (!mounted || chon == null || chon == _vungId) return;
    setState(() => _vungId = chon);
    _taiSanPham();
  }

  Future<void> _moNemChuaThanhHoa() async {
    final tuKhoa = await Navigator.push<String>(
      context,
      MaterialPageRoute(builder: (_) => const NemChuaThanhHoaScreen()),
    );
    if (!mounted || tuKhoa == null || tuKhoa.isEmpty) return;
    _henGioTim?.cancel();
    setState(() => _tuKhoa = tuKhoa);
    _taiSanPham();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Đặc sản OCOP'),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 8),
            child: IconButton(
              key: const Key('nutNemChuaThanhHoa'),
              tooltip: 'Đặc sản 36: Nem chua Thanh Hóa',
              style: IconButton.styleFrom(backgroundColor: OcopColors.nenThe, foregroundColor: OcopColors.xanhOcop),
              icon: const Icon(Icons.restaurant_menu_rounded, size: 20),
              onPressed: _moNemChuaThanhHoa,
            ),
          ),
          if (_vung.any((v) => v.coToaDo))
            Padding(
              padding: const EdgeInsets.only(right: 8),
              child: IconButton(
                key: const Key('nutBanDoVung'),
                tooltip: 'Bản đồ vùng nguyên liệu',
                style: IconButton.styleFrom(backgroundColor: OcopColors.nenThe, foregroundColor: OcopColors.chuChinh),
                icon: const Icon(Icons.map_outlined, size: 20),
                onPressed: _moBanDoVung,
              ),
            ),
        ],
      ),
      body: Column(
        children: [
          _boLoc(),
          Expanded(child: _noiDung()),
        ],
      ),
    );
  }

  Widget _boLoc() {
    final daChonVung = _vungId != null;
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 4, 16, 10),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          TextField(
            key: const Key('oTimSanPham'),
            decoration: InputDecoration(
              hintText: 'Tìm đặc sản...',
              prefixIcon: const Icon(Icons.search_rounded, color: OcopColors.chuPhu, size: 20),
              isDense: true,
              filled: true,
              fillColor: OcopColors.nenThe,
              border: OutlineInputBorder(borderRadius: BorderRadius.circular(14), borderSide: BorderSide.none),
              enabledBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(14), borderSide: BorderSide.none),
              focusedBorder: OutlineInputBorder(
                borderRadius: BorderRadius.circular(14),
                borderSide: const BorderSide(color: OcopColors.xanhOcop, width: 1.5),
              ),
              contentPadding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
            ),
            textInputAction: TextInputAction.search,
            onChanged: _khiGoTuKhoa,
          ),
          const SizedBox(height: 10),
          SizedBox(
            height: 40,
            child: ListView(
              scrollDirection: Axis.horizontal,
              children: [
                InkWell(
                  key: const Key('nutChonVung'),
                  borderRadius: BorderRadius.circular(999),
                  onTap: _moBottomSheetChonVung,
                  child: Container(
                    padding: const EdgeInsets.symmetric(horizontal: 14),
                    decoration: BoxDecoration(
                      color: daChonVung ? OcopColors.chuChinh : OcopColors.nenThe,
                      borderRadius: BorderRadius.circular(999),
                    ),
                    child: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Icon(
                          Icons.location_on_outlined,
                          size: 15,
                          color: daChonVung ? Colors.white : OcopColors.chuPhu,
                        ),
                        const SizedBox(width: 4),
                        ConstrainedBox(
                          constraints: const BoxConstraints(maxWidth: 136),
                          child: Text(
                            _tenVung(_vungId),
                            overflow: TextOverflow.ellipsis,
                            style: TextStyle(
                              fontSize: 12.5,
                              fontWeight: FontWeight.w600,
                              color: daChonVung ? Colors.white : OcopColors.chuChinh,
                            ),
                          ),
                        ),
                        const SizedBox(width: 2),
                        Icon(
                          Icons.keyboard_arrow_down_rounded,
                          size: 16,
                          color: daChonVung ? Colors.white : OcopColors.chuPhu,
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(width: 8),
                for (final sao in const <int?>[null, 3, 4, 5])
                  Padding(
                    padding: const EdgeInsets.only(right: 6),
                    child: ChoiceChip(
                      label: Text(
                        sao == null ? 'Mọi hạng' : '$sao sao',
                        softWrap: false,
                        overflow: TextOverflow.visible,
                      ),
                      selected: _hangSao == sao,
                      backgroundColor: OcopColors.nenThe,
                      materialTapTargetSize: MaterialTapTargetSize.shrinkWrap,
                      onSelected: (_) {
                        HapticFeedback.selectionClick();
                        setState(() => _hangSao = sao);
                        _taiSanPham();
                      },
                    ),
                  ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _noiDung() {
    if (_dangTai) {
      return const AnimatedStateTransition(khoa: 'tai', child: Center(child: CircularProgressIndicator()));
    }
    if (_loi != null) {
      return AnimatedStateTransition(
        khoa: 'loi',
        child: ErrorState(thongDiep: _loi!, onThuLai: _taiSanPham),
      );
    }
    final ds = _ketQua?.duLieu ?? const <Product>[];
    if (ds.isEmpty) {
      return const AnimatedStateTransition(
        khoa: 'trong',
        child: EmptyState(icon: Icons.search_off_rounded, thongDiep: 'Không có sản phẩm phù hợp bộ lọc.'),
      );
    }
    return AnimatedStateTransition(
      khoa: 'ds-${_vungId ?? 'all'}-${_hangSao ?? 'all'}-${ds.length}',
      child: RefreshIndicator(
        onRefresh: _taiSanPham,
        child: GridView.builder(
          padding: const EdgeInsets.fromLTRB(16, 4, 16, 20),
          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 2,
            crossAxisSpacing: 10,
            mainAxisSpacing: 10,
            childAspectRatio: 0.72,
          ),
          itemCount: ds.length,
          itemBuilder: (context, i) {
            final sp = ds[i];
            return FadeIn(
              thuTu: i,
              child: _TheSanPham(
                sp: sp,
                hienNutGio: !AuthSession.laNhaCungCap,
                dangThem: _dangThemSanPhamId == sp.id,
                onThemVaoGio: _dangThemSanPhamId == null ? () => _themNhanhVaoGio(sp) : null,
              ),
            );
          },
        ),
      ),
    );
  }
}

class _TheSanPham extends StatelessWidget {
  const _TheSanPham({
    required this.sp,
    required this.hienNutGio,
    required this.dangThem,
    this.onThemVaoGio,
  });

  final Product sp;
  final bool hienNutGio;
  final bool dangThem;
  final VoidCallback? onThemVaoGio;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return PressFeedback(
      child: Card(
        margin: EdgeInsets.zero,
        clipBehavior: Clip.antiAlias,
        child: InkWell(
          onTap: () => Navigator.push(
            context,
            MaterialPageRoute<void>(builder: (_) => ProductDetailsScreen(sanPhamId: sp.id)),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Expanded(
                flex: 12,
                child: Stack(
                  fit: StackFit.expand,
                  children: [
                    Hero(
                      tag: 'anh-sp-${sp.id}',
                      child: NetworkImageView(url: sp.anhUrl, width: double.infinity, height: double.infinity),
                    ),
                    if (sp.hangSao != null)
                      Positioned(
                        top: 8,
                        left: 8,
                        child: Container(
                          padding: const EdgeInsets.symmetric(horizontal: 7, vertical: 3),
                          decoration: BoxDecoration(
                            color: const Color(0xE6FFFFFF),
                            borderRadius: BorderRadius.circular(999),
                          ),
                          child: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              const Icon(Icons.star_rounded, size: 13, color: OcopColors.vangOcop),
                              const SizedBox(width: 2),
                              Text(
                                '${sp.hangSao}',
                                style: const TextStyle(
                                  fontSize: 11.5,
                                  fontWeight: FontWeight.w700,
                                  color: OcopColors.chuChinh,
                                  height: 1.1,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    if (hienNutGio)
                      Positioned(
                        right: 4,
                        bottom: 4,
                        child: IconButton.filled(
                          tooltip: 'Thêm ${sp.ten} vào giỏ',
                          onPressed: onThemVaoGio,
                          icon: dangThem
                              ? const SizedBox.square(
                                  dimension: 20,
                                  child: CircularProgressIndicator(strokeWidth: 2),
                                )
                              : const Icon(Icons.add_shopping_cart_outlined),
                        ),
                      ),
                  ],
                ),
              ),
              Expanded(
                flex: 9,
                child: Padding(
                  padding: const EdgeInsets.fromLTRB(10, 8, 10, 10),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        sp.ten,
                        style: theme.textTheme.titleSmall?.copyWith(fontSize: 13.5, height: 1.25),
                        maxLines: 2,
                        overflow: TextOverflow.ellipsis,
                      ),
                      const SizedBox(height: 3),
                      Row(
                        children: [
                          const Icon(Icons.place_outlined, size: 12, color: OcopColors.chuPhu),
                          const SizedBox(width: 2),
                          Expanded(
                            child: Text(
                              sp.tenVung,
                              style: theme.textTheme.bodySmall?.copyWith(fontSize: 11.5),
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                            ),
                          ),
                        ],
                      ),
                      const Spacer(),
                      Row(
                        crossAxisAlignment: CrossAxisAlignment.baseline,
                        textBaseline: TextBaseline.alphabetic,
                        children: [
                          Flexible(
                            child: Text(
                              Formatting.tien(sp.gia),
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: theme.textTheme.titleSmall?.copyWith(
                                fontSize: 14.5,
                                color: OcopColors.chuChinh,
                                fontWeight: FontWeight.w800,
                              ),
                            ),
                          ),
                          if (sp.donViTinh.isNotEmpty)
                            Text(
                              '/${sp.donViTinh}',
                              style: theme.textTheme.bodySmall?.copyWith(fontSize: 11),
                            ),
                        ],
                      ),
                    ],
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
