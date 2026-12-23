
package com.example.keepit;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;

public class AiChatActivity extends AppCompatActivity {

    private EditText etMessage;
    private Button btnSend;
    private LinearLayout chatContainer;
    private ScrollView chatScroll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_chat);

        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        chatContainer = findViewById(R.id.chatContainer);
        chatScroll = findViewById(R.id.chatScroll);

        btnSend.setOnClickListener(v -> sendMessage());

        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });
    }

    private void sendMessage() {

        String message = etMessage.getText().toString().trim();

        if (message.isEmpty()) {
            return;
        }

        addMessage(message, true);

        etMessage.setText("");

        // זמני: החיבור ל-AI האמיתי יתווסף בשלב הבא
        addMessage(
                "קיבלתי את ההודעה שלך! 💗 בקרוב אוכל לעזור לך עם רעיונות והמלצות.",
                false
        );
    }

    private void addMessage(String message, boolean isUser) {

        TextView textView = new TextView(this);

        textView.setText(message);
        textView.setTextSize(15);
        textView.setTextColor(Color.parseColor("#663D50"));
        textView.setPadding(24, 18, 24, 18);

        textView.setBackgroundColor(
                Color.parseColor(isUser ? "#F5D7E3" : "#FFFFFF")
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.gravity = isUser ? Gravity.END : Gravity.START;
        params.setMargins(8, 10, 8, 10);

        textView.setLayoutParams(params);

        chatContainer.addView(textView);

        chatScroll.post(() ->
                chatScroll.fullScroll(ViewGroup.FOCUS_DOWN)
        );
    }
}
