package com.namangarg.androiddocumentscanandfilter;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.opencv.android.OpenCVLoader;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private static final int IMAGE_REQUEST = 1;
    private ShadowRemovalFilter shadowFilter;

    private Button btnLoad;
    private Button btnRemoveShadow;
    private ImageView imageView;
    private Bitmap currentBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Khởi tạo OpenCV độc lập (OpenCV Local SDK)
        if (!OpenCVLoader.initDebug()) {
            Toast.makeText(this, "Không thể kết nối với thư viện OpenCV!", Toast.LENGTH_LONG).show();
        }

        // Ánh xạ View từ layout
        btnLoad = findViewById(R.id.btnLoad);
        btnRemoveShadow = findViewById(R.id.btnRemoveShadow);
        imageView = findViewById(R.id.imageView);

        shadowFilter = new ShadowRemovalFilter();

        // Sự kiện click nút Chọn ảnh từ thư viện
        btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(intent, "Chọn hình ảnh tài liệu"), IMAGE_REQUEST);
            }
        });

        // Sự kiện click nút Thực hiện xóa bóng
        btnRemoveShadow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentBitmap != null) {
                    shadowFilter.getShadowFilteredImage(currentBitmap, new ShadowRemovalFilter.MyCallBack() {
                        @Override
                        public void onComplete(Bitmap filteredBitmap) {
                            // Cập nhật Bitmap đã xóa bóng lên giao diện
                            imageView.setImageBitmap(filteredBitmap);
                            currentBitmap = filteredBitmap;
                            Toast.makeText(MainActivity.this, "Đã gỡ bóng thành công!", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(MainActivity.this, "Vui lòng chọn một hình ảnh trước!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                // Lấy ảnh gốc dạng Bitmap từ URI đã chọn
                currentBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                imageView.setImageBitmap(currentBitmap);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Lỗi khi nạp hình ảnh!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}