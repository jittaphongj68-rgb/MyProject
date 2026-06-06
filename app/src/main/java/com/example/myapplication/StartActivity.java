package com.example.myapplication; // *** เปลี่ยนให้ตรงกับโปรเจกต์ของคุณด้วยนะครับ ***

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class StartActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);

        Button btnStartGame = findViewById(R.id.btnStartGame);

        // เมื่อกดปุ่ม START GAME จะทำการกระโดดข้ามไปหน้าเล่นเกม (MainActivity)
        btnStartGame.setOnClickListener(v -> {
            Intent intent = new Intent(StartActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // ปิดหน้าเริ่มเกมทิ้งไปเลย เพื่อไม่ให้เวลากดปุ่ม Back แล้วเด้งกลับมาหน้านี้
        });
    }
}