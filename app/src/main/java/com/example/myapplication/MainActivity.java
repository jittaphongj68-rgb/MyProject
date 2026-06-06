package com.example.myapplication;

import android.content.Intent; // 1. เติมตัวนำเข้าตั๋วเดินทางข้ามหน้าจอ
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    // คลังคำศัพท์จาก Computer Engineering Dictionary (105 คำ)
    private final List<String> vocabulary = Arrays.asList(
            // --- Computer Architecture & Organization ---
            "PIPELINING", "MICROARCHITECTURE", "SUPERSCALAR", "CACHE_COHERENCE", "BUS_ARBITRATION",
            "MICROINSTRUCTION", "VIRTUAL_MEMORY", "MEMORY_MAPPING", "INTERRUPT_VECTOR", "DIRECT_MEMORY_ACCESS",
            "INSTRUCTION_FETCH", "BRANCH_PREDICTION", "BARREL_SHIFTER", "REGISTER_FILE", "ALU_CONTROL",
            "COPROCESSOR", "WRITE_THROUGH", "WRITE_BACK", "FETCH_EXECUTE", "LINE_SIZE",

            // --- Digital Logic & Embedded Systems ---
            "MULTIPLEXER", "DEMULTIPLEXER", "FLIP_FLOP", "KARNAUGH_MAP", "SCHMITT_TRIGGER",
            "PROPAGATION_DELAY", "LOOK_AHEAD_CARRY", "FINITE_STATE_MACHINE", "ASYNCHRONOUS_COUNTER", "DIGITAL_COMPARATOR",
            "PULSE_WIDTH_MODULATION", "ANALOG_TO_DIGITAL", "MICROCONTROLLER", "BOOTLOADER", "REAL_TIME_KERNEL",
            "WATCHDOG_TIMER", "BUS_TOPOLOGY", "SERIAL_PERIPHERAL_INTERFACE", "INTER_INTEGRATED_CIRCUIT", "SIGNAL_INTEGRITY",

            // --- Operating Systems & Systems Programming ---
            "KERNEL_SPACE", "USER_SPACE", "CONTEXT_SWITCH", "PROCESS_SCHEDULING", "MUTUAL_EXCLUSION",
            "SEMAPHORE", "DEADLOCK_AVOIDANCE", "PAGING_ALGORITHM", "THRASHING", "MEMORY_FRAGMENTATION",
            "DEVICE_DRIVER", "SYSTEM_CALL", "INTER_PROCESS_COMMUNICATION", "SHARED_MEMORY", "THREAD_POOL",
            "FILE_DESCRIPTOR", "VIRTUAL_FILE_SYSTEM", "RACE_CONDITION", "CRITICAL_SECTION", "INODE_TABLE",

            // --- Data Structures & Algorithms ---
            "BINARY_SEARCH_TREE", "HASH_COLLISION", "ADJACENCY_MATRIX", "DIJKSTRA_ALGORITHM", "DYNAMIC_PROGRAMMING",
            "ASYMPTOTIC_ANALYSIS", "BIG_O_NOTATION", "QUICKSORT", "AMORTIZED_COST", "SPARSE_MATRIX",
            "AV_TREE", "RED_BLACK_TREE", "TOPOLOGICAL_SORT", "GREEDY_APPROACH", "RECURSION_TREE",
            "HEAPSORT", "BREADTH_FIRST_SEARCH", "DEPTH_FIRST_SEARCH", "DIRECTED_ACYCLIC_GRAPH", "COMPLEXITY_CLASS",

            // --- Computer Networks & Distributed Systems ---
            "PACKET_SWITCHING", "ROUTING_PROTOCOL", "TRANSPORT_LAYER", "THREE_WAY_HANDSHAKE", "FLOW_CONTROL",
            "CONGESTION_WINDOW", "SUBNET_MASK", "NETWORK_ADDRESS_TRANSLATION", "SOCKET_PROGRAMMING", "LOAD_BALANCER",
            "DISTRIBUTED_LEDGER", "CONSENSUS_MECHANISM", "REMOTE_PROCEDURE_CALL", "MESSAGE_QUEUE", "TIME_TO_LIVE",
            "CRYPTOGRAPHIC_NONCE", "PUBLIC_KEY_INFRASTRUCTURE", "ASYMMETRIC_ENCRYPTION", "BUFFER_OVERFLOW", "DENIAL_OF_SERVICE"
    );

    private String secretWord;
    private final Set<Integer> revealedIndices = new HashSet<>();

    private final int maxLives = 6;
    private int lives = maxLives;

    private HangmanView hangmanView;
    private TextView tvWordDisplay;
    private TextView tvLives;
    private Button btnHint;
    private GridLayout keyboardLayout;
    private final Map<Character, Button> buttonMap = new HashMap<>();
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        hangmanView = findViewById(R.id.hangmanView);
        tvWordDisplay = findViewById(R.id.tvWordDisplay);
        tvLives = findViewById(R.id.tvLives);
        btnHint = findViewById(R.id.btnHint);
        keyboardLayout = findViewById(R.id.keyboardLayout);
        Button btnRestart = findViewById(R.id.btnRestart);

        generateKeyboard();

        // 2. แก้ไขตรรกะตรงนี้: เปลี่ยนจากเริ่มเกมใหม่ ให้กดแล้วย้อนกลับไปหน้าหลัก (StartActivity)
        btnRestart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StartActivity.class);
            startActivity(intent);
            finish();
        });

        btnHint.setOnClickListener(v -> useHint());

        startGame();
    }

    private void generateKeyboard() {
        keyboardLayout.removeAllViews();
        buttonMap.clear();

        for (char c = 'A'; c <= 'Z'; c++) {
            final char charToGuess = c;
            Button button = new Button(this);
            button.setText(String.valueOf(c));
            button.setTextSize(14f);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 130;
            params.height = 130;
            params.setMargins(4, 4, 4, 4);
            button.setLayoutParams(params);

            button.setOnClickListener(v -> guessLetter(charToGuess));
            buttonMap.put(c, button);
            keyboardLayout.addView(button);
        }
    }

    private void startGame() {
        lives = maxLives;
        revealedIndices.clear();

        secretWord = vocabulary.get(random.nextInt(vocabulary.size())).toUpperCase();

        for (int i = 0; i < secretWord.length(); i++) {
            if (secretWord.charAt(i) == '_') {
                revealedIndices.add(i);
            }
        }

        for (Button button : buttonMap.values()) {
            button.setEnabled(true);
            button.setBackgroundColor(Color.parseColor("#6200EE"));
        }
        btnHint.setEnabled(true);
        hangmanView.setMistakes(0);

        int cleanLength = secretWord.replace("_", "").length();
        int freeQuota = cleanLength / 4;
        if (freeQuota < 1) {
            freeQuota = 1;
        }

        List<Integer> availableIndices = new ArrayList<>();
        for (int i = 0; i < secretWord.length(); i++) {
            if (secretWord.charAt(i) != '_') {
                availableIndices.add(i);
            }
        }

        if (!availableIndices.isEmpty()) {
            Collections.shuffle(availableIndices);
            for (int k = 0; k < freeQuota; k++) {
                if (k >= availableIndices.size()) break;
                int targetIndex = availableIndices.get(k);
                revealedIndices.add(targetIndex);

                char hintChar = secretWord.charAt(targetIndex);
                Button button = buttonMap.get(hintChar);
                if (button != null) {
                    button.setBackgroundColor(Color.LTGRAY);
                }
            }
        }

        updateUI();
    }

    private void updateUI() {
        StringBuilder displayStr = new StringBuilder();
        boolean isWon = true;

        for (int i = 0; i < secretWord.length(); i++) {
            char c = secretWord.charAt(i);
            if (revealedIndices.contains(i)) {
                displayStr.append(c).append(" ");
            } else {
                displayStr.append("_ ");
                isWon = false;
            }
        }
        tvWordDisplay.setText(displayStr.toString().trim());
        tvLives.setText("พลังชีวิต: " + lives + "/" + maxLives);

        hangmanView.setMistakes(maxLives - lives);

        if (isWon) {
            endGameDialog("ยินดีด้วย!", "คุณฉลาดมาก! คำศัพท์คือ: " + secretWord);
        } else if (lives <= 0) {
            endGameDialog("เกมโอเวอร์", "คุณถูกแขวนคอแล้ว! คำศัพท์ที่ถูกคือ: " + secretWord);
        }
    }

    private void guessLetter(char charToGuess) {
        Button button = buttonMap.get(charToGuess);

        List<Integer> matchingHiddenIndices = new ArrayList<>();
        for (int i = 0; i < secretWord.length(); i++) {
            if (secretWord.charAt(i) == charToGuess && !revealedIndices.contains(i)) {
                matchingHiddenIndices.add(i);
            }
        }

        if (!matchingHiddenIndices.isEmpty()) {
            int randomIndex = random.nextInt(matchingHiddenIndices.size());
            int targetIndex = matchingHiddenIndices.get(randomIndex);
            revealedIndices.add(targetIndex);

            if (matchingHiddenIndices.size() <= 1) {
                if (button != null) {
                    button.setEnabled(false);
                    button.setBackgroundColor(Color.GREEN);
                }
            } else {
                if (button != null) {
                    button.setBackgroundColor(Color.GREEN);
                }
            }
        } else {
            if (button != null) {
                button.setEnabled(false);
                button.setBackgroundColor(Color.RED);
            }
            lives--;
        }
        updateUI();
    }

    private void useHint() {
        if (lives <= 1) {
            new AlertDialog.Builder(this)
                    .setMessage("พลังชีวิตเหลือน้อยเกินไป! ไม่สามารถใช้ชีวิตสุดท้ายมาเซ่นสังเวยคำใบ้ได้")
                    .setPositiveButton("รับทราบ", null)
                    .create().show();
            return;
        }

        int cleanLength = secretWord.replace("_", "").length();
        int hintQuota = cleanLength / 4;
        if (hintQuota < 1) {
            hintQuota = 1;
        }

        List<Integer> hiddenIndices = new ArrayList<>();
        for (int i = 0; i < secretWord.length(); i++) {
            if (!revealedIndices.contains(i)) {
                hiddenIndices.add(i);
            }
        }

        if (!hiddenIndices.isEmpty()) {
            if (hintQuota > hiddenIndices.size()) {
                hintQuota = hiddenIndices.size();
            }

            Collections.shuffle(hiddenIndices);

            for (int k = 0; k < hintQuota; k++) {
                int targetIndex = hiddenIndices.get(k);
                revealedIndices.add(targetIndex);

                char hintChar = secretWord.charAt(targetIndex);
                Button button = buttonMap.get(hintChar);

                boolean stillHasMore = false;
                for (int i = 0; i < secretWord.length(); i++) {
                    if (secretWord.charAt(i) == hintChar && !revealedIndices.contains(i)) {
                        stillHasMore = true;
                        break;
                    }
                }

                if (button != null) {
                    if (stillHasMore) {
                        button.setBackgroundColor(Color.GREEN);
                    } else {
                        button.setEnabled(false);
                        button.setBackgroundColor(Color.GREEN);
                    }
                }
            }

            lives--;
            updateUI();
        }
    }

    private void endGameDialog(String title, String message) {
        for (Button button : buttonMap.values()) {
            button.setEnabled(false);
        }
        btnHint.setEnabled(false);

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("เล่นอีกครั้ง", (dialog, which) -> startGame())
                .create()
                .show();
    }

    // 3. เติมฟังก์ชันนี้ไว้ท้ายไฟล์: เมื่อกดปุ่มย้อนกลับของตัวเครื่อง ให้สลับหน้ากลับไปหน้าเมนูหลักทันที
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(MainActivity.this, StartActivity.class);
        startActivity(intent);
        finish();
    }
}