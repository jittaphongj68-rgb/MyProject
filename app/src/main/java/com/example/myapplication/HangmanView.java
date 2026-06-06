package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;

public class HangmanView extends View {

    private int mistakes = 0;
    private Paint paint;
    private Paint redPaint;

    public HangmanView(Context context) {
        super(context);
        init();
    }

    public HangmanView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public HangmanView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setStrokeWidth(8f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setAntiAlias(true);

        redPaint = new Paint();
        redPaint.setColor(Color.RED);
        redPaint.setStrokeWidth(8f);
        redPaint.setStyle(Paint.Style.STROKE);
        redPaint.setAntiAlias(true);
    }

    public void setMistakes(int mistakes) {
        this.mistakes = mistakes;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawLine(50f, 500f, 350f, 500f, paint);
        canvas.drawLine(150f, 500f, 150f, 100f, paint);
        canvas.drawLine(150f, 100f, 350f, 100f, paint);
        canvas.drawLine(350f, 100f, 350f, 180f, paint);

        if (mistakes >= 1) canvas.drawCircle(350f, 220f, 40f, paint);
        if (mistakes >= 2) canvas.drawLine(350f, 260f, 350f, 400f, paint);
        if (mistakes >= 3) canvas.drawLine(350f, 290f, 280f, 330f, paint);
        if (mistakes >= 4) canvas.drawLine(350f, 290f, 420f, 330f, paint);
        if (mistakes >= 5) canvas.drawLine(350f, 400f, 280f, 480f, paint);
        if (mistakes >= 6) {
            canvas.drawLine(350f, 400f, 420f, 480f, redPaint);
            canvas.drawLine(335f, 210f, 345f, 220f, redPaint);
            canvas.drawLine(345f, 210f, 335f, 220f, redPaint);
            canvas.drawLine(355f, 210f, 365f, 220f, redPaint);
            canvas.drawLine(365f, 210f, 355f, 220f, redPaint);
        }
    }
}