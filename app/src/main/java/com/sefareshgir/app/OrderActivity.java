package com.sefareshgir.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import android.database.Cursor;

import java.util.ArrayList;
import java.util.Locale;

public class OrderActivity extends Activity {

    private Database db;

    private LinearLayout root;
    private LinearLayout cartLayout;

    private Spinner customerSpinner;
    private Spinner productSpinner;

    private EditText quantityField;
    private EditText paidField;

    private TextView priceView;
    private TextView stockView;
    private TextView totalView;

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

    private String money(long value) {
        return String.format(
                Locale.US,
                "%,d",
                value
        );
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
                new LinearLayout.LayoutParams(-1, -2);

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

        root = new LinearLayout(this);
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

        // مشتری

        LinearLayout customerCard = card();

        customerCard.addView(
                text("اطلاعات مشتری", 18, GREEN, true)
        );

        addLabel(customerCard, "انتخاب مشتری");

        customerSpinner = new Spinner(this);
        customerSpinner.setMinimumHeight(dp(48));

        customerCard.addView(customerSpinner);
        root.addView(customerCard);

        // محصول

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

        addLabel(productCard, "تعداد کالا");

        quantityField = new EditText(this);
        quantityField.setSingleLine(true);
        quantityField.setTextSize(15);
        quantityField.setHint("تعداد موردنظر");

        quantityField.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        quantityField.setPadding(
                dp(12), dp(10), dp(12), dp(10)
        );

        quantityField.setBackground(shape(BACKGROUND, 12));

        productCard.addView(quantityField);

        Button addButton = new Button(this);

        addButton.setText("افزودن به سبد سفارش");
        styleButton(addButton, GREEN);

        LinearLayout.LayoutParams addParams =
                new LinearLayout.LayoutParams(-1, -2);

        addParams.setMargins(0, dp(14), 0, 0);

        productCard.addView(addButton, addParams);

        root.addView(productCard);

        addButton.setOnClickListener(v -> addToCart());

        // سبد خرید

        LinearLayout cartCard = card();

        cartCard.addView(
                text("سبد سفارش", 19, GREEN, true)
        );

        cartLayout = new LinearLayout(this);
        cartLayout.setOrientation(LinearLayout.VERTICAL);

        cartCard.addView(cartLayout);

        root.addView(cartCard);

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

        // پرداخت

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

        productSpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        updateProductInfo();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );

