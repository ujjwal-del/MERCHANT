package com.hellocaptain.shop.bubblenavigation;

import android.graphics.Typeface;

import com.hellocaptain.shop.bubblenavigation.listener.BubbleNavigationChangeListener;

@SuppressWarnings("unused")
public interface IBubbleNavigation {
    void setNavigationChangeListener(BubbleNavigationChangeListener navigationChangeListener);

    void setTypeface(Typeface typeface);

    int getCurrentActiveItemPosition();

    void setCurrentActiveItem(int position);

    void setBadgeValue(int position, String value);

    void setTitle(int position, String value);
}
