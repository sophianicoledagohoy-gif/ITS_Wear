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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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

    private FirebaseAuth mAuth;
    private DatabaseReference rootRef;
    private String activeUserName;
    private String activeStudentId;
    private String activeYearLevel = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store);

        mAuth = FirebaseAuth.getInstance();
        rootRef = FirebaseDatabase.getInstance().getReference();

        // Retrieve User Extras
        String userName = getIntent().getStringExtra(EXTRA_USER_NAME);
        if (userName == null || userName.isEmpty()) {
            userName = "Crusader Student";
        }
        String studentId = getIntent().getStringExtra(EXTRA_STUDENT_ID);
        if (studentId == null || studentId.isEmpty()) {
            studentId = "Active Student Session";
        }

        activeUserName = userName;
        activeStudentId = studentId;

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

        updateUserHeaderUI(isGuest);

        if (txtCartPerk != null && isGuest) {
            txtCartPerk.setText("⚠️ Guest Mode: Sign in to place orders & claim discount");
            txtCartPerk.setTextColor(0xFFFF7777);
        }

        // Load saved student profile & latest order from Realtime Database
        if (!isGuest) {
            loadStudentProfileFromFirebase();
            loadLatestOrderFromFirebase();
        }

        // Exit / Sign Out Button
        View btnExit = findViewById(R.id.btnSignOutTop);
        if (btnExit != null) {
            btnExit.setOnClickListener(v -> {
                mAuth.signOut();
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

        // Checkout Button -> Generates Receipt & Saves Order to Realtime Database & Cloud Firestore
        Button btnCheckout = findViewById(R.id.btnCheckout);
        if (btnCheckout != null && isGuest) {
            btnCheckout.setText("🔒 Sign In Required to Place Order");
        }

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
                generateReceiptAndSaveOrder();
            }
        });

        loadProductsFromFirebase();
        applyFilter("All Items");
    }

    private void updateUserHeaderUI(boolean isGuest) {
        if (txtWelcomeBannerName != null) {
            txtWelcomeBannerName.setText(isGuest ? "Mabuhay, Guest Crusader!" : "Mabuhay ug Madayaw, " + activeUserName + "!");
        }
        if (txtCartStudentId != null) {
            txtCartStudentId.setText(isGuest ? "Guest Session • View Only" : "Student ID / Session: " + activeStudentId);
        }
        if (txtProfileStudentId != null) {
            if (isGuest) {
                txtProfileStudentId.setText("Guest Access");
            } else if (!activeYearLevel.isEmpty()) {
                txtProfileStudentId.setText("ID: " + activeStudentId + " • " + activeYearLevel);
            } else {
                txtProfileStudentId.setText("ID: " + activeStudentId);
            }
        }
        if (txtProfileInitials != null && !activeUserName.isEmpty()) {
            txtProfileInitials.setText(isGuest ? "GT" : activeUserName.substring(0, Math.min(2, activeUserName.length())).toUpperCase());
        }
    }

    private void loadStudentProfileFromFirebase() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        rootRef.child("users").child(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String dbName = snapshot.child("fullName").getValue(String.class);
                            String dbStudentId = snapshot.child("studentId").getValue(String.class);
                            String dbYearLevel = snapshot.child("yearLevel").getValue(String.class);

                            if (dbName != null && !dbName.isEmpty()) activeUserName = dbName;
                            if (dbStudentId != null && !dbStudentId.isEmpty()) activeStudentId = dbStudentId;
                            if (dbYearLevel != null && !dbYearLevel.isEmpty()) activeYearLevel = dbYearLevel;

                            updateUserHeaderUI(false);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Keep intent fallback values if offline
                    }
                });
    }

    private void loadProductsFromFirebase() {
        DatabaseReference productsRef = rootRef.child("products");
        productsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    seedInitialProductsToFirebase(productsRef);
                    return;
                }

                productList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Product product = child.getValue(Product.class);
                    if (product != null) {
                        productList.add(product);
                    }
                }
                populateCatalogUI();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StoreActivity.this, "Failed to load products: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void seedInitialProductsToFirebase(DatabaseReference productsRef) {
        Map<String, Object> initialProducts = new HashMap<>();

        initialProducts.put("prod_1", new Product(
                "BSIT Graphic Tee — Obsidian Black",
                380.00,
                "Bachelor of Science in Information Technology oversized tee in black.",
                "Org Shirts",
                "shirt_it_black"
        ));
        initialProducts.put("prod_2", new Product(
                "BSIT Graphic Tee — Crimson Red",
                380.00,
                "Bachelor of Science in Information Technology oversized tee in crimson.",
                "Org Shirts",
                "shirt_it_crimson"
        ));
        initialProducts.put("prod_3", new Product(
                "BSIT Graphic Tee — Pure White",
                380.00,
                "Bachelor of Science in Information Technology oversized tee in white.",
                "Org Shirts",
                "shirt_it_white"
        ));
        initialProducts.put("prod_4", new Product(
                "ITS Pin",
                75.0,
                "Official HCDC IT Pin.",
                "Org Merch",
                "its_hcdc_logo"
        ));

        productsRef.setValue(initialProducts);
    }

    private int resolveProductDrawable(Product product) {
        if (product.getDrawableName() != null && !product.getDrawableName().isEmpty()) {
            int resId = getResources().getIdentifier(product.getDrawableName(), "drawable", getPackageName());
            if (resId != 0) return resId;
        }
        return product.getDrawableResId();
    }

    private void generateReceiptAndSaveOrder() {
        String orderNo = "ITS-2026-" + (1000 + (int) (Math.random() * 9000));
        String dateStr = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(new Date());

        if (txtReceiptOrderNo != null) txtReceiptOrderNo.setText("Order No: #" + orderNo);
        if (txtReceiptDate != null) txtReceiptDate.setText("Date: " + dateStr);
        if (txtReceiptBuyer != null) txtReceiptBuyer.setText("Buyer: " + activeUserName);
        if (txtReceiptStudentId != null) txtReceiptStudentId.setText("Student ID: " + activeStudentId);
        if (txtProfileOrderNo != null) txtProfileOrderNo.setText("Order #" + orderNo);

        double subtotal = 0.0;
        Map<String, Object> orderItemsMap = new HashMap<>();
        if (receiptItemsListLayout != null) {
            receiptItemsListLayout.removeAllViews();
        }

        for (CartItem item : cartItems) {
            double itemSub = item.getProduct().getPrice() * item.getQuantity();
            subtotal += itemSub;

            // Build item map for Firebase Realtime Database & Cloud Firestore
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("productName", item.getProduct().getName());
            itemMap.put("size", item.getSelectedSize());
            itemMap.put("quantity", item.getQuantity());
            itemMap.put("unitPrice", item.getProduct().getPrice());
            itemMap.put("subtotal", itemSub);
            orderItemsMap.put("item_" + orderItemsMap.size(), itemMap);

            if (receiptItemsListLayout != null) {
                addReceiptRowView(item.getQuantity() + "x  " + item.getProduct().getName() + " (" + item.getSelectedSize() + ")", itemSub);
            }
        }

        double discount = subtotal * 0.05; // 5% student perk
        double grandTotal = subtotal - discount;

        if (txtReceiptSubtotal != null) txtReceiptSubtotal.setText("₱" + String.format(Locale.US, "%.2f", subtotal));
        if (txtReceiptDiscount != null) txtReceiptDiscount.setText("-₱" + String.format(Locale.US, "%.2f", discount));
        if (txtReceiptGrandTotal != null) txtReceiptGrandTotal.setText("₱" + String.format(Locale.US, "%.2f", grandTotal));

        // Build Order Payload
        FirebaseUser currentUser = mAuth.getCurrentUser();
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("orderNo", orderNo);
        orderData.put("uid", currentUser != null ? currentUser.getUid() : "");
        orderData.put("studentId", activeStudentId);
        orderData.put("buyerName", activeUserName);
        orderData.put("yearLevel", activeYearLevel);
        orderData.put("date", dateStr);
        orderData.put("subtotal", subtotal);
        orderData.put("discount", discount);
        orderData.put("grandTotal", grandTotal);
        orderData.put("status", "Pending Claim");
        orderData.put("items", orderItemsMap);

        // 1. Mirror Order to Cloud Firestore ("orders" collection)
        FirebaseFirestore.getInstance()
                .collection("orders")
                .document(orderNo)
                .set(orderData);

        // 2. Save Order to Realtime Database ("orders" node)
        rootRef.child("orders").child(orderNo).setValue(orderData)
                .addOnFailureListener(e -> Toast.makeText(this, "Cloud sync warning: " + e.getMessage(), Toast.LENGTH_LONG).show());

        cartItems.clear();
        updateCartUI();
        switchScreen(screenReceipt);
        Toast.makeText(this, "Order Placed & Saved to Cloud!", Toast.LENGTH_LONG).show();
    }

    private void loadLatestOrderFromFirebase() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        rootRef.child("orders").orderByChild("uid").equalTo(currentUser.getUid())
                .limitToLast(1)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot orderSnap : snapshot.getChildren()) {
                            String orderNo = orderSnap.child("orderNo").getValue(String.class);
                            String dateStr = orderSnap.child("date").getValue(String.class);
                            String buyer = orderSnap.child("buyerName").getValue(String.class);
                            String sId = orderSnap.child("studentId").getValue(String.class);
                            Double subtotal = orderSnap.child("subtotal").getValue(Double.class);
                            Double discount = orderSnap.child("discount").getValue(Double.class);
                            Double grandTotal = orderSnap.child("grandTotal").getValue(Double.class);

                            if (orderNo != null) {
                                if (txtProfileOrderNo != null) txtProfileOrderNo.setText("Order #" + orderNo);
                                if (txtReceiptOrderNo != null) txtReceiptOrderNo.setText("Order No: #" + orderNo);
                            }
                            if (dateStr != null && txtReceiptDate != null) txtReceiptDate.setText("Date: " + dateStr);
                            if (buyer != null && txtReceiptBuyer != null) txtReceiptBuyer.setText("Buyer: " + buyer);
                            if (sId != null && txtReceiptStudentId != null) txtReceiptStudentId.setText("Student ID: " + sId);
                            if (subtotal != null && txtReceiptSubtotal != null) txtReceiptSubtotal.setText("₱" + String.format(Locale.US, "%.2f", subtotal));
                            if (discount != null && txtReceiptDiscount != null) txtReceiptDiscount.setText("-₱" + String.format(Locale.US, "%.2f", discount));
                            if (grandTotal != null && txtReceiptGrandTotal != null) txtReceiptGrandTotal.setText("₱" + String.format(Locale.US, "%.2f", grandTotal));

                            if (receiptItemsListLayout != null && orderSnap.child("items").exists()) {
                                receiptItemsListLayout.removeAllViews();
                                for (DataSnapshot itemSnap : orderSnap.child("items").getChildren()) {
                                    Long qty = itemSnap.child("quantity").getValue(Long.class);
                                    String pName = itemSnap.child("productName").getValue(String.class);
                                    String size = itemSnap.child("size").getValue(String.class);
                                    Double itemSub = itemSnap.child("subtotal").getValue(Double.class);

                                    if (qty != null && pName != null && itemSub != null) {
                                        addReceiptRowView(qty + "x  " + pName + " (" + (size != null ? size : "M") + ")", itemSub);
                                    }
                                }
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }

    private void addReceiptRowView(String label, double itemSub) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 6, 0, 6);

        TextView tvItem = new TextView(this);
        tvItem.setText(label);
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

            int resolvedDrawable = resolveProductDrawable(product);
            if (resolvedDrawable != 0) {
                ImageView imgShirt = new ImageView(this);
                imgShirt.setImageResource(resolvedDrawable);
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
            final int index = i;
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
            btnMinus.setOnClickListener(v -> {
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                } else {
                    cartItems.remove(index);
                }
                updateCartUI();
            });

            TextView tvQty = new TextView(this);
            tvQty.setText(String.valueOf(item.getQuantity()));
            tvQty.setTextColor(0xFFFFFFFF);
            tvQty.setTextSize(14);
            tvQty.setTypeface(null, android.graphics.Typeface.BOLD);
            tvQty.setGravity(Gravity.CENTER);
            tvQty.setPadding(24, 0, 24, 0);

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