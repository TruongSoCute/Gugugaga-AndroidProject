import 'package:flutter/material.dart';

import '../data/api_client.dart';
import '../data/issue_report_repository.dart';
import '../data/image_upload_repository.dart';
import '../data/traceability_repository.dart';
import '../models/issue_report.dart';
import '../utils/validation.dart';
import '../widgets/dialogs.dart';
import 'image_picker.dart';

/// Báo hàng nghi giả / sai mô tả (POST /bao-cao-vi-pham). Mở từ hành trình lô (có sẵn mã lô)
/// hoặc từ chi tiết sản phẩm. Ảnh tùy chọn. Thành công thì pop trả `true`.
class IssueReportScreen extends StatefulWidget {
  const IssueReportScreen({
    super.key,
    required this.sanPhamId,
    required this.tenSanPham,
    this.maTruyXuat,
    this.repository,
    this.taiAnhRepository,
  });

  final int sanPhamId;
  final String tenSanPham;
  final String? maTruyXuat;
  final IssueReportRepository? repository;
  final ImageUploadRepository? taiAnhRepository;

  @override
  State<IssueReportScreen> createState() => _IssueReportScreenState();
}

class _IssueReportScreenState extends State<IssueReportScreen> {
  late final IssueReportRepository _repo =
      widget.repository ?? IssueReportRepository(ApiClient.macDinh);
  late final ImageUploadRepository _anhRepo =
      widget.taiAnhRepository ?? ImageUploadRepository(ApiClient.macDinh);

  final _formKey = GlobalKey<FormState>();
  final _noiDung = TextEditingController();
  late final _ma = TextEditingController(text: widget.maTruyXuat ?? '');

  String? _loai;
  UploadedImage? _anh;
  bool _khoAnhChuaSan = false;
  bool _dangTaiAnh = false;
  bool _dangGui = false;

  @override
  void dispose() {
    _noiDung.dispose();
    _ma.dispose();
    super.dispose();
  }

  Future<void> _chonAnh() async {
    setState(() => _dangTaiAnh = true);
    final anh = await chonVaTaiAnh(
      context,
      repository: _anhRepo,
      mucDich: 'phan-anh',
      khiChuaCauHinh: () => _khoAnhChuaSan = true,
    );
    if (!mounted) return;
    setState(() {
      _dangTaiAnh = false;
      if (anh != null) _anh = anh;
    });
  }

  Future<void> _gui() async {
    if (!_formKey.currentState!.validate()) return;

    setState(() => _dangGui = true);

    try {
      await _repo.guiPhanAnh(
        sanPhamId: widget.sanPhamId,
        loai: _loai!,
        noiDung: _noiDung.text,
        maTruyXuat: _ma.text.trim().isEmpty
            ? null
            : TraceabilityRepository.tachMa(_ma.text),
        anhUrl: _anh?.url,
      );

      if (!mounted) return;
      Navigator.pop(context, true);
    } on ApiException catch (e) {
      if (!mounted) return;
      setState(() => _dangGui = false);
      thongBao(context, e.thongDiepDayDu);
    }
  }

