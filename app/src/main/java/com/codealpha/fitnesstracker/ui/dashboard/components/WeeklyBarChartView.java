package com.codealpha.fitnesstracker.ui.dashboard.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.codealpha.fitnesstracker.R;

import java.util.Locale;

public class WeeklyBarChartView extends View {

    private static final int DAYS_COUNT = 7;

    private final Paint barPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint trackPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint labelPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint valuePaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF trackRect = new RectF();
    private final RectF barRect = new RectF();

    private int[] values = new int[DAYS_COUNT];

    private String[] labels = {
            "Mon",
            "Tue",
            "Wed",
            "Thu",
            "Fri",
            "Sat",
            "Sun"
    };

    private int maximumValue = 1;
    private float density;

    public WeeklyBarChartView(Context context) {
        super(context);
        initialize();
    }

    public WeeklyBarChartView(
            Context context,
            @Nullable AttributeSet attrs
    ) {
        super(context, attrs);
        initialize();
    }

    public WeeklyBarChartView(
            Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        initialize();
    }

    private void initialize() {

        density = getResources()
                .getDisplayMetrics()
                .density;

        barPaint.setColor(
                ContextCompat.getColor(
                        getContext(),
                        R.color.primary
                )
        );

        trackPaint.setColor(
                ContextCompat.getColor(
                        getContext(),
                        R.color.progress_track
                )
        );

        labelPaint.setColor(
                ContextCompat.getColor(
                        getContext(),
                        R.color.text_secondary
                )
        );

        labelPaint.setTextSize(dpToPx(11));
        labelPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint.setColor(
                ContextCompat.getColor(
                        getContext(),
                        R.color.text_primary
                )
        );

        valuePaint.setTextSize(dpToPx(10));
        valuePaint.setTextAlign(Paint.Align.CENTER);

        // setMinimumHeight requires an integer.
        setMinimumHeight(dpToPxInt(210));
    }

    public void setData(
            int[] newValues,
            String[] newLabels
    ) {
        if (
                newValues == null
                        || newValues.length != DAYS_COUNT
        ) {
            return;
        }

        values = newValues.clone();

        if (
                newLabels != null
                        && newLabels.length == DAYS_COUNT
        ) {
            labels = newLabels.clone();
        }

        maximumValue = 1;

        for (int value : values) {
            maximumValue = Math.max(
                    maximumValue,
                    value
            );
        }

        invalidate();
    }

    public void setBarColor(
            @ColorInt int color
    ) {
        barPaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(
            @NonNull Canvas canvas
    ) {
        super.onDraw(canvas);

        float chartLeft = dpToPx(8);
        float chartRight =
                getWidth() - dpToPx(8);

        float chartTop = dpToPx(28);
        float chartBottom =
                getHeight() - dpToPx(36);

        float chartWidth =
                chartRight - chartLeft;

        float chartHeight =
                chartBottom - chartTop;

        float groupWidth =
                chartWidth / DAYS_COUNT;

        float barWidth =
                groupWidth * 0.52f;

        float cornerRadius =
                dpToPx(7);

        for (
                int index = 0;
                index < DAYS_COUNT;
                index++
        ) {
            float centerX =
                    chartLeft
                            + groupWidth * index
                            + groupWidth / 2f;

            float barLeft =
                    centerX - barWidth / 2f;

            float barRight =
                    centerX + barWidth / 2f;

            trackRect.set(
                    barLeft,
                    chartTop,
                    barRight,
                    chartBottom
            );

            canvas.drawRoundRect(
                    trackRect,
                    cornerRadius,
                    cornerRadius,
                    trackPaint
            );

            float percentage =
                    values[index]
                            / (float) maximumValue;

            float filledHeight =
                    chartHeight * percentage;

            if (values[index] > 0) {
                filledHeight = Math.max(
                        filledHeight,
                        dpToPx(8)
                );
            }

            float filledBarTop =
                    chartBottom - filledHeight;

            barRect.set(
                    barLeft,
                    filledBarTop,
                    barRight,
                    chartBottom
            );

            canvas.drawRoundRect(
                    barRect,
                    cornerRadius,
                    cornerRadius,
                    barPaint
            );

            canvas.drawText(
                    formatValue(values[index]),
                    centerX,
                    chartTop - dpToPx(8),
                    valuePaint
            );

            canvas.drawText(
                    labels[index],
                    centerX,
                    getHeight() - dpToPx(10),
                    labelPaint
            );
        }
    }

    private String formatValue(int value) {

        if (value >= 1000) {

            if (value % 1000 == 0) {
                return value / 1000 + "k";
            }

            return String.format(
                    Locale.getDefault(),
                    "%.1fk",
                    value / 1000f
            );
        }

        return String.valueOf(value);
    }

    private float dpToPx(float dp) {
        return dp * density;
    }

    private int dpToPxInt(float dp) {
        return Math.round(dp * density);
    }
}