package vn.edu.vhu.ltdd.gugugaga.admin.ui.batch;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Locale;

import vn.edu.vhu.ltdd.gugugaga.admin.AppConfig;
import vn.edu.vhu.ltdd.gugugaga.admin.R;
import vn.edu.vhu.ltdd.gugugaga.admin.model.ProductionBatch;

/**
 * Tạo ảnh thẻ QR (gồm mã QR, tên sản phẩm, ID lô và mã truy xuất) và lưu thành tệp PNG.
 * Đặt ở tầng ui vì dùng Canvas/Bitmap và MediaStore của Android.
 */
public final class BatchQrCard {
    private static final int CARD_WIDTH = 800;
    private static final int QR_SIZE = 540;
    private static final int PADDING = 48;
    private static final String THU_MUC_LUU = "OCOP_Gugugaga";

    private BatchQrCard() { }

    /** Tạo tên tệp PNG an toàn từ ID lô và mã truy xuất (dễ kiểm thử bằng JUnit). */
    public static String taoTenTep(int id, String maTruyXuat) {
        String maSach = maTruyXuat == null ? "" : maTruyXuat.trim().replaceAll("[^A-Za-z0-9_-]", "");
        if (maSach.isEmpty()) {
            return String.format(Locale.ROOT, "ocop_qr_lo_%d.png", Math.max(id, 0));
        }
        return String.format(Locale.ROOT, "ocop_qr_lo_%d_%s.png", Math.max(id, 0), maSach);
    }

    /** Vẽ ảnh thẻ QR nền trắng (dễ in và quét) gồm tiêu đề, mã QR, tên sản phẩm, ID và mã truy xuất. */
    static Bitmap taoAnhThe(Context ctx, ProductionBatch lo) {
        if (ctx == null || lo == null) return null;
        Bitmap qr = QrCode.tao(lo.duongDanTruyXuat, QR_SIZE);
        if (qr == null) return null;

        int textWidth = CARD_WIDTH - PADDING * 2;
        String tieuDe = ctx.getString(R.string.tieu_de_the_qr);
        String tenSp = (lo.tenSanPham == null || lo.tenSanPham.trim().isEmpty())
                ? "—" : lo.tenSanPham.trim();
        String dongId = ctx.getString(R.string.nhan_id_lo, lo.id);
        String dongMa = ctx.getString(R.string.nhan_ma_truy_xuat_the,
                lo.maTruyXuat == null ? "" : lo.maTruyXuat.trim());

        TextPaint titlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.parseColor("#1B5E20"));
        titlePaint.setTextSize(34f);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextAlign(Paint.Align.CENTER);

        TextPaint namePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        namePaint.setColor(Color.parseColor("#1A1C1E"));
        namePaint.setTextSize(36f);
        namePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        StaticLayout nameLayout = StaticLayout.Builder
                .obtain(tenSp, 0, tenSp.length(), namePaint, textWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(6f, 1f)
                .build();

        TextPaint idPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        idPaint.setColor(Color.parseColor("#44474E"));
        idPaint.setTextSize(28f);
        idPaint.setTextAlign(Paint.Align.CENTER);

        TextPaint codePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        codePaint.setColor(Color.parseColor("#111418"));
        codePaint.setTextSize(28f);
        codePaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        codePaint.setTextAlign(Paint.Align.CENTER);

        int height = PADDING
                + 46   // tiêu đề
                + 28   // khoảng cách
                + QR_SIZE
                + 32   // khoảng cách dưới QR
                + nameLayout.getHeight()
                + 20
                + 36   // ID lô
                + 14
                + 36   // Mã truy xuất
                + PADDING;

        Bitmap card = Bitmap.createBitmap(CARD_WIDTH, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(card);
        canvas.drawColor(Color.WHITE);

        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setColor(Color.parseColor("#D0D7DE"));
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(4f);
        canvas.drawRoundRect(new RectF(16f, 16f, CARD_WIDTH - 16f, height - 16f), 28f, 28f, borderPaint);

        float centerX = CARD_WIDTH / 2f;
        float y = PADDING + 34f;
        canvas.drawText(tieuDe, centerX, y, titlePaint);

        y += 38f;
        float qrLeft = (CARD_WIDTH - QR_SIZE) / 2f;
        canvas.drawBitmap(qr, qrLeft, y, null);

        y += QR_SIZE + 32f;
        canvas.save();
        canvas.translate(PADDING, y);
        nameLayout.draw(canvas);
        canvas.restore();

        y += nameLayout.getHeight() + 36f;
        canvas.drawText(dongId, centerX, y, idPaint);

        y += 44f;
        canvas.drawText(dongMa, centerX, y, codePaint);

        qr.recycle();
        return card;
    }

    /** Lưu ảnh PNG vào thư viện máy (Android 10+) hoặc thư mục ảnh của app (Android 7–9). */
    static String luuVaoThietBi(Context ctx, Bitmap bitmap, String tenTep) {
        if (ctx == null || bitmap == null || tenTep == null || tenTep.isEmpty()) return null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = ctx.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, tenTep);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            values.put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + File.separator + THU_MUC_LUU);
            values.put(MediaStore.Images.Media.IS_PENDING, 1);

            Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) return null;
            try (OutputStream os = resolver.openOutputStream(uri)) {
                if (os == null || !bitmap.compress(Bitmap.CompressFormat.PNG, 100, os)) {
                    resolver.delete(uri, null, null);
                    return null;
                }
            } catch (IOException e) {
                Log.w(AppConfig.TAG, "Không ghi được ảnh QR vào MediaStore", e);
                resolver.delete(uri, null, null);
                return null;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            resolver.update(uri, done, null, null);
            return Environment.DIRECTORY_PICTURES + "/" + THU_MUC_LUU + "/" + tenTep;
        }

        File dir = new File(ctx.getExternalFilesDir(Environment.DIRECTORY_PICTURES), THU_MUC_LUU);
        if (!dir.exists() && !dir.mkdirs()) return null;
        File file = new File(dir, tenTep);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)) return null;
            return file.getAbsolutePath();
        } catch (IOException e) {
            Log.w(AppConfig.TAG, "Không ghi được ảnh QR", e);
            return null;
        }
    }
}