  InputDecoration _inputDecoration({
    required String label,
    String? hint,
    String? helper,
  }) {
    return InputDecoration(
      labelText: label,
      hintText: hint,
      helperText: helper,
      filled: true,
      fillColor: Theme.of(context).colorScheme.surfaceContainerHighest,
      contentPadding: const EdgeInsets.symmetric(
        horizontal: 16,
        vertical: 16,
      ),
      border: OutlineInputBorder(
        borderRadius: BorderRadius.circular(14),
        borderSide: BorderSide.none,
      ),
      enabledBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(14),
        borderSide: BorderSide.none,
      ),
      focusedBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(14),
        borderSide: BorderSide(
          color: Theme.of(context).colorScheme.primary,
          width: 1.5,
        ),
      ),
      errorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(14),
        borderSide: BorderSide(
          color: Theme.of(context).colorScheme.error,
        ),
      ),
      focusedErrorBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(14),
        borderSide: BorderSide(
          color: Theme.of(context).colorScheme.error,
          width: 1.5,
        ),
      ),
    );
  }

  Widget _tieuDeNhom({
    required IconData icon,
    required String title,
    String? subtitle,
  }) {
    final theme = Theme.of(context);

    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Container(
          width: 36,
          height: 36,
          decoration: BoxDecoration(
            color: theme.colorScheme.primaryContainer,
            borderRadius: BorderRadius.circular(10),
          ),
          child: Icon(
            icon,
            size: 19,
            color: theme.colorScheme.onPrimaryContainer,
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                title,
                style: theme.textTheme.titleSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              if (subtitle != null) ...[
                const SizedBox(height: 3),
                Text(
                  subtitle,
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: theme.colorScheme.onSurfaceVariant,
                  ),
                ),
              ],
            ],
          ),
        ),
      ],
    );
  }

  Widget _theAnhMinhChung(ThemeData theme) {
    final colorScheme = theme.colorScheme;

    if (_khoAnhChuaSan) {
      return Container(
        padding: const EdgeInsets.all(14),
        decoration: BoxDecoration(
          color: colorScheme.surfaceContainerHighest,
          borderRadius: BorderRadius.circular(14),
        ),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(
              Icons.info_outline,
              color: colorScheme.onSurfaceVariant,
            ),
            const SizedBox(width: 10),
            Expanded(
              child: Text(
                'Máy chủ chưa cấu hình lưu ảnh; bạn vẫn gửi được phản ánh không kèm ảnh.',
                style: theme.textTheme.bodySmall,
              ),
            ),
          ],
        ),
      );
    }

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (_anh != null) ...[
          ClipRRect(
            borderRadius: BorderRadius.circular(14),
            child: Stack(
              children: [
                Image.memory(
                  _anh!.bytes,
                  width: double.infinity,
                  height: 190,
                  fit: BoxFit.cover,
                ),
                Positioned(
                  top: 8,
                  right: 8,
                  child: IconButton.filled(
                    onPressed: _dangGui || _dangTaiAnh
                        ? null
                        : () => setState(() => _anh = null),
                    tooltip: 'Xóa ảnh',
                    style: IconButton.styleFrom(
                      backgroundColor: Colors.black54,
                      foregroundColor: Colors.white,
                    ),
                    icon: const Icon(Icons.close),
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 10),
        ],
        OutlinedButton.icon(
          onPressed: _dangTaiAnh || _dangGui ? null : _chonAnh,
          style: OutlinedButton.styleFrom(
            minimumSize: const Size.fromHeight(52),
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(14),
            ),
          ),
          icon: _dangTaiAnh
              ? const SizedBox(
                  width: 18,
                  height: 18,
                  child: CircularProgressIndicator(strokeWidth: 2),
                )
              : Icon(
                  _anh == null
                      ? Icons.add_a_photo_outlined
                      : Icons.edit_outlined,
                ),
          label: Text(
            _dangTaiAnh
                ? 'Đang tải ảnh...'
                : _anh == null
                    ? 'Thêm ảnh minh chứng'
                    : 'Thay đổi ảnh',
          ),
        ),
      ],
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Phản ánh sản phẩm'),
        centerTitle: true,
      ),
      body: SafeArea(
        child: Form(
          key: _formKey,
          child: SingleChildScrollView(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 24),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Container(
                  padding: const EdgeInsets.all(16),
                  decoration: BoxDecoration(
                    color: colorScheme.primaryContainer.withValues(
                      alpha: 0.45,
                    ),
                    borderRadius: BorderRadius.circular(16),
                  ),
                  child: Row(
                    children: [
                      Container(
                        width: 44,
                        height: 44,
                        decoration: BoxDecoration(
                          color: colorScheme.surface,
                          borderRadius: BorderRadius.circular(12),
                        ),
                        child: Icon(
                          Icons.inventory_2_outlined,
                          color: colorScheme.primary,
                          size: 24,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              'Sản phẩm đang phản ánh',
                              style: theme.textTheme.bodySmall?.copyWith(
                                color: colorScheme.onSurfaceVariant,
                              ),
                            ),
                            const SizedBox(height: 4),
                            Text(
                              widget.tenSanPham,
                              style: theme.textTheme.titleMedium?.copyWith(
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 28),
                _tieuDeNhom(
                  icon: Icons.report_problem_outlined,
                  title: 'Nội dung phản ánh',
                ),
                const SizedBox(height: 18),
                DropdownButtonFormField<String>(
                  key: const Key('oLoaiPhanAnh'),
                  initialValue: _loai,
                  isExpanded: true,
                  decoration: _inputDecoration(
                    label: 'Loại phản ánh *',
                    hint: 'Chọn loại phản ánh',
                  ),
                  items: [
                    for (final l in IssueReportType.tatCa)
                      DropdownMenuItem(
                        value: l,
                        child: Text(IssueReportType.ten(l)),
                      ),
                  ],
                  onChanged: (v) => setState(() => _loai = v),
                  validator: (v) =>
                      v == null ? 'Vui lòng chọn loại phản ánh' : null,
                ),
                const SizedBox(height: 18),
                TextFormField(
                  key: const Key('oMaLoPhanAnh'),
                  controller: _ma,
                  textCapitalization: TextCapitalization.characters,
                  decoration: _inputDecoration(
                    label: 'Mã lô trên bao bì',
                    hint: 'Nhập mã lô sản phẩm',
                    helper: 'Không bắt buộc',
                  ),
                  validator: (v) =>
                      (v == null ||
                          v.trim().isEmpty ||
                          TraceabilityRepository.tachMa(v) != null)
                      ? null
                      : 'Mã gồm 20 ký tự 0–9, A–F',
                ),
                const SizedBox(height: 18),
                TextFormField(
                  key: const Key('oNoiDungPhanAnh'),
                  controller: _noiDung,
                  maxLines: 5,
                  maxLength: 2000,
                  textCapitalization: TextCapitalization.sentences,
                  textInputAction: TextInputAction.newline,
                  decoration: _inputDecoration(
                    label: 'Mô tả vấn đề *',
                    hint: 'Ví dụ: bao bì khác ảnh, mã QR không khớp sản phẩm...',
                  ),
                  validator: (v) {
                    final loi = Validation.batBuoc(
                          v,
                          'nội dung phản ánh',
                        ) ??
                        Validation.doDaiToiDa(v, 2000);

                    if (loi != null) return loi;

                    return v!.trim().length < 10
                        ? 'Mô tả cụ thể hơn (ít nhất 10 ký tự)'
                        : null;
                  },
                ),
                const SizedBox(height: 28),
                _tieuDeNhom(
                  icon: Icons.photo_camera_outlined,
                  title: 'Ảnh minh chứng',
                  subtitle: 'Không bắt buộc',
                ),
                const SizedBox(height: 16),
                _theAnhMinhChung(theme),
                const SizedBox(height: 28),
                FilledButton(
                  key: const Key('nutGuiPhanAnh'),
                  onPressed: _dangGui || _dangTaiAnh ? null : _gui,
                  style: FilledButton.styleFrom(
                    minimumSize: const Size.fromHeight(54),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(14),
                    ),
                    textStyle: theme.textTheme.titleSmall?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  child: _dangGui
                      ? const Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            SizedBox(
                              width: 20,
                              height: 20,
                              child: CircularProgressIndicator(
                                strokeWidth: 2,
                                color: Colors.white,
                              ),
                            ),
                            SizedBox(width: 12),
                            Text('Đang gửi phản ánh...'),
                          ],
                        )
                      : const Row(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Icon(Icons.send_outlined, size: 19),
                            SizedBox(width: 8),
                            Text('Gửi phản ánh'),
                          ],
                        ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
