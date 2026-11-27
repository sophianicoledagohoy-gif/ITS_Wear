package com.example.itswear;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StoreActivity extends AppCompatActivity {

    public static final String EXTRA_USER_NAME = "extra_user_name";
    public static final String EXTRA_STUDENT_ID = "extra_student_id";

    private LinearLayout screenCatalog, screenCart, screenProfile, screenReceipt;
    private LinearLayout catalogListLayout, cartListLayout, receiptItemsListLayout;
    private TextView txtCartTotal, txtCartCountHeader;
    private TextView chipAllItems, chipOrgMerch, chipOrgShirts;
    private TextView txtWelcomeBannerName, txtCartStudentId, txtProfileStudentId, txtProfileInitials;

    // Receipt UI elements
    private TextView txtReceiptOrderNo, txtReceiptDate, txtReceiptBuyer, txtReceiptStudentId;
    private TextView txtReceiptSubtotal, txtReceiptDiscount, txtReceiptGrandTotal, txtProfileOrderNo;

    private List<Product> productList = new ArrayList<>();
    private List<CartItem> cartItems = new ArrayList<>();
    private String currentFilter = "All Items";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store);

        // Retrieve User Extras
        String userName = getIntent().getStringExtra(EXTRA_USER_NAME);
        if (userName == null || userName.isEmpty()) {
            userName = "Crusader Student";
        }
        String studentId = getIntent().getStringExtra(EXTRA_STUDENT_ID);
        if (studentId == null || studentId.isEmpty()) {
            studentId = "Active Student Session";
        }

        final boolean isGuest = userName.toLowerCase().contains("guest") || studentId.toLowerCase().contains("guest");

        // Initialize Screens
        screenCatalog = findViewById(R.id.screenCatalog);
        screenCart = findViewById(R.id.screenCart);
        screenProfile = findViewById(R.id.screenProfile);
        screenReceipt = findViewById(R.id.screenReceipt);

        catalogListLayout = findViewById(R.id.catalogListLayout);
        cartListLayout = findViewById(R.id.cartListLayout);
        receiptItemsListLayout = findViewById(R.id.receiptItemsListLayout);

        txtCartTotal = findViewById(R.id.txtCartTotal);
        txtCartCountHeader = findViewById(R.id.txtCartCountHeader);

        txtWelcomeBannerName = findViewById(R.id.txtWelcomeBannerName);
        txtCartStudentId = findViewById(R.id.txtCartStudentId);
        txtProfileStudentId = findViewById(R.id.txtProfileStudentId);
        txtProfileInitials = findViewById(R.id.txtProfileInitials);

        TextView txtCartPerk = findViewById(R.id.txtCartPerk);

        // Receipt text views
        txtReceiptOrderNo = findViewById(R.id.txtReceiptOrderNo);
        txtReceiptDate = findViewById(R.id.txtReceiptDate);
        txtReceiptBuyer = findViewById(R.id.txtReceiptBuyer);
        txtReceiptStudentId = findViewById(R.id.txtReceiptStudentId);
        txtReceiptSubtotal = findViewById(R.id.txtReceiptSubtotal);
        txtReceiptDiscount = findViewById(R.id.txtReceiptDiscount);
        txtReceiptGrandTotal = findViewById(R.id.txtReceiptGrandTotal);
        txtProfileOrderNo = findViewById(R.id.txtProfileOrderNo);

        if (txtWelcomeBannerName != null) {
            txtWelcomeBannerName.setText(isGuest ? "Mabuhay, Guest Crusader!" : "Mabuhay ug Madayaw, " + userName + "!");
        }
        if (txtCartStudentId != null) {
            txtCartStudentId.setText(isGuest ? "Guest Session • View Only" : "Student ID / Session: " + studentId);
        }
        if (txtCartPerk != null && isGuest) {
            txtCartPerk.setText("⚠️ Guest Mode: Sign in to place orders & claim discount");
            txtCartPerk.setTextColor(0xFFFF7777);
        }
        if (txtProfileStudentId != null) {
            txtProfileStudentId.setText(isGuest ? "Guest Access" : "ID: " + studentId);
        }
        if (txtProfileInitials != null && !userName.isEmpty()) {
            txtProfileInitials.setText(isGuest ? "GT" : userName.substring(0, Math.min(2, userName.length())).toUpperCase());
        }

        // Exit / Sign Out Button
        View btnExit = findViewById(R.id.btnSignOutTop);
        if (btnExit != null) {
            btnExit.setOnClickListener(v -> {
                Intent intent = new Intent(StoreActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }

        // Filter Chips
        chipAllItems = findViewById(R.id.chipAllItems);
        chipOrgMerch = findViewById(R.id.chipOrgMerch);
        chipOrgShirts = findViewById(R.id.chipOrgShirts);

        chipAllItems.setOnClickListener(v -> applyFilter("All Items"));
        chipOrgMerch.setOnClickListener(v -> applyFilter("Org Merch"));
        chipOrgShirts.setOnClickListener(v -> applyFilter("Org Shirts"));

        // Clear Cart
        findViewById(R.id.btnClearCart).setOnClickListener(v -> {
            cartItems.clear();
            updateCartUI();
            Toast.makeText(this, "Cart cleared", Toast.LENGTH_SHORT).show();
        });

        // Bottom Navigation Tabs
        findViewById(R.id.navStoreTab).setOnClickListener(v -> switchScreen(screenCatalog));
        findViewById(R.id.navCartTab).setOnClickListener(v -> {
            switchScreen(screenCart);
            updateCartUI();
        });
        findViewById(R.id.navProfileTab).setOnClickListener(v -> switchScreen(screenProfile));

        // Profile Order Receipt Click Listener
        View cardProfileOrder = findViewById(R.id.cardProfileOrderReceipt);
        if (cardProfileOrder != null) {
            cardProfileOrder.setOnClickListener(v -> {
                if (isGuest) {
                    Toast.makeText(this, "Guest users have no receipts. Sign in to place orders.", Toast.LENGTH_SHORT).show();
                } else {
                    switchScreen(screenReceipt);
                }
            });
        }

        // Receipt Action Listeners
        View btnCloseReceipt = findViewById(R.id.btnCloseReceipt);
        if (btnCloseReceipt != null) {
            btnCloseReceipt.setOnClickListener(v -> switchScreen(screenCatalog));
        }

        View btnReceiptBackToStore = findViewById(R.id.btnReceiptBackToStore);
        if (btnReceiptBackToStore != null) {
            btnReceiptBackToStore.setOnClickListener(v -> switchScreen(screenCatalog));
        }

        View btnSaveReceipt = findViewById(R.id.btnSaveReceipt);
        if (btnSaveReceipt != null) {
            btnSaveReceipt.setOnClickListener(v -> 
                Toast.makeText(this, "Receipt saved to your device downloads!", Toast.LENGTH_SHORT).show()
            );
        }

        // Checkout Button -> Generates Receipt for Student, Restricts Guest
        Button btnCheckout = findViewById(R.id.btnCheckout);
        if (btnCheckout != null && isGuest) {
            btnCheckout.setText("🔒 Sign In Required to Place Order");
        }

        final String finalUserName = userName;
        final String finalStudentId = studentId;
        findViewById(R.id.btnCheckout).setOnClickListener(v -> {
            if (isGuest) {
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("🔒 Sign In Required")
                        .setMessage("Guest mode is view-only. Please sign in or register a Student Account to place orders and claim your 5% discount.")
                        .setPositiveButton("Sign In / Register", (dialog, which) -> {
                            Intent intent = new Intent(StoreActivity.this, MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("Continue Browsing", null)
                        .show();
            } else if (cartItems.isEmpty()) {
                Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show();
            } else {
                generateReceiptAndShow(finalUserName, finalStudentId);
            }
        });

        loadSampleProducts();
        applyFilter("All Items");
    }

    private void generateReceiptAndShow(String name, String id) {
        String orderNo = "ITS-2026-" + (1000 + (int) (Math.random() * 9000));
        String dateStr = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(new Date());

        if (txtReceiptOrderNo != null) txtReceiptOrderNo.setText("Order No: #" + orderNo);
        if (txtReceiptDate != null) txtReceiptDate.setText("Date: " + dateStr);
        if (txtReceiptBuyer != null) txtReceiptBuyer.setText("Buyer: " + name);
        if (txtReceiptStudentId != null) txtReceiptStudentId.setText("Student ID: " + id);
        if (txtProfileOrderNo != null) txtProfileOrderNo.setText("Order #" + orderNo);

        if (receiptItemsListLayout != null) {
            receiptItemsListLayout.removeAllViews();
            double subtotal = 0.0;

            for (CartItem item : cartItems) {
                double itemSub = item.getProduct().getPrice() * item.getQuantity();
                subtotal += itemSub;

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, 6, 0, 6);

                TextView tvItem = new TextView(this);
                tvItem.setText(item.getQuantity() + "x  " + item.getProduct().getName() + " (" + item.getSelectedSize() + ")");
                tvItem.setTextColor(0xFFFFFFFF);
                tvItem.setTextSize(12);
                tvItem.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                TextView tvPrice = new TextView(this);
                tvPrice.setText("₱" + String.format(Locale.US, "%.2f", itemSub));
                tvPrice.setTextColor(0xFFBA9C9C);
                tvPrice.setTextSize(12);

                row.addView(tvItem);
                row.addView(tvPrice);
                receiptItemsListLayout.addView(row);
            }

            double discount = subtotal * 0.05; // 5% student perk
            double grandTotal = subtotal - discount;

            if (txtReceiptSubtotal != null) txtReceiptSubtotal.setText("₱" + String.format(Locale.US, "%.2f", subtotal));
            if (txtReceiptDiscount != null) txtReceiptDiscount.setText("-₱" + String.format(Locale.US, "%.2f", discount));
            if (txtReceiptGrandTotal != null) txtReceiptGrandTotal.setText("₱" + String.format(Locale.US, "%.2f", grandTotal));
        }

        cartItems.clear();
        updateCartUI();
        switchScreen(screenReceipt);
        Toast.makeText(this, "Order Placed! Digital Receipt Generated.", Toast.LENGTH_LONG).show();
    }

    private void applyFilter(String filter) {
        currentFilter = filter;

        chipAllItems.setBackgroundColor(filter.equals("All Items") ? 0xFF8B0000 : 0xFF2E1212);
        chipAllItems.setTextColor(filter.equals("All Items") ? 0xFFFFFFFF : 0xFFBA9C9C);

        chipOrgMerch.setBackgroundColor(filter.equals("Org Merch") ? 0xFF8B0000 : 0xFF2E1212);
        chipOrgMerch.setTextColor(filter.equals("Org Merch") ? 0xFFFFFFFF : 0xFFBA9C9C);

        chipOrgShirts.setBackgroundColor(filter.equals("Org Shirts") ? 0xFF8B0000 : 0xFF2E1212);
        chipOrgShirts.setTextColor(filter.equals("Org Shirts") ? 0xFFFFFFFF : 0xFFBA9C9C);

        populateCatalogUI();
    }

    private void switchScreen(View targetScreen) {
        screenCatalog.setVisibility(View.GONE);
        screenCart.setVisibility(View.GONE);
        screenProfile.setVisibility(View.GONE);
        if (screenReceipt != null) screenReceipt.setVisibility(View.GONE);
        targetScreen.setVisibility(View.VISIBLE);
    }

    private void loadSampleProducts() {
        // 3 Shirts under "Org Shirts"
        productList.add(new Product(
                "BSIT Graphic Tee — Obsidian Black",
                380.00,
                "Bachelor of Science in Information Technology oversized tee in black.",
                "Org Shirts",
                R.drawable.shirt_it_black
        ));
        productList.add(new Product(
                "BSIT Graphic Tee — Crimson Red",
                380.00,
                "Bachelor of Science in Information Technology oversized tee in crimson.",
                "Org Shirts",
                R.drawable.shirt_it_crimson
        ));
        productList.add(new Product(
                "BSIT Graphic Tee — Pure White",
                380.00,
                "Bachelor of Science in Information Technology oversized tee in white.",
                "Org Shirts",
                R.drawable.shirt_it_white
        ));

        // Org Merch item
        productList.add(new Product(
                "ITS Pin",
                75.0,
                "Official HCDC IT Pin.",
                "Org Merch",
                R.drawable.its_hcdc_logo
        ));
    }

    private void populateCatalogUI() {
        catalogListLayout.removeAllViews();
        for (Product product : productList) {
            if (!currentFilter.equals("All Items") && !product.getCategory().equals(currentFilter)) {
                continue;
            }

            LinearLayout itemBox = new LinearLayout(this);
            itemBox.setOrientation(LinearLayout.VERTICAL);
            itemBox.setBackgroundColor(0xFF250C0C);
            itemBox.setPadding(16, 16, 16, 16);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 12);
            itemBox.setLayoutParams(params);

            TextView tvBadge = new TextView(this);
            tvBadge.setText(product.getCategory());
            tvBadge.setTextColor(0xFFFF8888);
            tvBadge.setTextSize(10);
            tvBadge.setPadding(0, 0, 0, 4);

            TextView tvName = new TextView(this);
            tvName.setText(product.getName());
            tvName.setTextColor(0xFFFFFFFF);
            tvName.setTextSize(16);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tvDesigner = null;
            if (product.getCategory().equals("Org Shirts")) {
                tvDesigner = new TextView(this);
                tvDesigner.setText("Designed by Catherine Arnado");
                tvDesigner.setTextColor(0xFFBA9C9C);
                tvDesigner.setTextSize(11);
                tvDesigner.setPadding(0, 0, 0, 4);
            }

            TextView tvDesc = new TextView(this);
            tvDesc.setText(product.getDescription());
            tvDesc.setTextColor(0xFFBA9C9C);
            tvDesc.setTextSize(12);
            tvDesc.setPadding(0, 4, 0, 8);

            if (product.getDrawableResId() != 0) {
                ImageView imgShirt = new ImageView(this);
                imgShirt.setImageResource(product.getDrawableResId());
                imgShirt.setAdjustViewBounds(true);
                LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        420
                );
                imgParams.setMargins(0, 0, 0, 10);
                imgShirt.setLayoutParams(imgParams);
                imgShirt.setScaleType(ImageView.ScaleType.FIT_CENTER);
                imgShirt.setBackgroundColor(0xFFFFFFFF);
                itemBox.addView(imgShirt);
            }

            TextView tvPrice = new TextView(this);
            tvPrice.setText("₱" + String.format("%.2f", product.getPrice()) + "  • In stock, claimable");
            tvPrice.setTextColor(0xFFFFFFFF);
            tvPrice.setTextSize(15);
            tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);
            tvPrice.setPadding(0, 0, 0, 8);

            TextView tvSizeLabel = new TextView(this);
            tvSizeLabel.setText("SELECT SIZE");
            tvSizeLabel.setTextColor(0xFF887070);
            tvSizeLabel.setTextSize(10);
            tvSizeLabel.setPadding(0, 0, 0, 4);

            LinearLayout sizeRow = new LinearLayout(this);
            sizeRow.setOrientation(LinearLayout.HORIZONTAL);
            String[] sizes = {"XS", "S", "M", "L", "XL"};
            final String[] chosenSize = {"M"};

            for (String s : sizes) {
                TextView sizeBtn = new TextView(this);
                sizeBtn.setText(s);
                sizeBtn.setTextColor(0xFFFFFFFF);
                sizeBtn.setTextSize(11);
                sizeBtn.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(64, 52);
                sp.setMargins(0, 0, 10, 12);
                sizeBtn.setLayoutParams(sp);
                sizeBtn.setBackgroundColor(s.equals("M") ? 0xFF8B0000 : 0xFF1E0B0B);

                sizeBtn.setOnClickListener(v -> {
                    chosenSize[0] = s;
                    for (int i = 0; i < sizeRow.getChildCount(); i++) {
                        View child = sizeRow.getChildAt(i);
                        if (child instanceof TextView) {
                            TextView tb = (TextView) child;
                            tb.setBackgroundColor(tb.getText().toString().equals(s) ? 0xFF8B0000 : 0xFF1E0B0B);
                        }
                    }
                });

                sizeRow.addView(sizeBtn);
            }

            Button btnAdd = new Button(this);
            btnAdd.setText("🛒  Add to Cart • ₱" + String.format("%.2f", product.getPrice()));
            btnAdd.setBackgroundTintList(ColorStateList.valueOf(0xFF8B0000));
            btnAdd.setTextColor(0xFFFFFFFF);
            btnAdd.setTextSize(12);
            btnAdd.setOnClickListener(v -> {
                addToCart(product, chosenSize[0]);
                Toast.makeText(this, product.getName() + " (" + chosenSize[0] + ") added!", Toast.LENGTH_SHORT).show();
            });

            itemBox.addView(tvBadge);
            itemBox.addView(tvName);
            if (tvDesigner != null) {
                itemBox.addView(tvDesigner);
            }
            itemBox.addView(tvDesc);
            itemBox.addView(tvPrice);
            itemBox.addView(tvSizeLabel);
            itemBox.addView(sizeRow);
            itemBox.addView(btnAdd);

            catalogListLayout.addView(itemBox);
        }
    }

    private void addToCart(Product product, String size) {
        for (CartItem item : cartItems) {
            if (item.getProduct().getName().equals(product.getName()) && item.getSelectedSize().equals(size)) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        cartItems.add(new CartItem(product, size, 1));
    }

    private void updateCartUI() {
        cartListLayout.removeAllViews();
        double total = 0.0;
        int totalItems = 0;

        for (CartItem item : cartItems) {
            totalItems += item.getQuantity();
        }
        txtCartCountHeader.setText("← Shopping Cart • " + totalItems + " items selected");

        if (cartItems.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Your cart is empty.");
            empty.setTextColor(0xFFBA9C9C);
            empty.setPadding(0, 16, 0, 0);
            cartListLayout.addView(empty);
            txtCartTotal.setText("₱0.00");
            return;
        }

        for (int i = 0; i < cartItems.size(); i++) {
            final CartItem item = cartItems.get(i);

            LinearLayout itemBox = new LinearLayout(this);
            itemBox.setOrientation(LinearLayout.VERTICAL);
            itemBox.setBackgroundColor(0xFF250C0C);
            itemBox.setPadding(14, 14, 14, 14);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 8);
            itemBox.setLayoutParams(params);

            TextView tvName = new TextView(this);
            tvName.setText(item.getProduct().getName() + "\nSize: " + item.getSelectedSize() + " • Reg. Fit");
            tvName.setTextColor(0xFFFFFFFF);
            tvName.setTextSize(13);
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);

            LinearLayout detailsRow = new LinearLayout(this);
            detailsRow.setOrientation(LinearLayout.HORIZONTAL);
            detailsRow.setGravity(Gravity.CENTER_VERTICAL);
            detailsRow.setPadding(0, 8, 0, 0);

            TextView tvPriceSub = new TextView(this);
            double sub = item.getProduct().getPrice() * item.getQuantity();
            total += sub;
            tvPriceSub.setText("₱" + String.format("%.2f", sub));
            tvPriceSub.setTextColor(0xFFBA9C9C);
            tvPriceSub.setTextSize(13);
            tvPriceSub.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            LinearLayout stepper = new LinearLayout(this);
            stepper.setOrientation(LinearLayout.HORIZONTAL);
            stepper.setGravity(Gravity.CENTER_VERTICAL);

            TextView btnMinus = new TextView(this);
            btnMinus.setText("-");
            btnMinus.setTextColor(0xFFFFFFFF);
            btnMinus.setTextSize(16);
            btnMinus.setTypeface(null, android.graphics.Typeface.BOLD);
            btnMinus.setGravity(Gravity.CENTER);
            btnMinus.setBackgroundColor(0xFF4A1515);
            btnMinus.setLayoutParams(new LinearLayout.LayoutParams(64, 64));
            btnMinus.setClickable(true);
            btnMinus.setFocusable(true);

            TextView tvQty = new TextView(this);
            tvQty.setText(String.valueOf(item.getQuantity()));
            tvQty.setTextColor(0xFFFFFFFF);
            tvQty.setTextSize(14);
            tvQty.setTypeface(null, android.graphics.Typeface.BOLD);
            tvQty.setPadding(20, 0, 20, 0);
            tvQty.setGravity(Gravity.CENTER);

            TextView btnPlus = new TextView(this);
            btnPlus.setText("+");
            btnPlus.setTextColor(0xFFFFFFFF);
            btnPlus.setTextSize(16);
            btnPlus.setTypeface(null, android.graphics.Typeface.BOLD);
            btnPlus.setGravity(Gravity.CENTER);
            btnPlus.setBackgroundColor(0xFF8B0000);
            btnPlus.setLayoutParams(new LinearLayout.LayoutParams(64, 64));
            btnPlus.setClickable(true);
            btnPlus.setFocusable(true);

            btnMinus.setOnClickListener(v -> {
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                } else {
                    cartItems.remove(item);
                }
                updateCartUI();
            });

            btnPlus.setOnClickListener(v -> {
                item.setQuantity(item.getQuantity() + 1);
                updateCartUI();
            });

            stepper.addView(btnMinus);
            stepper.addView(tvQty);
            stepper.addView(btnPlus);

            detailsRow.addView(tvPriceSub);
            detailsRow.addView(stepper);

            itemBox.addView(tvName);
            itemBox.addView(detailsRow);
            cartListLayout.addView(itemBox);
        }

        txtCartTotal.setText("₱" + String.format("%.2f", total));
    }
}
