
package com.example.seranggapedia;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;

public class SplashActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new android.os.Handler().postDelayed(() -> {
            Intent intent = new Intent(
                    SplashActivity.this,
                    HomeActivity.class
            );
            startActivity(intent);
            finish();
        }, 2500);
    }
}
