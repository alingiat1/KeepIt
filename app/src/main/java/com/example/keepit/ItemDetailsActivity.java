
package com.example.keepit;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;

public class ItemDetailsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String itemId;
    private String imageFileName;
    private String savedLink;

    private ImageView itemImage;
    private TextView itemTitle;
    private TextView itemCategory;
    private LinearLayout detailsContainer;

    private ActivityResultLauncher<Intent> editLauncher;

    private final int PINK = Color.parseColor("#D81B60");
    private final int DARK_PINK = Color.parseColor("#AD1457");
    private final int LIGHT_PINK = Color.parseColor("#FCE4EC");
    private final int BACKGROUND = Color.parseColor("#FFF5F9");
    private final int TEXT_COLOR = Color.parseColor("#30242B");
    private final int SECONDARY_TEXT = Color.parseColor("#927B86");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        itemId = getIntent().getStringExtra("ITEM_ID");

        editLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadItemDetails();
                    }
                }
        );

        if (itemId == null || itemId.isEmpty()) {
            Toast.makeText(
                    this,
                    "לא נמצא פריט",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        createScreen();
        loadItemDetails();
    }

    // יצירת המסך
    private void createScreen() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackground(
                createGradient(
                        BACKGROUND,
                        Color.parseColor("#FFFDFE"),
                        0
                )
        );

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(
                dp(20),
                dp(18),
                dp(20),
                dp(28)
        );

        mainLayout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        scrollView.addView(mainLayout);
        setContentView(scrollView);

        // אזור עליון
        createToolbar(mainLayout);

        // כותרת המסך
        TextView screenTitle = new TextView(this);
        screenTitle.setText("פרטי הפריט");
        screenTitle.setTextSize(27);
        screenTitle.setTextColor(TEXT_COLOR);
        screenTitle.setTypeface(null, Typeface.BOLD);
        screenTitle.setGravity(Gravity.CENTER);
        screenTitle.setPadding(0, dp(15), 0, dp(5));

        mainLayout.addView(screenTitle);

        TextView subtitle = new TextView(this);
        subtitle.setText("כל מה ששמרת במקום אחד");
        subtitle.setTextSize(14);
        subtitle.setTextColor(SECONDARY_TEXT);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, dp(20));

        mainLayout.addView(subtitle);

        // כרטיס התמונה והפרטים הראשיים
        LinearLayout headerCard = createCard();

        LinearLayout.LayoutParams headerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        headerParams.setMargins(0, 0, 0, dp(18));
        headerCard.setLayoutParams(headerParams);

        mainLayout.addView(headerCard);

        itemImage = new ImageView(this);
        itemImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        itemImage.setBackground(
                roundedBackground(
                        Color.parseColor("#F8DDE8"),
                        dp(22)
                )
        );
        itemImage.setClipToOutline(true);
        itemImage.setImageResource(
                android.R.drawable.ic_menu_gallery
        );

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(190)
                );

        imageParams.setMargins(0, 0, 0, dp(16));
        headerCard.addView(itemImage, imageParams);

        itemTitle = new TextView(this);
        itemTitle.setText("טוען פריט...");
        itemTitle.setTextSize(22);
        itemTitle.setTextColor(TEXT_COLOR);
        itemTitle.setTypeface(null, Typeface.BOLD);
        itemTitle.setGravity(Gravity.CENTER);
        itemTitle.setPadding(0, dp(4), 0, dp(8));

        headerCard.addView(itemTitle);

        itemCategory = new TextView(this);
        itemCategory.setText("");
        itemCategory.setTextSize(14);
        itemCategory.setTextColor(DARK_PINK);
        itemCategory.setGravity(Gravity.CENTER);
        itemCategory.setPadding(
                dp(15),
                dp(7),
                dp(15),
                dp(7)
        );
        itemCategory.setBackground(
                roundedBackground(
                        LIGHT_PINK,
                        dp(30)
                )
        );

        LinearLayout.LayoutParams categoryParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        categoryParams.gravity = Gravity.CENTER;
        headerCard.addView(itemCategory, categoryParams);

        // כרטיסי הפרטים
        detailsContainer = new LinearLayout(this);
        detailsContainer.setOrientation(LinearLayout.VERTICAL);
        detailsContainer.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        mainLayout.addView(detailsContainer);

        // כפתור עריכה
        Button editButton = createButton(
                "✎   עריכת פריט",
                PINK,
                Color.WHITE
        );

        LinearLayout.LayoutParams editParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(56)
                );

        editParams.setMargins(0, dp(10), 0, dp(10));
        mainLayout.addView(editButton, editParams);

        editButton.setOnClickListener(v -> openEditScreen());

        // כפתור מחיקה
        Button deleteButton = createButton(
                "♲   מחיקת פריט",
                Color.WHITE,
                Color.parseColor("#C62828")
        );

        deleteButton.setBackground(
                roundedStrokeBackground(
                        Color.WHITE,
                        Color.parseColor("#E57373"),
                        dp(30),
                        dp(1)
                )
        );

        LinearLayout.LayoutParams deleteParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(54)
                );

        deleteParams.setMargins(0, dp(3), 0, dp(10));
        mainLayout.addView(deleteButton, deleteParams);

        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    // סרגל עליון
    private void createToolbar(LinearLayout mainLayout) {

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        Button backButton = new Button(this);
        backButton.setText("‹");
        backButton.setTextSize(30);
        backButton.setTextColor(TEXT_COLOR);
        backButton.setAllCaps(false);
        backButton.setPadding(0, 0, 0, dp(4));
        backButton.setBackground(
                roundedBackground(
                        Color.WHITE,
                        dp(50)
                )
        );

        LinearLayout.LayoutParams backParams =
                new LinearLayout.LayoutParams(
                        dp(46),
                        dp(46)
                );

        toolbar.addView(backButton, backParams);

        backButton.setOnClickListener(v -> finish());

        View spacer = new View(this);

        toolbar.addView(
                spacer,
                new LinearLayout.LayoutParams(
                        0,
                        1,
                        1
                )
        );

        TextView appName = new TextView(this);
        appName.setText("KeepIt  ♡");
        appName.setTextSize(17);
        appName.setTextColor(PINK);
        appName.setTypeface(null, Typeface.BOLD);

        toolbar.addView(appName);

        mainLayout.addView(toolbar);
    }

    // טעינת הפריט
    private void loadItemDetails() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            finish();
            return;
        }

        detailsContainer.removeAllViews();

        db.collection("items")
                .document(itemId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        Toast.makeText(
                                this,
                                "הפריט לא נמצא",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                        return;
                    }

                    String ownerId =
                            document.getString("userId");

                    if (ownerId == null ||
                            !ownerId.equals(user.getUid())) {

                        Toast.makeText(
                                this,
                                "אין הרשאה לצפות בפריט הזה",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                        return;
                    }

                    String title =
                            document.getString("title");

                    String category =
                            document.getString("category");

                    String price =
                            document.getString("price");

                    savedLink =
                            document.getString("link");

                    String note =
                            document.getString("note");

                    String reminder =
                            document.getString("reminder");

                    imageFileName =
                            document.getString("imageFileName");

                    itemTitle.setText(
                            title == null || title.trim().isEmpty()
                                    ? "פריט ללא שם"
                                    : title
                    );

                    itemCategory.setText(
                            category == null || category.isEmpty()
                                    ? "פריט"
                                    : "♡  " + category
                    );

                    showImage();

                    addDetailCard(
                            "₪",
                            "מחיר",
                            price
                    );

                    addDetailCard(
                            "🔗",
                            "קישור",
                            savedLink
                    );

                    addDetailCard(
                            "✎",
                            "הערות",
                            note
                    );

                    addDetailCard(
                            "♧",
                            "תזכורת",
                            reminder
                    );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "שגיאה בטעינת הפריט",
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    // הצגת התמונה המקומית
    private void showImage() {

        itemImage.setImageResource(
                android.R.drawable.ic_menu_gallery
        );

        if (imageFileName == null ||
                imageFileName.isEmpty()) {
            return;
        }

        File imageFile = new File(
                new File(getFilesDir(), "item_images"),
                imageFileName
        );

        if (imageFile.exists()) {

            Bitmap bitmap = BitmapFactory.decodeFile(
                    imageFile.getAbsolutePath()
            );

            if (bitmap != null) {
                itemImage.setImageBitmap(bitmap);
            }
        }
    }

    // יצירת כרטיס פרטים
    private void addDetailCard(
            String icon,
            String label,
            String value
    ) {

        if (value == null || value.trim().isEmpty()) {
            return;
        }

        LinearLayout card = createCard();

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(13));
        card.setLayoutParams(cardParams);

        // שורת כותרת
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(20);
        iconView.setTextColor(PINK);
        iconView.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(
                        dp(38),
                        dp(38)
                );

        iconParams.setMargins(0, 0, dp(10), 0);

        iconView.setBackground(
                roundedBackground(
                        LIGHT_PINK,
                        dp(14)
                )
        );

        titleRow.addView(iconView, iconParams);

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTextColor(TEXT_COLOR);
        labelView.setTypeface(null, Typeface.BOLD);

        titleRow.addView(
                labelView,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        card.addView(titleRow);

        // תוכן הפרט
        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextSize(15);
        valueView.setTextColor(TEXT_COLOR);
        valueView.setGravity(Gravity.RIGHT);
        valueView.setTextDirection(View.TEXT_DIRECTION_RTL);
        valueView.setPadding(
                dp(12),
                dp(14),
                dp(12),
                dp(14)
        );

        valueView.setBackground(
                roundedBackground(
                        Color.parseColor("#FFF2F7"),
                        dp(16)
                )
        );

        LinearLayout.LayoutParams valueParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        valueParams.setMargins(0, dp(12), 0, 0);

        card.addView(valueView, valueParams);

        // פתיחת קישור בלחיצה
        if ("קישור".equals(label)) {

            valueView.setText(
                    value.length() > 75
                            ? value.substring(0, 72) + "..."
                            : value
            );

            valueView.setTextColor(DARK_PINK);

            card.setOnClickListener(v -> openSavedLink());
            valueView.setOnClickListener(v -> openSavedLink());
        }

        detailsContainer.addView(card);
    }

    // פתיחת הקישור
    private void openSavedLink() {

        if (savedLink == null ||
                savedLink.trim().isEmpty()) {
            return;
        }

        String link = savedLink.trim();

        if (!link.startsWith("http://") &&
                !link.startsWith("https://")) {
            link = "https://" + link;
        }

        try {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(link)
            );

            startActivity(intent);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "לא ניתן לפתוח את הקישור",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // מעבר לעריכת הפריט
    private void openEditScreen() {

        Intent intent = new Intent(
                ItemDetailsActivity.this,
                AddItemActivity.class
        );

        intent.putExtra("ITEM_ID", itemId);

        editLauncher.launch(intent);
    }

    // אישור מחיקה
    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("מחיקת פריט")
                .setMessage(
                        "את בטוחה שאת רוצה למחוק את הפריט?"
                )
                .setNegativeButton(
                        "ביטול",
                        (dialog, which) -> dialog.dismiss()
                )
                .setPositiveButton(
                        "מחיקה",
                        (dialog, which) -> deleteItem()
                )
                .show();
    }

    // מחיקת הפריט
    private void deleteItem() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            return;
        }

        db.collection("items")
                .document(itemId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        finish();
                        return;
                    }

                    String ownerId =
                            document.getString("userId");

                    if (ownerId == null ||
                            !ownerId.equals(user.getUid())) {

                        Toast.makeText(
                                this,
                                "אין הרשאה למחוק את הפריט",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    String savedImage =
                            document.getString("imageFileName");

                    db.collection("items")
                            .document(itemId)
                            .delete()
                            .addOnSuccessListener(unused -> {

                                if (savedImage != null) {

                                    File imageFile = new File(
                                            new File(
                                                    getFilesDir(),
                                                    "item_images"
                                            ),
                                            savedImage
                                    );

                                    if (imageFile.exists()) {
                                        imageFile.delete();
                                    }
                                }

                                Toast.makeText(
                                        this,
                                        "הפריט נמחק",
                                        Toast.LENGTH_SHORT
                                ).show();

                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(
                                            this,
                                            "המחיקה נכשלה",
                                            Toast.LENGTH_LONG
                                    ).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "שגיאה בבדיקת הפריט",
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    // יצירת כרטיס לבן עם פינות מעוגלות
    private LinearLayout createCard() {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
                dp(16),
                dp(16),
                dp(16),
                dp(16)
        );

        card.setBackground(
                roundedBackground(
                        Color.WHITE,
                        dp(24)
                )
        );

        card.setElevation(dp(4));

        return card;
    }

    // יצירת כפתור מעוצב
    private Button createButton(
            String text,
            int backgroundColor,
            int textColor
    ) {

        Button button = new Button(this);

        button.setText(text);
        button.setTextSize(16);
        button.setTextColor(textColor);
        button.setTypeface(null, Typeface.BOLD);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);

        button.setBackground(
                roundedBackground(
                        backgroundColor,
                        dp(30)
                )
        );

        button.setElevation(dp(3));

        return button;
    }

    // רקע עם פינות מעוגלות
    private GradientDrawable roundedBackground(
            int color,
            int radius
    ) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(radius);

        return drawable;
    }

    // רקע עם מסגרת
    private GradientDrawable roundedStrokeBackground(
            int backgroundColor,
            int strokeColor,
            int radius,
            int strokeWidth
    ) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(backgroundColor);
        drawable.setCornerRadius(radius);
        drawable.setStroke(
                strokeWidth,
                strokeColor
        );

        return drawable;
    }

    // רקע הדרגתי
    private GradientDrawable createGradient(
            int color1,
            int color2,
            int radius
    ) {

        GradientDrawable drawable =
                new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{color1, color2}
                );

        drawable.setCornerRadius(radius);

        return drawable;
    }

    // המרת dp
    private int dp(int value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }
}
