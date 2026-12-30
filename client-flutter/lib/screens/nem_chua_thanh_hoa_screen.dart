import 'package:flutter/material.dart';

import '../utils/formatting.dart';
import '../widgets/theme_widgets.dart';

/// Màn hình thứ 36: giới thiệu đặc sản Nem chua Thanh Hóa (OCOP xứ Thanh - 36).
///
/// Cho phép khách xem nguồn gốc, nguyên liệu, quy trình lên men tự nhiên,
/// chọn quy cách để ước tính giá và quay lại tìm nhanh món Nem chua trên sàn.
class NemChuaThanhHoaScreen extends StatefulWidget {
  const NemChuaThanhHoaScreen({super.key});

  @override
  State<NemChuaThanhHoaScreen> createState() => _NemChuaThanhHoaScreenState();
}

class _NemChuaThanhHoaScreenState extends State<NemChuaThanhHoaScreen> {
  static const _dsQuyCach = <_QuyCachNem>[
    _QuyCachNem(id: 'hop-10', ten: 'Hộp 10 cái', gia: 45000, ghiChu: 'Dùng thử, tiện ăn nhẹ'),
    _QuyCachNem(id: 'hop-20', ten: 'Hộp 20 cái', gia: 85000, ghiChu: 'Phổ biến cho gia đình'),
    _QuyCachNem(id: 'combo-50', ten: 'Combo quà biếu 50 cái', gia: 200000, ghiChu: 'Đóng hộp quà xứ Thanh'),
  ];

  static const _nguyenLieu = <String>[
    'Thịt nạc mông nóng',
    'Bì lợn thái sợi giòn',
    'Thính gạo rang thơm',
    'Tỏi & ớt tươi',
    'Lá đinh lăng',
    'Lá chuối ngự gói nhiều lớp',
  ];

  static const _quyTrinh = <_BuocCheBien>[
    _BuocCheBien(
      so: '01',
      tieuDe: 'Chọn thịt nóng & xay nhuyễn',
      moTa: 'Thịt nạc mông vừa mổ được lọc sạch gân, xay mịn để giữ độ dẻo và kết dính tự nhiên.',
    ),
    _BuocCheBien(
      so: '02',
      tieuDe: 'Trộn bì, thính và gia vị',
      moTa: 'Phối trộn bì lợn thái sợi giòn cùng thính gạo rang, muối hạt, đường và tiêu bắc.',
    ),
    _BuocCheBien(
      so: '03',
      tieuDe: 'Gói lá đinh lăng & lá chuối',
      moTa: 'Xếp lát tỏi, ớt tươi và lá đinh lăng lên lõi nem, bọc kín tay bằng nhiều lớp lá chuối tươi.',
    ),
    _BuocCheBien(
      so: '04',
      tieuDe: 'Ủ lên men tự nhiên 48 – 72 giờ',
      moTa: 'Nem chín tự nhiên có màu hồng tươi, vị chua thanh nhẹ, giòn sần sật và thơm mùi lá chuối.',
    ),
  ];

  int _chiSoQuyCach = 0;
  int _soLuong = 1;

  _QuyCachNem get _quyCachDangChon => _dsQuyCach[_chiSoQuyCach];
  int get _tongTien => _quyCachDangChon.gia * _soLuong;

