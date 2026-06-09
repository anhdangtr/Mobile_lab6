package com.namangarg.androiddocumentscanandfilter;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;

import org.opencv.android.Utils;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.imgproc.Imgproc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ShadowRemovalFilter {

    private final Executor executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    public interface MyCallBack {
        void onComplete(Bitmap bitmap);
    }

    public void getShadowFilteredImage(final Bitmap bitMap, final MyCallBack callBack) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                // Khởi tạo Mat từ Bitmap nguồn
                Mat srcArry = new Mat();
                Utils.bitmapToMat(bitMap, srcArry);

                // Chuyển đổi không gian màu từ BGR sang HSV để xử lý kênh độ sáng độc lập
                Imgproc.cvtColor(srcArry, srcArry, Imgproc.COLOR_BGR2HSV);

                List<Mat> bgrPlanes = new ArrayList<>();
                List<Mat> list = new ArrayList<>();
                List<Mat> result = new ArrayList<>();

                // Tách các kênh màu (H, S, V)
                Core.split(srcArry, bgrPlanes);

                // Giữ lại kênh H (0) và kênh S (1) để gộp lại sau
                result.add(bgrPlanes.get(0));
                result.add(bgrPlanes.get(1));

                // Lấy riêng kênh V (2) - độ sáng để xử lý xóa bóng
                list.add(bgrPlanes.get(2));

                for (Mat mat : list) {
                    Mat dilatedImg = new Mat();
                    // Tạo một kernel kích thước 7x7
                    Mat kernel = Mat.ones(7, 7, CvType.CV_32F);

                    // Giãn nở ảnh nhằm lấp đầy các nét chữ, giữ lại cấu trúc phông nền đổ bóng
                    Imgproc.dilate(mat, dilatedImg, kernel);

                    // Làm mịn phông nền ước lượng bằng Median Blur
                    Imgproc.medianBlur(dilatedImg, dilatedImg, 21);

                    Mat diff = new Mat();
                    // Tính độ lệch tuyệt đối giữa ảnh kênh V gốc và ảnh nền đã làm mịn
                    Core.absdiff(mat, dilatedImg, diff);

                    // Đảo ngược màu sắc để đưa nền về trạng thái sáng
                    Core.bitwise_not(diff, diff);

                    Mat norm = diff.clone();
                    // Chuẩn hóa dải giá trị từ 0 đến 255 để tăng cường độ tương phản
                    Core.normalize(diff, norm, 0, 255, Core.NORM_MINMAX, CvType.CV_8UC1);

                    // Thêm kênh V đã xử lý sạch bóng vào danh sách kết quả
                    result.add(norm);
                }

                Mat resultNorm = new Mat();
                // Gộp lại 3 kênh màu sau khi kênh V đã được làm sạch bóng
                Core.merge(result, resultNorm);

                // Chuyển không gian màu ngược lại từ HSV về BGR để hiển thị đúng màu sắc
                Imgproc.cvtColor(resultNorm, resultNorm, Imgproc.COLOR_HSV2BGR);

                // Tạo Bitmap đích và chuyển đổi dữ liệu từ Mat sang Bitmap
                final Bitmap resUlt = Bitmap.createBitmap(srcArry.cols(), srcArry.rows(), Bitmap.Config.ARGB_8888);
                Utils.matToBitmap(resultNorm, resUlt);

                // Đẩy kết quả hiển thị về Main Thread thông qua callback
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (callBack != null) {
                            callBack.onComplete(resUlt);
                        }
                    }
                });
            }
        });
    }
}