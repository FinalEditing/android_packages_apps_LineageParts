/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.lineageparts.health;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;

import androidx.preference.PreferenceViewHolder;

import com.android.settingslib.widget.SliderPreference;

import com.google.android.material.slider.LabelFormatter;
import com.google.android.material.slider.Slider;

import lineageos.health.HealthInterface;

import org.lineageos.lineageparts.R;

public class ChargingLimitPreference extends SliderPreference
        implements Slider.OnSliderTouchListener {
    private static final String TAG = ChargingLimitPreference.class.getSimpleName();

    private static final int MIN_LIMIT = 70;
    private static final int MAX_LIMIT = 100;

    private Slider mSlider;

    private TextView mChargingLimitValue;

    private final HealthInterface mHealthInterface;

    public ChargingLimitPreference(final Context context, final AttributeSet attrs) {
        super(context, attrs);

        mHealthInterface = HealthInterface.getInstance(context);
    }

    @Override
    public void onBindViewHolder(final PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);

        mChargingLimitValue = (TextView) holder.findViewById(android.R.id.summary);
        mChargingLimitValue.setVisibility(View.VISIBLE);

        mSlider = (Slider) holder.findViewById(R.id.slider);
        mSlider.addOnSliderTouchListener(this);
        mSlider.setLabelBehavior(LabelFormatter.LABEL_FLOATING);
        mSlider.setStepSize(1);
        mSlider.setTickVisible(false);
        mSlider.setValueFrom(MIN_LIMIT);
        mSlider.setValueTo(MAX_LIMIT);

        int currLimit = clampLimit(getSetting());
        mSlider.setValue(currLimit);
        updateValue(currLimit);
    }

    @Override
    public void onStartTrackingTouch(final Slider slider) {
    }

    @Override
    public void onStopTrackingTouch(final Slider slider) {
        final int newLimit = (int) slider.getValue();

        setSetting(newLimit);
        updateValue(newLimit);
    }

    public void setValue(final int value) {
        final int clamped = clampLimit(value);
        if (mSlider != null) {
            mSlider.setValue(clamped);
        }
        updateValue(clamped);
    }

    private static int clampLimit(final int value) {
        return Math.max(MIN_LIMIT, Math.min(MAX_LIMIT, value));
    }

    protected int getSetting() {
        return mHealthInterface.getLimit();
    }

    protected void setSetting(final int chargingLimit) {
        mHealthInterface.setLimit(chargingLimit);
    }

    private void updateValue(final int value) {
        if (value > 0 && mChargingLimitValue != null) {
            mChargingLimitValue.setText(
                    getContext().getString(R.string.charging_control_limit_summary, value));
        }
    }
}
