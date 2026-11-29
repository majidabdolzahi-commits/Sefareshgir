package com.sefareshgir.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import android.database.Cursor;

import java.util.ArrayList;
import java.util.Locale;

public class OrderActivity extends Activity {

    private Database db;

    private LinearLayout cartLayout;
    private Spinner customerSpinner;
    private Spinner productSpinner;

    private EditText quantityField;
    private EditText paidField;

    private TextView priceView;
    private TextView stockView;
    private TextView totalView;
    private TextView cartCountView;

    private ArrayList<Long> customerIds = new ArrayList<>();
    private ArrayList<Long> productIds = new ArrayList<>();
    private ArrayList<String> productNames = new ArrayList<>();
    private ArrayList<Long> productPrices = new ArrayList<>();
    private ArrayList<Long> productBuys = new ArrayList<>();
    private ArrayList<Integer> productStocks = new ArrayList<>();

    private ArrayList<CartLine> cart = new ArrayList<>();

    private long total = 0;

    private final int GREEN = Color.rgb(7, 91, 67);
    private final int DARK = Color.rgb(35, 48, 43);
    private final int BACKGROUND = Color.rgb(245, 247, 246);
    private final int GRAY = Color.rgb(110, 120, 115);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = new Database(this);

        showScreen();
        loadCustomers();
        loadProducts();
        updateCart();
    }

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private TextView text(
            String value,
            int size,
            int color,
            boolean bold) {

        TextView view = new TextView(this);

        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        view.setTextDirection(View.TEXT_DIRECTION_RTL);

        if (bold) {
            view.setTypeface(null, Typeface.BOLD);
        }

        return view;
    }

    private void styleButton(Button button, int color) {

        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setTextSize(14);
        button.setTypeface(null, Typeface.BOLD);
        button.setBackground(shape(color, 12));
        button.setPadding(dp(12), dp(10), dp(12), dp(10));
    }

    private LinearLayout card() {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(15), dp(15), dp(15), dp(15));
        layout.setBackground(shape(Color.WHITE, 16));
        layout.setElevation(dp(2));
        layout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        -1,
                        -2
                );

        params.setMargins(0, 0, 0, dp(14));

        layout.setLayoutParams(params);

        return layout;
    }

    private void addLabel(LinearLayout parent, String value) {

        TextView label = text(value, 14, DARK, true);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, dp(8), 0, dp(6));

        parent.addView(label, params);
    }

    private void showScreen() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BACKGROUND);

        LinearLayout root = new LinearLayout(this);
                root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(24));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        scroll.addView(root);

        // سربرگ

        LinearLayout header = card();
        header.setBackground(shape(GREEN, 18));

        TextView title = text(
                "ثبت سفارش جدید",
                23,
                Color.WHITE,
                true
        );

        title.setGravity(Gravity.CENTER);
        header.addView(title);

        TextView subtitle = text(
                "مدیریت سفارش و فروشگاه",
                13,
                Color.rgb(220, 240, 230),
                false
        );

        subtitle.setGravity(Gravity.CENTER);
        header.addView(subtitle);

        root.addView(header);

        // انتخاب مشتری

        LinearLayout customerCard = card();

        customerCard.addView(
                text("اطلاعات مشتری", 18, GREEN, true)
        );

        addLabel(customerCard, "انتخاب مشتری");

        customerSpinner = new Spinner(this);
        customerSpinner.setMinimumHeight(dp(48));

        customerCard.addView(customerSpinner);
        root.addView(customerCard);

        // انتخاب کالا

        LinearLayout productCard = card();

        productCard.addView(
                text("انتخاب محصول", 18, GREEN, true)
        );

        addLabel(productCard, "نام کالا");

        productSpinner = new Spinner(this);
        productSpinner.setMinimumHeight(dp(48));

        productCard.addView(productSpinner);

        priceView = text(
                "قیمت فروش: ۰ ریال",
                15,
                GREEN,
                true
        );

        priceView.setPadding(0, dp(12), 0, dp(4));
        productCard.addView(priceView);

        stockView = text(
                "موجودی: ۰ عدد",
                14,
                GRAY,
                false
        );

        productCard.addView(stockView);

        addLabel(productCard, "ت
                    // مبلغ کل

        LinearLayout totalCard = card();

        totalView = text(
                "مبلغ کل سفارش: ۰ ریال",
                19,
                GREEN,
                true
        );

        totalView.setGravity(Gravity.CENTER);
        totalView.setPadding(dp(8), dp(18), dp(8), dp(18));

        totalCard.addView(totalView);
        root.addView(totalCard);

        // مبلغ پرداختی

        LinearLayout paymentCard = card();

        paymentCard.addView(
                text("ثبت پرداخت", 18, GREEN, true)
        );

        addLabel(paymentCard, "مبلغ پرداختی (ریال)");

        paidField = new EditText(this);
        paidField.setSingleLine(true);
        paidField.setTextSize(15);
        paidField.setHint("مبلغ دریافتی از مشتری");

        paidField.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        paidField.setPadding(
                dp(12), dp(10), dp(12), dp(10)
        );

        paidField.setBackground(shape(BACKGROUND, 12));

        paymentCard.addView(paidField);

        Button saveButton = new Button(this);

        saveButton.setText("ثبت نهایی سفارش");
        styleButton(saveButton, GREEN);

        LinearLayout.LayoutParams saveParams =
                new LinearLayout.LayoutParams(-1, -2);

        saveParams.setMargins(0, dp(18), 0, dp(8));

        paymentCard.addView(saveButton, saveParams);

        root.addView(paymentCard);

        saveButton.setOnClickListener(v -> saveOrder());

        updateCart();

        setContentView(scroll);
    }
