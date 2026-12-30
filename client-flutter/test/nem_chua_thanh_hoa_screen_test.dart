import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:ocop_client/data/api_client.dart';
import 'package:ocop_client/data/product_repository.dart';
import 'package:ocop_client/screens/nem_chua_thanh_hoa_screen.dart';
import 'package:ocop_client/screens/product_list_screen.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  setUp(() => SharedPreferences.setMockInitialValues({}));

  group('Màn hình Nem chua Thanh Hóa (màn hình 36)', () {
    testWidgets('hiển thị thông tin đặc sản, chọn quy cách và tính tổng tiền', (tester) async {
      await tester.pumpWidget(const MaterialApp(home: NemChuaThanhHoaScreen()));

      expect(find.text('Nem chua Thanh Hóa'), findsOneWidget);
      expect(find.text('Đặc sản 36'), findsOneWidget);
      expect(find.byKey(const Key('tongTienNem')), findsOneWidget);
      expect(find.text('45.000 đ'), findsWidgets);

      final hop20 = find.byKey(const Key('quyCach_hop-20'));
      await tester.ensureVisible(hop20);
      await tester.tap(hop20);
      await tester.pump();
      expect(
        tester.widget<Text>(find.byKey(const Key('tongTienNem'))).data,
        '85.000 đ',
      );

      final nutTang = find.byKey(const Key('nutTangSoLuongNem'));
      await tester.ensureVisible(nutTang);
      await tester.tap(nutTang);
      await tester.pump();
      expect(tester.widget<Text>(find.byKey(const Key('soLuongNem'))).data, '2');
      expect(
        tester.widget<Text>(find.byKey(const Key('tongTienNem'))).data,
        '170.000 đ',
      );

      final nutGiam = find.byKey(const Key('nutGiamSoLuongNem'));
      await tester.tap(nutGiam);
      await tester.pump();
      expect(tester.widget<Text>(find.byKey(const Key('soLuongNem'))).data, '1');
      expect(
        tester.widget<Text>(find.byKey(const Key('tongTienNem'))).data,
        '85.000 đ',
      );
    });

    testWidgets('mở từ danh sách sản phẩm và trả từ khóa tìm kiếm Nem chua', (tester) async {
      final tuKhoaDaGui = <String?>[];
      final api = ApiClient(
        baseUrl: 'http://may-chu',
        client: MockClient((req) async {
          if (req.url.path == '/vung-nguyen-lieu') {
            return http.Response.bytes(utf8.encode('[]'), 200);
          }
          if (req.url.path == '/san-pham') {
            tuKhoaDaGui.add(req.url.queryParameters['tuKhoa']);
            return http.Response.bytes(
              utf8.encode('{"duLieu":[],"phanTrang":{"trang":1,"kichThuoc":100,"tong":0}}'),
              200,
            );
          }
          return http.Response('', 404);
        }),
      );

      await tester.pumpWidget(MaterialApp(home: ProductListScreen(repository: ProductRepository(api))));
      await tester.pumpAndSettle();

      await tester.tap(find.byKey(const Key('nutNemChuaThanhHoa')));
      await tester.pumpAndSettle();
      expect(find.byType(NemChuaThanhHoaScreen), findsOneWidget);

      await tester.tap(find.byKey(const Key('nutTimNemChua')));
      await tester.pumpAndSettle();

      expect(find.byType(NemChuaThanhHoaScreen), findsNothing);
      expect(tuKhoaDaGui, contains('Nem chua'));
    });
  });
}