  void _doiSoLuong(int buoc) {
    final moi = (_soLuong + buoc).clamp(1, 20);
    if (moi != _soLuong) setState(() => _soLuong = moi);
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Scaffold(
      appBar: AppBar(
        title: const Text('Nem chua Thanh Hóa'),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 12),
            child: Center(
              child: Container(
                padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
                decoration: BoxDecoration(
                  color: OcopColors.xanhNhat,
                  borderRadius: BorderRadius.circular(999),
                ),
                child: const Text(
                  'Đặc sản 36',
                  style: TextStyle(
                    fontSize: 12,
                    fontWeight: FontWeight.w700,
                    color: OcopColors.xanhOcop,
                  ),
                ),
              ),
            ),
          ),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.fromLTRB(16, 8, 16, 24),
        children: [
          _theGioiThieu(theme),
          const SizedBox(height: 12),
          _luoiThongTin(theme),
          const OcopSectionTitle('Chọn quy cách & ước tính'),
          _theQuyCach(theme),
          const OcopSectionTitle('Nguyên liệu đặc trưng'),
          _theNguyenLieu(),
          const OcopSectionTitle('Quy trình lên men truyền thống'),
          _theQuyTrinh(theme),
          const OcopSectionTitle('Cách thưởng thức chuẩn vị'),
          _theThuongThuc(theme),
        ],
      ),
      bottomNavigationBar: SafeArea(
        child: Container(
          padding: const EdgeInsets.fromLTRB(16, 10, 16, 12),
          decoration: const BoxDecoration(
            color: OcopColors.nenThe,
            border: Border(top: BorderSide(color: OcopColors.nenNhap)),
          ),
          child: Row(
            children: [
              Expanded(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      '${_quyCachDangChon.ten} × $_soLuong',
                      style: theme.textTheme.bodySmall?.copyWith(color: OcopColors.chuPhu),
                    ),
                    Text(
                      Formatting.tien(_tongTien),
                      key: const Key('tongTienNem'),
                      style: theme.textTheme.titleMedium?.copyWith(
                        color: OcopColors.xanhOcop,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              FilledButton.icon(
                key: const Key('nutTimNemChua'),
                onPressed: () => Navigator.pop(context, 'Nem chua'),
                icon: const Icon(Icons.search_rounded, size: 18),
                label: const Text('Tìm Nem chua trên sàn'),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _theGioiThieu(ThemeData theme) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(18),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Container(
                  width: 52,
                  height: 52,
                  decoration: BoxDecoration(
                    color: OcopColors.xanhNhat,
                    borderRadius: BorderRadius.circular(14),
                  ),
                  child: const Icon(Icons.restaurant_menu_rounded, color: OcopColors.xanhOcop, size: 28),
                ),
                const SizedBox(width: 14),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
                        decoration: BoxDecoration(
                          color: OcopColors.vangNhat,
                          borderRadius: BorderRadius.circular(999),
                        ),
                        child: const Text(
                          'OCOP 4 sao • Thanh Hóa (36)',
                          style: TextStyle(
                            fontSize: 11.5,
                            fontWeight: FontWeight.w700,
                            color: OcopColors.vangChu,
                          ),
                        ),
                      ),
                      const SizedBox(height: 6),
                      Text(
                        'Nem chua xứ Thanh',
                        style: theme.textTheme.titleLarge?.copyWith(fontWeight: FontWeight.w700),
                      ),
                    ],
                  ),
                ),
              ],
            ),
            const SizedBox(height: 14),
            Text(
              'Món đặc sản nức tiếng đất Thanh Hóa với sắc hồng tự nhiên, vị chua thanh dịu nhẹ, '
              'độ giòn sần sật của bì lợn hòa quyện cùng vị cay nồng của tỏi, ớt và hương lá đinh lăng.',
              style: theme.textTheme.bodyMedium?.copyWith(color: OcopColors.chuPhu, height: 1.45),
            ),
          ],
        ),
      ),
    );
  }

  Widget _luoiThongTin(ThemeData theme) {
    const muc = <({IconData icon, String nhan, String giaTri})>[
      (icon: Icons.location_on_outlined, nhan: 'Xuất xứ', giaTri: 'Thanh Hóa (36)'),
      (icon: Icons.star_outline_rounded, nhan: 'Phân hạng', giaTri: 'OCOP 4 sao'),
      (icon: Icons.schedule_rounded, nhan: 'Ủ lên men', giaTri: '48 – 72 giờ'),
      (icon: Icons.ac_unit_rounded, nhan: 'Bảo quản', giaTri: '3 – 5°C (5–7 ngày)'),
    ];
    return GridView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      itemCount: muc.length,
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 2,
        mainAxisSpacing: 10,
        crossAxisSpacing: 10,
        childAspectRatio: 2.2,
      ),
      itemBuilder: (context, index) {
        final m = muc[index];
        return Card(
          margin: EdgeInsets.zero,
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
            child: Row(
              children: [
                Icon(m.icon, size: 20, color: OcopColors.xanhOcop),
                const SizedBox(width: 10),
                Expanded(
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(m.nhan, style: theme.textTheme.bodySmall?.copyWith(color: OcopColors.chuPhu)),
                      const SizedBox(height: 2),
                      Text(
                        m.giaTri,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: theme.textTheme.bodyMedium?.copyWith(fontWeight: FontWeight.w700),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  Widget _theQuyCach(ThemeData theme) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          children: [
            for (var i = 0; i < _dsQuyCach.length; i++) ...[
              _dongQuyCach(theme, i, _dsQuyCach[i]),
              if (i < _dsQuyCach.length - 1) const SizedBox(height: 8),
            ],
            const Divider(height: 24),
            Row(
              children: [
                Expanded(
                  child: Text('Số lượng', style: theme.textTheme.titleSmall?.copyWith(fontWeight: FontWeight.w600)),
                ),
                IconButton(
                  key: const Key('nutGiamSoLuongNem'),
                  tooltip: 'Giảm số lượng',
                  onPressed: _soLuong > 1 ? () => _doiSoLuong(-1) : null,
                  icon: const Icon(Icons.remove_circle_outline_rounded),
                ),
                SizedBox(
                  width: 32,
                  child: Text(
                    '$_soLuong',
                    key: const Key('soLuongNem'),
                    textAlign: TextAlign.center,
                    style: theme.textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w700),
                  ),
                ),
                IconButton(
                  key: const Key('nutTangSoLuongNem'),
                  tooltip: 'Tăng số lượng',
                  onPressed: _soLuong < 20 ? () => _doiSoLuong(1) : null,
                  icon: const Icon(Icons.add_circle_outline_rounded),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _dongQuyCach(ThemeData theme, int index, _QuyCachNem qc) {
    final dangChon = index == _chiSoQuyCach;
    return InkWell(
      key: Key('quyCach_${qc.id}'),
      borderRadius: BorderRadius.circular(12),
      onTap: () => setState(() => _chiSoQuyCach = index),
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
        decoration: BoxDecoration(
          color: dangChon ? OcopColors.xanhNhat : OcopColors.nenNhap,
          borderRadius: BorderRadius.circular(12),
          border: Border.all(color: dangChon ? OcopColors.xanhOcop : Colors.transparent),
        ),
        child: Row(
          children: [
            Icon(
              dangChon ? Icons.radio_button_checked_rounded : Icons.radio_button_off_rounded,
              size: 20,
              color: dangChon ? OcopColors.xanhOcop : OcopColors.chuPhu,
            ),
            const SizedBox(width: 10),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    qc.ten,
                    style: theme.textTheme.bodyMedium?.copyWith(
                      fontWeight: FontWeight.w700,
                      color: dangChon ? OcopColors.xanhOcop : OcopColors.chuChinh,
                    ),
                  ),
                  Text(qc.ghiChu, style: theme.textTheme.bodySmall?.copyWith(color: OcopColors.chuPhu)),
                ],
              ),
            ),
            Text(
              Formatting.tien(qc.gia),
              style: theme.textTheme.bodyMedium?.copyWith(
                fontWeight: FontWeight.w700,
                color: dangChon ? OcopColors.xanhOcop : OcopColors.chuChinh,
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _theNguyenLieu() {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            for (final nl in _nguyenLieu)
              Container(
                padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 7),
                decoration: BoxDecoration(
                  color: OcopColors.nenNhap,
                  borderRadius: BorderRadius.circular(999),
                ),
                child: Text(
                  nl,
                  style: const TextStyle(
                    fontSize: 13,
                    fontWeight: FontWeight.w600,
                    color: OcopColors.chuChinh,
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }

  Widget _theQuyTrinh(ThemeData theme) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          children: [
            for (var i = 0; i < _quyTrinh.length; i++) ...[
              Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Container(
                    width: 30,
                    height: 30,
                    alignment: Alignment.center,
                    decoration: const BoxDecoration(color: OcopColors.xanhNhat, shape: BoxShape.circle),
                    child: Text(
                      _quyTrinh[i].so,
                      style: const TextStyle(
                        fontSize: 12,
                        fontWeight: FontWeight.w700,
                        color: OcopColors.xanhOcop,
                      ),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          _quyTrinh[i].tieuDe,
                          style: theme.textTheme.bodyMedium?.copyWith(fontWeight: FontWeight.w700),
                        ),
                        const SizedBox(height: 3),
                        Text(
                          _quyTrinh[i].moTa,
                          style: theme.textTheme.bodySmall?.copyWith(color: OcopColors.chuPhu, height: 1.4),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
              if (i < _quyTrinh.length - 1) const SizedBox(height: 14),
            ],
          ],
        ),
      ),
    );
  }

  Widget _theThuongThuc(ThemeData theme) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Icon(Icons.tips_and_updates_outlined, color: OcopColors.vangOcop, size: 22),
            const SizedBox(width: 12),
            Expanded(
              child: Text(
                'Bóc sạch lớp lá chuối, thưởng thức trực tiếp chấm tương ớt cay xứ Thanh, '
                'ăn kèm lá đinh lăng, tỏi sống hoặc nướng sơ trên than hoa để dậy mùi thơm.',
                style: theme.textTheme.bodyMedium?.copyWith(color: OcopColors.chuChinh, height: 1.45),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _QuyCachNem {
  const _QuyCachNem({
    required this.id,
    required this.ten,
    required this.gia,
    required this.ghiChu,
  });

  final String id;
  final String ten;
  final int gia;
  final String ghiChu;
}

class _BuocCheBien {
  const _BuocCheBien({
    required this.so,
    required this.tieuDe,
    required this.moTa,
  });

  final String so;
  final String tieuDe;
  final String moTa;
}