        setContentView(scroll);
    }

    // بارگذاری مشتریان

    private void loadCustomers() {

        customerIds.clear();

        ArrayList<String> names = new ArrayList<>();

        names.add("مشتری متفرقه");
        customerIds.add(0L);

        Cursor cursor = db.customers();

        try {

            while (cursor.moveToNext()) {

                customerIds.add(
                        cursor.getLong(
                                cursor.getColumnIndexOrThrow("id")
                        )
                );

                names.add(
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("name")
                        )
                );
            }

        } finally {
            cursor.close();
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        names
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        customerSpinner.setAdapter(adapter);
    }

    // بارگذاری محصولات

    private void loadProducts() {

        productIds.clear();
        productNames.clear();
        productPrices.clear();
        productBuys.clear();
        productStocks.clear();

        ArrayList<String> names = new ArrayList<>();

        Cursor cursor = db.products();

        try {

            while (cursor.moveToNext()) {

                long id = cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")
                );

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                );

                long price = cursor.getLong(
                        cursor.getColumnIndexOrThrow("piece_price")
                );

                long buy = cursor.getLong(
                        cursor.getColumnIndexOrThrow("buy_price")
                );

                int stock = cursor.getInt(
                        cursor.getColumnIndexOrThrow("stock_pieces")
                );

                productIds.add(id);
                productNames.add(name);
                productPrices.add(price);
                productBuys.add(buy);
                productStocks.add(stock);

                names.add(name);
            }

        } finally {
            cursor.close();
        }

        if (names.isEmpty()) {
            names.add("هیچ کالایی ثبت نشده است");
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        names
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        productSpinner.setAdapter(adapter);

        updateProductInfo();
    }

    // نمایش قیمت و موجودی

    private void updateProductInfo() {

        int position = productSpinner.getSelectedItemPosition();

        if (position < 0 || position >= productIds.size()) {

            priceView.setText("قیمت فروش: ۰ ریال");
            stockView.setText("موجودی: ۰ عدد");

            return;
        }

        priceView.setText(
                "قیمت فروش: " +
                money(productPrices.get(position)) +
                " ریال"
        );

        stockView.setText(
                "موجودی: " +
                productStocks.get(position) +
                " عدد"
        );
    }

    // افزودن کالا به سبد

    private void addToCart() {

        int position = productSpinner.getSelectedItemPosition();

        if (position < 0 || position >= productIds.size()) {

            toast("ابتدا کالا ثبت کنید");
            return;
        }

        String value = quantityField.getText().toString().trim();

        if (value.isEmpty()) {

            toast("تعداد کالا را وارد کنید");
            return;
        }

        int quantity;

        try {

            quantity = Integer.parseInt(value);

        } catch (Exception e) {

            toast("تعداد واردشده معتبر نیست");
            return;
        }

        if (quantity <= 0) {

            toast("تعداد باید بیشتر از صفر باشد");
            return;
        }

        long productId = productIds.get(position);

        int stock = productStocks.get(position);

        int alreadyInCart = 0;

        for (CartLine item : cart) {

            if (item.productId == productId) {
                alreadyInCart += item.qty;
            }
        }

        if (quantity + alreadyInCart > stock) {

            toast("موجودی کالا کافی نیست");
            return;
        }

        CartLine line = null;

        for (CartLine item : cart) {

            if (item.productId == productId) {
                line = item;
                break;
            }
        }

        if (line != null) {

            line.qty += quantity;

        } else {

            cart.add(
                    new CartLine(
                            productId,
                            productNames.get(position),
                            quantity,
                            productPrices.get(position),
                            productBuys.get(position)
                    )
            );
        }

        quantityField.setText("");

        updateCart();

        toast("کالا به سبد سفارش اضافه شد");
    }

    // نمایش سبد سفارش

    private void updateCart() {

        if (cartLayout == null) return;

        cartLayout.removeAllViews();

        total = 0;

        if (cart.isEmpty()) {

            TextView empty = text(
                    "سبد سفارش خالی است",
                    14,
                    GRAY,
                    false
            );

            empty.setGravity(Gravity.CENTER);

            cartLayout.addView(empty);
        }

        for (int i = 0; i < cart.size(); i++) {

            final CartLine item = cart.get(i);

            total += (long) item.qty * item.price;

            LinearLayout row = new LinearLayout(this);

            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(10), dp(10), dp(10), dp(10));
            row.setBackground(shape(BACKGROUND, 10));

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(-1, -2);

            rowParams.setMargins(0, dp(5), 0, dp(5));

            row.setLayoutParams(rowParams);

            row.addView(
                    text(item.name, 15, DARK, true)
            );

            row.addView(
                    text(
                            "تعداد: " + item.qty,
                            13,
                            GRAY,
                            false
                    )
            );

            row.addView(
                    text(
                            "قیمت واحد: " + money(item.price) + " ریال",
                            13,
                            GRAY,
                            false
                    )
            );

            row.addView(
                    text(
                            "جمع: " +
                            money((long) item.qty * item.price) +
                            " ریال",
                            14,
                            GREEN,
                            true
                    )
            );

            Button removeButton = new Button(this);

            removeButton.setText("حذف از سبد");
            styleButton(removeButton, Color.rgb(190, 55, 55));

            removeButton.setOnClickListener(v -> {

                cart.remove(item);
                updateCart();

            });

            row.addView(removeButton);

            cartLayout.addView(row);
        }

        totalView.setText(
                "مبلغ کل سفارش: " + money(total) + " ریال"
        );
    }

    // ثبت نهایی سفارش

    private void saveOrder() {

        if (cart.isEmpty()) {

            toast("سبد سفارش خالی است");
            return;
        }

        String paidText = paidField.getText().toString().trim();

    long paid = 0;

        if (!paidText.isEmpty()) {

            try {

                paid = Long.parseLong(paidText);

            } catch (Exception e) {

                toast("مبلغ پرداختی معتبر نیست");
                return;
            }
        }

        if (paid < 0 || paid > total) {

            toast("مبلغ پرداختی معتبر نیست");
            return;
        }

        int customerPosition =
                customerSpinner.getSelectedItemPosition();

        long customerId = 0;

        if (customerPosition >= 0 &&
                customerPosition < customerIds.size()) {

            customerId = customerIds.get(customerPosition);
        }
final long finalPaid = paid;
        new AlertDialog.Builder(this)
                .setTitle("ثبت سفارش")
                .setMessage(
                        "مبلغ کل: " + money(total) +
                        " ریال\nمبلغ پرداختی: " +
                        money(finalPaid) +
                        " ریال\n\nآیا سفارش ثبت شود؟"
                )
                .setPositiveButton("ثبت نهایی", (dialog, which) -> {
                    
long orderId = db.createOrder(
        finalCustomerId,
        cart,
        finalPaid
);
                    
        final long finalCustomerId = customerId;
                    
                        new AlertDialog.Builder(this)
                                .setTitle("ثبت موفق")
                                .setMessage(
                                        "سفارش با موفقیت ثبت شد.\n" +
                                        "شماره سفارش: " + orderId
                                )
                                .setPositiveButton(
                                        "باشه",
                                        (d, w) -> finish()
                                )
                                .show();

                    } else {

                        toast(
                                "ثبت سفارش انجام نشد. موجودی کالا را بررسی کنید."
                        );
                    }
                })
                .setNegativeButton("انصراف", null)
                .show();
    }

    private void toast(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
