package sa.urtv.tv7;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class GameRoom {

    public static class Question {
        public final String q;
        public final String[] opts;
        public final int ans;
        public final String visual;

        public Question(String q, String[] opts, int ans, String visual) {
            this.q = q;
            this.opts = opts;
            this.ans = ans;
            this.visual = visual;
        }
    }

    public static final String TV_SOLO_PLAYER = "أنت (التلفزيون)";
    public static final String[] FIVE_CATEGORIES = {"إنسان", "حيوان", "نبات", "جماد", "بلاد"};
    private static final String[] FIVE_LETTERS = {"أ", "ب", "ت", "ج", "ح", "د", "ر", "س", "ش", "ع", "ف", "ك", "ل", "م", "ن", "هـ", "و", "ي"};

    public static final Map<String, Integer> scores = new LinkedHashMap<>();
    public static final Map<String, Integer> pendingRoundScores = new LinkedHashMap<>();
    public static final Map<String, Boolean> answered = new LinkedHashMap<>();
    public static final Map<String, Boolean> answeredCorrect = new LinkedHashMap<>();
    public static final Map<String, String> spyVotes = new LinkedHashMap<>();
    public static final Map<String, Integer> spyVoteCounts = new LinkedHashMap<>();
    public static final Map<String, String> fiveSubmissions = new LinkedHashMap<>();
    public static final Map<String, String[]> fiveRawWords = new LinkedHashMap<>();
    public static final Map<String, int[]> fiveWordPts = new LinkedHashMap<>();
    public static final Map<String, Integer> fiveRoundTotals = new LinkedHashMap<>();
    public static final List<String> buzzList = new ArrayList<>();
    public static final Set<String> buzzerEliminated = new LinkedHashSet<>();
    public static final List<String> guessFeed = new ArrayList<>();

    public static String mode = "lobby"; // lobby | quiz | spy | five | buzzer | charades | guess | finished
    public static String selectedGameId = "quiz";
    public static String quizBankName = "quiz";
    public static String quizCategory = QuestionBank.CAT_ALL;
    private static Context appCtx;
    public static String subPhase = "main"; // main | reveal | vote | result
    public static String gameTitle = "صالة الألعاب";
    public static int round = 0;
    public static int maxRounds = 5;
    public static int maxPlayers = 8; // 0 = unlimited
    public static boolean sfxEnabled = true;
    public static int roundTimeSetting = 20;
    public static boolean autoReveal = true;
    public static int revealStaySetting = 5; // 0 = manual, else auto-next seconds

    public static Question currentQ = QuestionBank.SAUDI_BANK[0];
    public static String roundWinner = "";
    private static String pendingWinner = "";
    public static String spyPlayer = "";
    private static String lastSpyPlayer = "";
    public static String spyCategory = "";
    public static String spyWord = "";
    public static String spyVoteSummary = "";
    public static String spyTurnAsker = "";
    public static String spyTurnTarget = "";
    public static int spyTurnStep = 0;
    private static final List<String> spyTurnOrder = new ArrayList<>();
    private static int spyTurnIdx = 0;
    public static String actorPlayer = "";
    private static int actorCursor = 0;
    public static String secretWord = "";
    public static String currentVisual = "lobby";
    public static String buzzerAnswer = "";
    public static String letter = "أ";
    public static String promptText = "";
    public static String lastActivityMsg = "";
    public static int clueStep = 1;
    public static boolean soloWordPeek = false;

    public static boolean revealed = false;
    public static boolean paused = false;
    private static long pauseStartedMs = 0L;
    private static long buzzerHoldStartMs = 0L;
    public static long roundStartMs = 0L;
    public static long revealedAtMs = 0L;
    public static int roundDurationSec = 20;

    private static final List<Question> deck = new ArrayList<>();
    private static int deckIdx = 0;
    private static final List<QuestionBank.SpyItem> spyDeck = new ArrayList<>();
    private static int spyDeckIdx = 0;
    private static final List<String> letterDeck = new ArrayList<>();
    private static int letterDeckIdx = 0;
    private static final List<String> charadesDeck = new ArrayList<>();
    private static int charadesDeckIdx = 0;
    private static final List<QuestionBank.RiddleItem> riddleDeck = new ArrayList<>();
    private static int riddleDeckIdx = 0;
    private static final List<QuestionBank.BuzzerItem> buzzerDeck = new ArrayList<>();
    private static int buzzerDeckIdx = 0;

    private static QuestionBank.RiddleItem currentRiddle = QuestionBank.RIDDLE_BANK[0];
    private static QuestionBank.BuzzerItem currentBuzzer = QuestionBank.BUZZER_BANK[0];
    private static final Random rnd = new Random();

    public static synchronized boolean join(String name) {
        if (name == null) return false;
        String clean = name.trim().replaceAll("\\s+", " ");
        if (clean.isEmpty()) return false;
        if (clean.length() > 24) clean = clean.substring(0, 24).trim();
        if (scores.containsKey(clean)) return true;
        if (maxPlayers > 0 && realPlayerCount() >= maxPlayers) return false;
        scores.remove(TV_SOLO_PLAYER);
        scores.put(clean, 0);
        return true;
    }

    public static synchronized void leave(String name) {
        if (name == null) return;
        String clean = name.trim();
        scores.remove(clean);
        pendingRoundScores.remove(clean);
        answered.remove(clean);
        answeredCorrect.remove(clean);
        spyVotes.remove(clean);
        fiveSubmissions.remove(clean);
        fiveRawWords.remove(clean);
        fiveWordPts.remove(clean);
        fiveRoundTotals.remove(clean);
        buzzList.remove(clean);
        buzzerEliminated.remove(clean);
        if (clean.equals(roundWinner)) roundWinner = buzzList.isEmpty() ? "" : buzzList.get(0);
    }

    private static int realPlayerCount() {
        int c = scores.size();
        if (scores.containsKey(TV_SOLO_PLAYER)) c--;
        return Math.max(0, c);
    }

    private static void clearPerRoundState() {
        pendingRoundScores.clear();
        answered.clear();
        answeredCorrect.clear();
        spyVotes.clear();
        spyVoteCounts.clear();
        spyVoteSummary = "";
        fiveSubmissions.clear();
        fiveRawWords.clear();
        fiveWordPts.clear();
        fiveRoundTotals.clear();
        buzzList.clear();
        buzzerEliminated.clear();
        guessFeed.clear();
        roundWinner = "";
        pendingWinner = "";
        lastActivityMsg = "";
        revealed = false;
        paused = false;
        pauseStartedMs = 0L;
        buzzerHoldStartMs = 0L;
        revealedAtMs = 0L;
        soloWordPeek = false;
        clueStep = 1;
    }

    public static synchronized void clearPlayers() {
        scores.clear();
        clearPerRoundState();
        mode = "lobby";
        subPhase = "main";
        gameTitle = "صالة الألعاب";
        round = 0;
        promptText = "";
        lastSpyPlayer = "";
        actorCursor = 0;
    }

    public static synchronized void loadDefaults(Context ctx) {
        if (ctx == null) return;
        appCtx = ctx.getApplicationContext();
        maxPlayers = Prefs.getGameDefaultPlayers(appCtx);
        maxRounds = Prefs.getGameDefaultRounds(appCtx);
        roundTimeSetting = Prefs.getGameDefaultTime(appCtx);
        sfxEnabled = Prefs.isGameDefaultSfx(appCtx);
        revealStaySetting = Prefs.getQuizRevealStaySec(appCtx);
    }

    public static synchronized void initContext(Context ctx) {
        if (ctx != null) appCtx = ctx.getApplicationContext();
    }

    public static synchronized void prepareRoom(String gameId, String title) {
        prepareRoom(null, gameId, title);
    }

    public static synchronized void prepareRoom(Context ctx, String gameId, String title) {
        if (ctx != null) appCtx = ctx.getApplicationContext();
        scores.remove(TV_SOLO_PLAYER);
        for (String k : new ArrayList<>(scores.keySet())) {
            scores.put(k, 0);
        }
        clearPerRoundState();
        selectedGameId = gameId;
        gameTitle = title;
        mode = "lobby";
        subPhase = "main";
        round = 0;
        promptText = "";
    }

    public static synchronized void beginSelectedGame() {
        scores.remove(TV_SOLO_PLAYER);
        for (String k : new ArrayList<>(scores.keySet())) {
            scores.put(k, 0);
        }
        clearPerRoundState();
        round = 0;
        lastSpyPlayer = "";
        actorCursor = 0;

        switch (selectedGameId) {
            case "flags": startQuizType("أعلام وعواصم", "flags"); break;
            case "proverb": startQuizType("الكلمة المفقودة", "proverb"); break;
            case "tf": startQuizType("صح أم خطأ", "tf"); break;
            case "math": startQuizType("تحدي الرياضيات", "math"); break;
            case "spy": startSpyMatch(); break;
            case "five": startFiveMatch(); break;
            case "buzzer": startBuzzerMatch(); break;
            case "charades": startCharadesMatch(); break;
            case "guess": startGuessMatch(); break;
            default:
                String catLabel = QuestionBank.CAT_ALL.equals(quizCategory)
                        ? "الأسرع"
                        : "الأسرع (" + QuestionBank.categoryTitle(quizCategory) + ")";
                startQuizType(catLabel, "quiz");
                break;
        }
    }

    public static synchronized void backToLobby() {
        scores.remove(TV_SOLO_PLAYER);
        clearPerRoundState();
        mode = "lobby";
        subPhase = "main";
        gameTitle = "صالة الألعاب";
        round = 0;
        promptText = "";
    }

    // ==================== QUIZ / FLAGS / PROVERB / TF / MATH ====================

    public static synchronized void startQuizType(String title, String bankName) {
        for (String k : new ArrayList<>(scores.keySet())) scores.put(k, 0);
        gameTitle = title;
        quizBankName = bankName;
        deck.clear();
        if (!"math".equals(bankName)) {
            deck.addAll(QuestionBank.buildFreshDeck(appCtx, bankName, quizCategory, Math.max(maxRounds + 2, 16)));
            final String fBank = bankName;
            final String fCat = quizCategory;
            final int fCount = Math.min(6, Math.max(3, maxRounds - 1));
            new Thread(() -> {
                List<Question> aiQs = AiHelper.generateAiQuestions(appCtx, fBank, fCat, fCount);
                if (aiQs != null && !aiQs.isEmpty()) {
                    synchronized (GameRoom.class) {
                        if ("quiz".equals(mode) && fBank.equals(quizBankName)) {
                            int insertAt = Math.min(deckIdx + 1, deck.size());
                            deck.addAll(insertAt, aiQs);
                        }
                    }
                }
            }).start();
        }
        deckIdx = 0;
        mode = "quiz";
        subPhase = "main";
        round = 0;
        nextQuizRound();
    }

    public static synchronized void nextQuizRound() {
        if (round >= maxRounds) {
            finishNow();
            return;
        }
        round++;
        clearPerRoundState();
        roundDurationSec = Math.max(10, roundTimeSetting);
        roundStartMs = System.currentTimeMillis();

        if ("math".equals(quizBankName)) {
            currentQ = generateMathQuestion();
        } else {
            if (deck.isEmpty() || deckIdx >= deck.size()) {
                deck.clear();
                deck.addAll(QuestionBank.buildFreshDeck(appCtx, quizBankName, quizCategory, Math.max(maxRounds + 2, 16)));
                deckIdx = 0;
            }
            if (!deck.isEmpty()) {
                currentQ = deck.get(deckIdx++);
                QuestionBank.markSeen(appCtx, currentQ.q);
            }
        }
        currentVisual = currentQ.visual;
    }

    private static Question generateMathQuestion() {
        int kind = rnd.nextInt(5);
        int a, b, c, ans;
        String expr;
        if (kind == 0) {
            a = 6 + rnd.nextInt(14);
            b = 3 + rnd.nextInt(8);
            c = 4 + rnd.nextInt(20);
            ans = a * b + c;
            expr = a + " × " + b + " + " + c;
        } else if (kind == 1) {
            b = 4 + rnd.nextInt(9);
            ans = 5 + rnd.nextInt(15);
            a = b * ans;
            expr = a + " ÷ " + b;
        } else if (kind == 2) {
            a = 120 + rnd.nextInt(240);
            b = 25 + rnd.nextInt(85);
            c = 10 + rnd.nextInt(35);
            ans = a - b + c;
            expr = a + " - " + b + " + " + c;
        } else if (kind == 3) {
            a = 4 + rnd.nextInt(11);
            b = 5 + rnd.nextInt(14);
            ans = a * a + b;
            expr = "(" + a + " × " + a + ") + " + b;
        } else {
            a = 8 + rnd.nextInt(12);
            b = 4 + rnd.nextInt(7);
            c = 5 + rnd.nextInt(18);
            ans = a * b - c;
            expr = a + " × " + b + " - " + c;
        }
        String q = "كم ناتج:  \u202A" + expr + "\u202C  ؟";
        Set<Integer> used = new LinkedHashSet<>();
        used.add(ans);
        int tries = 0;
        while (used.size() < 4 && tries < 60) {
            tries++;
            int delta = (rnd.nextInt(6) + 1) * (rnd.nextBoolean() ? 1 : -1) * (ans > 50 ? 2 : 1);
            int cand = Math.max(1, ans + delta);
            used.add(cand);
        }
        while (used.size() < 4) used.add(ans + used.size() + 3);
        List<Integer> list = new ArrayList<>(used);
        Collections.shuffle(list, rnd);
        String[] opts = new String[4];
        int correctIdx = 0;
        for (int i = 0; i < 4; i++) {
            opts[i] = String.valueOf(list.get(i));
            if (list.get(i) == ans) correctIdx = i;
        }
        return new Question(q, opts, correctIdx, "math");
    }

    private static void commitQuizReveal() {
        if (revealed) return;
        revealed = true;
        revealedAtMs = System.currentTimeMillis();
        roundWinner = pendingWinner;
        for (Map.Entry<String, Integer> e : pendingRoundScores.entrySet()) {
            scores.put(e.getKey(), scores.getOrDefault(e.getKey(), 0) + e.getValue());
        }
    }

    public static synchronized void submitTvChoice(int idx) {
        if (!"quiz".equals(mode) || revealed || paused) return;
        if (!scores.containsKey(TV_SOLO_PLAYER)) {
            if (!scores.isEmpty()) return;
            scores.put(TV_SOLO_PLAYER, 0);
        }
        submitAnswer(TV_SOLO_PLAYER, idx);
    }

    // ==================== SPY ("واحد مو معنا") ====================

    public static synchronized void startSpyMatch() {
        gameTitle = "واحد مو معنا";
        mode = "spy";
        spyDeck.clear();
        spyDeck.addAll(QuestionBank.buildSpyDeck());
        spyDeckIdx = 0;
        round = 0;
        nextSpyRound();
    }

    public static synchronized void nextSpyRound() {
        if (round >= maxRounds) {
            finishNow();
            return;
        }
        round++;
        clearPerRoundState();
        subPhase = "reveal";
        currentVisual = "spy";

        if (spyDeck.isEmpty() || spyDeckIdx >= spyDeck.size()) {
            spyDeck.clear();
            spyDeck.addAll(QuestionBank.buildSpyDeck());
            spyDeckIdx = 0;
        }
        QuestionBank.SpyItem item = spyDeck.get(spyDeckIdx++);
        spyCategory = item.cat;
        spyWord = item.word;

        List<String> players = realPlayers();
        if (players.size() >= 2) {
            List<String> candidates = new ArrayList<>(players);
            if (candidates.size() > 1 && !lastSpyPlayer.isEmpty()) {
                candidates.remove(lastSpyPlayer);
            }
            spyPlayer = candidates.get(rnd.nextInt(candidates.size()));
            lastSpyPlayer = spyPlayer;
        } else {
            spyPlayer = "";
        }

        roundDurationSec = Math.max(15, roundTimeSetting);
        roundStartMs = System.currentTimeMillis();
        spyTurnOrder.clear();
        spyTurnIdx = 0;
        spyTurnStep = 0;
        spyTurnAsker = "";
        spyTurnTarget = "";
        if (players.size() < 2) {
            promptText = "امسحوا الباركود للدخول من جوالين أو أكثر (يفضّل 3+ لاعبين) للبدء!";
            lastActivityMsg = "التصنيف المختار: " + spyCategory;
        } else {
            spyTurnOrder.addAll(players);
            Collections.shuffle(spyTurnOrder, rnd);
            spyTurnStep = 1;
            spyTurnAsker = spyTurnOrder.get(0);
            spyTurnTarget = spyTurnOrder.get(1 % spyTurnOrder.size());
            promptText = "التصنيف: «" + spyCategory + "» — الدور 1: «" + spyTurnAsker + "» يسأل «" + spyTurnTarget + "»!";
            lastActivityMsg = "💬 الدور 1: " + spyTurnAsker + " ⬅ يسأل ⬅ " + spyTurnTarget;
        }
    }

    public static synchronized void advanceSpyTurn() {
        if (!"spy".equals(mode) || !"reveal".equals(subPhase) || spyTurnOrder.size() < 2) return;
        spyTurnIdx = (spyTurnIdx + 1) % spyTurnOrder.size();
        spyTurnStep++;
        spyTurnAsker = spyTurnOrder.get(spyTurnIdx);
        spyTurnTarget = spyTurnOrder.get((spyTurnIdx + 1) % spyTurnOrder.size());
        promptText = "التصنيف: «" + spyCategory + "» — الدور " + spyTurnStep + ": «" + spyTurnAsker + "» يسأل «" + spyTurnTarget + "»!";
        lastActivityMsg = "💬 الدور " + spyTurnStep + ": " + spyTurnAsker + " ⬅ يسأل ⬅ " + spyTurnTarget;
    }

    public static synchronized void advanceSpyPhase() {
        if (!"spy".equals(mode)) return;
        if ("reveal".equals(subPhase)) {
            if (realPlayers().size() < 2) {
                lastActivityMsg = "⚠️ أضف لاعبين من الجوالات أولاً لإجراء التصويت!";
                return;
            }
            subPhase = "vote";
            spyVotes.clear();
            roundDurationSec = Math.max(15, roundTimeSetting);
            roundStartMs = System.currentTimeMillis();
            promptText = "🗳️ وقت التصويت! اختر من تظن أنه «المخفي» من جوالك الآن";
            lastActivityMsg = "صوّت 0 من " + realPlayers().size();
        } else if ("vote".equals(subPhase)) {
            resolveSpyVote();
        } else {
            nextSpyRound();
        }
    }

    private static void resolveSpyVote() {
        if ("result".equals(subPhase) && revealed) return;
        subPhase = "result";
        revealed = true;
        revealedAtMs = System.currentTimeMillis();

        spyVoteCounts.clear();
        StringBuilder details = new StringBuilder();
        for (Map.Entry<String, String> e : spyVotes.entrySet()) {
            String target = e.getValue();
            spyVoteCounts.put(target, spyVoteCounts.getOrDefault(target, 0) + 1);
            if (details.length() > 0) details.append("  •  ");
            details.append(e.getKey()).append(" ⬅ ").append(target);
        }
        spyVoteSummary = details.toString();

        int spyCount = spyPlayer.isEmpty() ? 0 : spyVoteCounts.getOrDefault(spyPlayer, 0);
        int maxOtherCount = 0;
        for (Map.Entry<String, Integer> e : spyVoteCounts.entrySet()) {
            if (!e.getKey().equals(spyPlayer) && e.getValue() > maxOtherCount) {
                maxOtherCount = e.getValue();
            }
        }
        boolean caught = spyCount > 0 && spyCount > maxOtherCount;
        if (caught) {
            for (Map.Entry<String, String> e : spyVotes.entrySet()) {
                if (e.getValue().equals(spyPlayer)) {
                    scores.put(e.getKey(), scores.getOrDefault(e.getKey(), 0) + 150);
                }
            }
            roundWinner = "الفريق";
            lastActivityMsg = "🎉 تم كشف المخفي (" + spyCount + " أصوات)! +150 لمن صادوه";
        } else {
            if (!spyPlayer.isEmpty()) {
                scores.put(spyPlayer, scores.getOrDefault(spyPlayer, 0) + 200);
            }
            roundWinner = spyPlayer.isEmpty() ? "—" : spyPlayer;
            lastActivityMsg = spyVotes.isEmpty()
                    ? "⏰ لم يكتمل التصويت — نجا المخفي (+200)!"
                    : "🕵️‍♂️ نجا المخفي " + roundWinner + " وخدع الجميع (+200)!";
        }
        promptText = "👀 المخفي: «" + (spyPlayer.isEmpty() ? "—" : spyPlayer) + "»   •   الكلمة: «" + spyWord + "»";
    }

    // ==================== FIVE ("خمس خانات") ====================

    public static synchronized void startFiveMatch() {
        gameTitle = "خمس خانات";
        mode = "five";
        letterDeck.clear();
        Collections.addAll(letterDeck, FIVE_LETTERS);
        Collections.shuffle(letterDeck, rnd);
        letterDeckIdx = 0;
        round = 0;
        nextFiveRound();
    }

    public static synchronized void nextFiveRound() {
        if (round >= maxRounds) {
            finishNow();
            return;
        }
        round++;
        clearPerRoundState();
        subPhase = "main";
        currentVisual = "five";

        if (letterDeck.isEmpty() || letterDeckIdx >= letterDeck.size()) {
            letterDeck.clear();
            Collections.addAll(letterDeck, FIVE_LETTERS);
            Collections.shuffle(letterDeck, rnd);
            letterDeckIdx = 0;
        }
        String rawLetter = letterDeck.get(letterDeckIdx++);
        letter = rawLetter.replace("ـ", "");
        roundDurationSec = Math.max(15, roundTimeSetting);
        roundStartMs = System.currentTimeMillis();
        promptText = "اكتبوا في جوالاتكم (إنسان، حيوان، نبات، جماد، بلاد) تبدأ بحرف «" + letter + "»!";
        lastActivityMsg = "الحرف المطلوب: «" + letter + "»";
    }

    private static boolean isValidFiveWord(String raw, String normLetter, Set<String> seenInPlayer) {
        if (raw == null) return false;
        String norm = normalizeAr(raw).replaceAll("[^\\p{L}]", "");
        if (norm.length() < 2) return false;
        if (!norm.startsWith(normLetter)) return false;
        return seenInPlayer.add(norm);
    }

    public static synchronized String submitFive(String name, String[] words) {
        if (!"five".equals(mode) || revealed) return "ignored";
        if (paused) return "paused";
        if (!join(name) || fiveSubmissions.containsKey(name)) return "ignored";

        String[] clean = new String[5];
        for (int i = 0; i < 5; i++) {
            clean[i] = (words != null && i < words.length && words[i] != null) ? words[i].trim() : "";
        }
        fiveRawWords.put(name, clean);
        fiveSubmissions.put(name, "✅ تم الإرسال — مخفي حتى انتهاء الجولة");
        lastActivityMsg = "✅ أرسل " + name + " إجاباته (" + fiveSubmissions.size() + " / " + Math.max(1, realPlayerCount()) + ")";

        if (realPlayerCount() > 0 && fiveSubmissions.size() >= realPlayerCount()) {
            resolveFiveRound();
        }
        return "ok";
    }

    private static void resolveFiveRound() {
        if (revealed) return;
        revealed = true;
        revealedAtMs = System.currentTimeMillis();

        String normLetter = normalizeAr(letter);
        Map<Integer, Map<String, Integer>> freqPerSlot = new HashMap<>();
        Map<String, boolean[]> validFlags = new LinkedHashMap<>();

        for (Map.Entry<String, String[]> entry : fiveRawWords.entrySet()) {
            String player = entry.getKey();
            String[] words = entry.getValue();
            boolean[] flags = new boolean[5];
            Set<String> seenByPlayer = new HashSet<>();
            for (int i = 0; i < 5; i++) {
                String w = words[i];
                boolean ok = isValidFiveWord(w, normLetter, seenByPlayer);
                flags[i] = ok;
                if (ok) {
                    String nw = normalizeAr(w).replaceAll("[^\\p{L}]", "");
                    Map<String, Integer> slotMap = freqPerSlot.computeIfAbsent(i, k -> new HashMap<>());
                    slotMap.put(nw, slotMap.getOrDefault(nw, 0) + 1);
                }
            }
            validFlags.put(player, flags);
        }

        String bestPlayer = "";
        int bestRoundPts = -1;
        for (Map.Entry<String, String[]> entry : fiveRawWords.entrySet()) {
            String player = entry.getKey();
            String[] words = entry.getValue();
            boolean[] flags = validFlags.get(player);
            int[] ptsArr = new int[5];
            int total = 0;
            int validCount = 0;
            StringBuilder line = new StringBuilder();

            for (int i = 0; i < 5; i++) {
                if (flags != null && flags[i]) {
                    String nw = normalizeAr(words[i]).replaceAll("[^\\p{L}]", "");
                    int count = freqPerSlot.get(i).getOrDefault(nw, 1);
                    int p = count > 1 ? 15 : 25;
                    ptsArr[i] = p;
                    total += p;
                    validCount++;
                } else {
                    ptsArr[i] = 0;
                }
                if (i > 0) line.append(" • ");
                line.append(words[i].isEmpty() ? "—" : words[i]).append(ptsArr[i] > 0 ? (" (+" + ptsArr[i] + ")") : " (✗)");
            }
            fiveWordPts.put(player, ptsArr);
            fiveRoundTotals.put(player, total);
            scores.put(player, scores.getOrDefault(player, 0) + total);
            fiveSubmissions.put(player, line + "  = +" + total + " (" + validCount + "/5)");
            if (total > bestRoundPts && total > 0) {
                bestRoundPts = total;
                bestPlayer = player;
            }
        }
        roundWinner = bestPlayer;
        promptText = fiveRawWords.isEmpty()
                ? "⏰ انتهى الوقت! الحرف كان «" + letter + "»"
                : ("الحرف كان «" + letter + "»" + (bestPlayer.isEmpty() ? "" : "  •  🏆 الأعلى في الجولة: " + bestPlayer + " (+" + bestRoundPts + ")"));
        lastActivityMsg = fiveRawWords.isEmpty()
                ? "لم تُرسل كلمات"
                : "🤖 جاري التحكيم الذكي للكلمات (+25 فريد / +15 مكرر)...";

        if (appCtx != null && !fiveRawWords.isEmpty()) {
            final int capturedRound = round;
            final String capturedLetter = letter;
            final Map<String, String[]> snapshot = new LinkedHashMap<>(fiveRawWords);
            new Thread(() -> {
                Map<String, boolean[]> aiFlags = AiHelper.judgeFiveWords(appCtx, capturedLetter, snapshot);
                if (aiFlags != null) {
                    applyFiveAiJudgment(capturedRound, aiFlags);
                }
            }, "urtv7-five-ai").start();
        }
    }

    private static synchronized void applyFiveAiJudgment(int targetRound, Map<String, boolean[]> aiFlags) {
        if (!"five".equals(mode) || !revealed || round != targetRound) return;
        String normLetter = normalizeAr(letter);
        Map<Integer, Map<String, Integer>> freqPerSlot = new HashMap<>();
        Map<String, boolean[]> finalFlags = new LinkedHashMap<>();

        for (Map.Entry<String, String[]> entry : fiveRawWords.entrySet()) {
            String player = entry.getKey();
            String[] words = entry.getValue();
            boolean[] ai = aiFlags.get(player);
            boolean[] flags = new boolean[5];
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < 5; i++) {
                boolean localOk = isValidFiveWord(words[i], normLetter, seen);
                boolean ok = localOk && (ai == null || ai[i]);
                flags[i] = ok;
                if (ok) {
                    String nw = normalizeAr(words[i]).replaceAll("[^\\p{L}]", "");
                    Map<String, Integer> slotMap = freqPerSlot.computeIfAbsent(i, k -> new HashMap<>());
                    slotMap.put(nw, slotMap.getOrDefault(nw, 0) + 1);
                }
            }
            finalFlags.put(player, flags);
        }

        String bestPlayer = "";
        int bestRoundPts = -1;
        for (Map.Entry<String, String[]> entry : fiveRawWords.entrySet()) {
            String player = entry.getKey();
            String[] words = entry.getValue();
            boolean[] flags = finalFlags.get(player);
            int oldTotal = fiveRoundTotals.getOrDefault(player, 0);
            int[] ptsArr = new int[5];
            int newTotal = 0;
            int validCount = 0;
            StringBuilder line = new StringBuilder();
            for (int i = 0; i < 5; i++) {
                if (flags != null && flags[i]) {
                    String nw = normalizeAr(words[i]).replaceAll("[^\\p{L}]", "");
                    int count = freqPerSlot.get(i).getOrDefault(nw, 1);
                    int p = count > 1 ? 15 : 25;
                    ptsArr[i] = p;
                    newTotal += p;
                    validCount++;
                } else {
                    ptsArr[i] = 0;
                }
                if (i > 0) line.append(" • ");
                line.append(words[i].isEmpty() ? "—" : words[i]).append(ptsArr[i] > 0 ? (" (+" + ptsArr[i] + ")") : " (✗)");
            }
            fiveWordPts.put(player, ptsArr);
            fiveRoundTotals.put(player, newTotal);
            scores.put(player, Math.max(0, scores.getOrDefault(player, 0) - oldTotal + newTotal));
            fiveSubmissions.put(player, line + "  = +" + newTotal + " (" + validCount + "/5)");
            if (newTotal > bestRoundPts && newTotal > 0) {
                bestRoundPts = newTotal;
                bestPlayer = player;
            }
        }
        roundWinner = bestPlayer;
        lastActivityMsg = "🤖 تم التحكيم بالذكاء الاصطناعي ✅ (+25 فريد / +15 مكرر)";
    }

    // ==================== BUZZER ("أسرع زر") ====================

    public static synchronized void startBuzzerMatch() {
        gameTitle = "أسرع زر";
        mode = "buzzer";
        buzzerDeck.clear();
        buzzerDeck.addAll(QuestionBank.buildBuzzerDeck());
        buzzerDeckIdx = 0;
        round = 0;
        nextBuzzerRound();
    }

    public static synchronized void nextBuzzerRound() {
        if (round >= maxRounds) {
            finishNow();
            return;
        }
        round++;
        clearPerRoundState();
        subPhase = "main";

        if (buzzerDeck.isEmpty() || buzzerDeckIdx >= buzzerDeck.size()) {
            buzzerDeck.clear();
            buzzerDeck.addAll(QuestionBank.buildBuzzerDeck());
            buzzerDeckIdx = 0;
        }
        currentBuzzer = buzzerDeck.get(buzzerDeckIdx++);
        currentVisual = currentBuzzer.visual;
        buzzerAnswer = currentBuzzer.answer;

        roundDurationSec = Math.max(10, roundTimeSetting);
        roundStartMs = System.currentTimeMillis();
        promptText = currentBuzzer.prompt;
        lastActivityMsg = "🔴 اضغطوا الزر الأحمر على الجوالات الآن!";
    }

    public static synchronized void buzzerTvReveal() {
        if (!"buzzer".equals(mode) || revealed) return;
        revealed = true;
        revealedAtMs = System.currentTimeMillis();
        buzzerHoldStartMs = 0L;
        promptText = currentBuzzer.prompt;
        lastActivityMsg = "💡 الإجابة: «" + buzzerAnswer + "»";
    }

    public static synchronized void judgeBuzzer(boolean correct) {
        if (!"buzzer".equals(mode) || roundWinner.isEmpty()) return;
        String player = roundWinner;
        long now = System.currentTimeMillis();
        if (correct) {
            scores.put(player, scores.getOrDefault(player, 0) + 150);
            revealed = true;
            revealedAtMs = now;
            buzzerHoldStartMs = 0L;
            promptText = currentBuzzer.prompt;
            lastActivityMsg = "✅ إجابة صحيحة لـ " + player + " (+150) — الإجابة: «" + buzzerAnswer + "»";
        } else {
            scores.put(player, Math.max(0, scores.getOrDefault(player, 0) - 50));
            buzzerEliminated.add(player);
            buzzList.remove(player);
            roundWinner = buzzList.isEmpty() ? "" : buzzList.get(0);
            if (roundWinner.isEmpty()) {
                if (buzzerHoldStartMs > 0L && roundStartMs > 0L) {
                    roundStartMs += Math.max(0L, now - buzzerHoldStartMs);
                }
                buzzerHoldStartMs = 0L;
                lastActivityMsg = "❌ خطأ من " + player + " (-50) — الجرس مفتوح مجدداً للبقية!";
            } else {
                buzzerHoldStartMs = now;
                lastActivityMsg = "❌ خطأ من " + player + " (-50) — الدور الآن على ⚡ " + roundWinner;
            }
            promptText = currentBuzzer.prompt;
        }
    }

    // ==================== CHARADES ("بدون كلام") ====================

    public static synchronized void startCharadesMatch() {
        gameTitle = "بدون كلام";
        mode = "charades";
        charadesDeck.clear();
        charadesDeck.addAll(QuestionBank.buildCharadesDeck());
        charadesDeckIdx = 0;
        round = 0;
        nextCharadesRound();
    }

    public static synchronized void nextCharadesRound() {
        if (round >= maxRounds) {
            finishNow();
            return;
        }
        round++;
        clearPerRoundState();
        subPhase = "main";
        currentVisual = "charades";

        if (charadesDeck.isEmpty() || charadesDeckIdx >= charadesDeck.size()) {
            charadesDeck.clear();
            charadesDeck.addAll(QuestionBank.buildCharadesDeck());
            charadesDeckIdx = 0;
        }
        secretWord = charadesDeck.get(charadesDeckIdx++);

        List<String> players = realPlayers();
        if (!players.isEmpty()) {
            actorPlayer = players.get(actorCursor % players.size());
            actorCursor++;
        } else {
            actorPlayer = "";
        }

        roundDurationSec = Math.max(15, roundTimeSetting);
        roundStartMs = System.currentTimeMillis();
        if (actorPlayer.isEmpty()) {
            promptText = "🎭 وضع التلفزيون — اضغط «كشف للممثل» ليرى المشهد سراً دون البقية!";
            lastActivityMsg = "مثّل بالحركات فقط، ومن يخمن أولاً يفوز!";
        } else {
            promptText = "🎭 الممثل الآن: «" + actorPlayer + "» (الجملة ظهرت على جواله سراً!)";
            lastActivityMsg = "اكتبوا تخمينكم في الجوال أو أعلنوا الإجابة صوتياً!";
        }
    }

    public static synchronized void toggleSoloWordPeek() {
        if (!"charades".equals(mode) || revealed) return;
        soloWordPeek = !soloWordPeek;
    }

    public static synchronized void awardCharadesWinner(String winnerName) {
        if (!"charades".equals(mode) || revealed) return;
        if (winnerName == null || winnerName.trim().isEmpty()) {
            revealed = true;
            revealedAtMs = System.currentTimeMillis();
            promptText = "✅ تم تمثيل المشهد: «" + secretWord + "»";
            lastActivityMsg = "أحسنتم!";
            return;
        }
        String win = winnerName.trim();
        if (scores.containsKey(win)) {
            scores.put(win, scores.getOrDefault(win, 0) + 150);
        }
        if (!actorPlayer.isEmpty() && !actorPlayer.equals(win) && scores.containsKey(actorPlayer)) {
            scores.put(actorPlayer, scores.getOrDefault(actorPlayer, 0) + 100);
        }
        roundWinner = win;
        revealed = true;
        revealedAtMs = System.currentTimeMillis();
        lastActivityMsg = "🎉 أصابها " + win + " (+150)" + (!actorPlayer.isEmpty() && !actorPlayer.equals(win) ? " والممثل " + actorPlayer + " (+100)!" : "!");
        promptText = "✅ المشهد الصحيح: «" + secretWord + "» — الفائز: " + win;
    }

    // ==================== GUESS ("خمّن الكلمة") ====================

    public static synchronized void startGuessMatch() {
        gameTitle = "خمّن الكلمة";
        mode = "guess";
        riddleDeck.clear();
        riddleDeck.addAll(QuestionBank.buildRiddleDeck());
        riddleDeckIdx = 0;
        round = 0;
        nextGuessRound();
    }

    public static synchronized void nextGuessRound() {
        if (round >= maxRounds) {
            finishNow();
            return;
        }
        round++;
        clearPerRoundState();
        subPhase = "main";
        currentVisual = "guess";

        if (riddleDeck.isEmpty() || riddleDeckIdx >= riddleDeck.size()) {
            riddleDeck.clear();
            riddleDeck.addAll(QuestionBank.buildRiddleDeck());
            riddleDeckIdx = 0;
        }
        currentRiddle = riddleDeck.get(riddleDeckIdx++);
        secretWord = currentRiddle.word;

        roundDurationSec = Math.max(15, roundTimeSetting);
        roundStartMs = System.currentTimeMillis();
        clueStep = 1;
        promptText = currentRiddle.clues[0];
        lastActivityMsg = "تلميح 1 من 3 — اكتبوا الإجابة من جوالاتكم!";
    }

    public static synchronized void advanceGuessClueOrReveal() {
        if (!"guess".equals(mode) || revealed) return;
        if (clueStep < 3) {
            clueStep++;
            int sliceSec = Math.max(4, roundDurationSec / 3);
            long minElapsedMs = (clueStep - 1) * sliceSec * 1000L + 100L;
            long now = System.currentTimeMillis();
            if (now - roundStartMs < minElapsedMs) {
                roundStartMs = now - minElapsedMs;
            }
            updateGuessPromptText(clueStep - 1);
        } else {
            revealGuessTimeout(false);
        }
    }

    private static void updateGuessPromptText(int zeroIdx) {
        String clue = currentRiddle.clues[Math.max(0, Math.min(2, zeroIdx))];
        if (zeroIdx >= 2) {
            promptText = clue + "   (" + buildWordHint(secretWord) + ")";
        } else {
            promptText = clue;
        }
        clueStep = zeroIdx + 1;
        if (guessFeed.isEmpty()) {
            lastActivityMsg = "تلميح " + clueStep + " من 3 — اكتبوا الإجابة الآن!";
        }
    }

    private static String buildWordHint(String word) {
        if (word == null || word.isEmpty()) return "";
        if (word.startsWith("ال") && word.length() > 3) {
            char rootFirst = word.charAt(2);
            return word.length() + " أحرف • يبدأ بـ «الـ" + rootFirst + "»";
        }
        return word.length() + " أحرف • يبدأ بحرف «" + word.charAt(0) + "»";
    }

    private static void revealGuessTimeout(boolean timedOut) {
        if (revealed) return;
        revealed = true;
        revealedAtMs = System.currentTimeMillis();
        promptText = (timedOut ? "⏰ انتهى الوقت! " : "👁️ ") + "الإجابة الصحيحة: «" + secretWord + "»";
        lastActivityMsg = timedOut ? "لم يصل أحد للإجابة هذه الجولة" : "تم كشف اللغز";
    }

    // ==================== UNIFIED PAUSE / TICK / NEXT / FINISH ====================

    public static synchronized void togglePause() {
        if ("lobby".equals(mode) || "finished".equals(mode)) return;
        long now = System.currentTimeMillis();
        if (!paused) {
            paused = true;
            pauseStartedMs = now;
        } else {
            long delta = Math.max(0L, now - pauseStartedMs);
            if (roundStartMs > 0L) roundStartMs += delta;
            if (revealedAtMs > 0L) revealedAtMs += delta;
            if (buzzerHoldStartMs > 0L) buzzerHoldStartMs += delta;
            paused = false;
            pauseStartedMs = 0L;
        }
    }

    public static synchronized void revealCurrentRound() {
        if ("lobby".equals(mode) || "finished".equals(mode)) return;
        if ("quiz".equals(mode)) {
            commitQuizReveal();
        } else if ("spy".equals(mode)) {
            if ("reveal".equals(subPhase)) advanceSpyPhase();
            else if ("vote".equals(subPhase)) resolveSpyVote();
        } else if ("five".equals(mode)) {
            resolveFiveRound();
        } else if ("buzzer".equals(mode)) {
            buzzerTvReveal();
        } else if ("charades".equals(mode) && !revealed) {
            revealed = true;
            revealedAtMs = System.currentTimeMillis();
            promptText = "👁️ المشهد كان: «" + secretWord + "»";
            lastActivityMsg = "تم كشف المشهد";
        } else if ("guess".equals(mode) && !revealed) {
            revealGuessTimeout(false);
        }
    }

    public static synchronized void revealOrNextQuiz() {
        if ("quiz".equals(mode)) {
            if (!revealed) commitQuizReveal();
            else nextQuizRound();
        } else if ("spy".equals(mode)) {
            advanceSpyPhase();
        } else if ("five".equals(mode)) {
            if (!revealed) resolveFiveRound();
            else nextFiveRound();
        } else if ("buzzer".equals(mode)) {
            if (!revealed) buzzerTvReveal();
            else nextBuzzerRound();
        } else if ("charades".equals(mode)) {
            if (!revealed) revealCurrentRound();
            else nextCharadesRound();
        } else if ("guess".equals(mode)) {
            if (!revealed) revealGuessTimeout(false);
            else nextGuessRound();
        } else {
            finishNow();
        }
    }

    private static void advanceRevealedRound() {
        switch (mode) {
            case "quiz": nextQuizRound(); break;
            case "spy": nextSpyRound(); break;
            case "five": nextFiveRound(); break;
            case "buzzer": nextBuzzerRound(); break;
            case "charades": nextCharadesRound(); break;
            case "guess": nextGuessRound(); break;
        }
    }

    public static synchronized int timeLeftSec() {
        if (revealed || roundStartMs == 0L) return 0;
        long now;
        if (paused && pauseStartedMs > 0L) {
            now = pauseStartedMs;
        } else if ("buzzer".equals(mode) && !roundWinner.isEmpty() && buzzerHoldStartMs > 0L) {
            now = buzzerHoldStartMs;
        } else {
            now = System.currentTimeMillis();
        }
        long elapsed = Math.max(0L, now - roundStartMs) / 1000L;
        return (int) Math.max(0L, roundDurationSec - elapsed);
    }

    public static synchronized int revealTimeLeftSec() {
        if (!revealed || revealStaySetting <= 0 || revealedAtMs == 0L) return -1;
        long now = paused && pauseStartedMs > 0L ? pauseStartedMs : System.currentTimeMillis();
        long elapsed = Math.max(0L, now - revealedAtMs) / 1000L;
        return (int) Math.max(0L, revealStaySetting - elapsed);
    }

    public static synchronized void tick() {
        if ("lobby".equals(mode) || "finished".equals(mode) || paused) return;
        if (revealed) {
            if (revealStaySetting > 0 && revealedAtMs > 0L && revealTimeLeftSec() <= 0) {
                advanceRevealedRound();
            }
            return;
        }

        int rem = timeLeftSec();
        if ("quiz".equals(mode)) {
            boolean allIn = !scores.isEmpty() && answered.size() >= scores.size();
            if (allIn || (autoReveal && rem <= 0)) {
                commitQuizReveal();
            }
        } else if ("spy".equals(mode)) {
            if ("reveal".equals(subPhase)) {
                if (realPlayerCount() >= 2 && rem <= 0) {
                    advanceSpyPhase();
                }
            } else if ("vote".equals(subPhase)) {
                int rpc = realPlayerCount();
                if (rem <= 0 || (rpc > 0 && spyVotes.size() >= rpc)) {
                    resolveSpyVote();
                }
            }
        } else if ("five".equals(mode)) {
            int rpc = realPlayerCount();
            if (rem <= 0 || (rpc > 0 && fiveSubmissions.size() >= rpc)) {
                resolveFiveRound();
            }
        } else if ("buzzer".equals(mode)) {
            if (roundWinner.isEmpty() && rem <= 0) {
                revealed = true;
                revealedAtMs = System.currentTimeMillis();
                promptText = currentBuzzer.prompt;
                lastActivityMsg = "⏰ انتهى الوقت! الإجابة كانت: «" + buzzerAnswer + "»";
            }
        } else if ("guess".equals(mode)) {
            int dur = Math.max(12, roundDurationSec);
            int elapsedSec = Math.max(0, roundDurationSec - rem);
            int stepZero = Math.min(2, (elapsedSec * 3) / dur);
            if (!revealed) {
                updateGuessPromptText(stepZero);
            }
            if (rem <= 0) {
                revealGuessTimeout(true);
            }
        } else if ("charades".equals(mode) && rem <= 0) {
            revealed = true;
            revealedAtMs = System.currentTimeMillis();
            promptText = "⏰ انتهى الوقت! المشهد كان: «" + secretWord + "»";
            lastActivityMsg = "حظاً أوفر في المشهد القادم!";
        }
    }

    // ==================== PLAYER ACTIONS ====================

    public static synchronized String submitAnswer(String name, int idx) {
        if (!join(name)) return "full";
        if (paused) return "paused";
        String clean = name.trim().replaceAll("\\s+", " ");

        if ("buzzer".equals(mode)) {
            if (revealed || buzzerEliminated.contains(clean) || buzzList.contains(clean)) return "ignored";
            buzzList.add(clean);
            if (roundWinner.isEmpty()) {
                roundWinner = clean;
                buzzerHoldStartMs = System.currentTimeMillis();
            }
            long ms = Math.max(0L, System.currentTimeMillis() - roundStartMs);
            lastActivityMsg = "⚡ ضغط " + roundWinner + " أولاً (" + String.format(Locale.US, "%.1f", ms / 1000.0) + "ث) • في الطابور: " + buzzList.size();
            return "buzzed";
        }

        if (!"quiz".equals(mode) || revealed || answered.containsKey(clean)) return "ignored";
        if (idx < 0 || idx >= currentQ.opts.length) return "ignored";
        answered.put(clean, true);
        boolean ok = (idx == currentQ.ans);
        answeredCorrect.put(clean, ok);
        String out = "wrong";
        if (ok) {
            int bonus = pendingWinner.isEmpty() ? 150 : 100;
            if (pendingWinner.isEmpty()) pendingWinner = clean;
            pendingRoundScores.put(clean, bonus);
            out = "correct";
        }
        if (!scores.isEmpty() && answered.size() >= scores.size()) {
            commitQuizReveal();
        }
        return out;
    }

    public static synchronized String submitSpyVote(String voter, String suspect) {
        if (!"spy".equals(mode) || !"vote".equals(subPhase)) return "ignored";
        if (paused) return "paused";
        String v = voter == null ? "" : voter.trim();
        String s = suspect == null ? "" : suspect.trim();
        if (!scores.containsKey(v) || !scores.containsKey(s) || v.equals(s) || spyVotes.containsKey(v)) return "ignored";
        spyVotes.put(v, s);
        int rpc = Math.max(1, realPlayerCount());
        lastActivityMsg = "🗳️ صوّت " + spyVotes.size() + " من " + rpc;
        if (spyVotes.size() >= rpc) {
            resolveSpyVote();
        }
        return "voted";
    }

    public static synchronized String submitTextGuess(String name, String rawText) {
        if (!join(name)) return "full";
        if (paused) return "paused";
        if (revealed) return "ignored";
        String cleanName = name.trim().replaceAll("\\s+", " ");
        if (!"guess".equals(mode) && !"charades".equals(mode)) return "ignored";
        if ("charades".equals(mode) && cleanName.equals(actorPlayer)) return "ignored";

        String clean = rawText == null ? "" : rawText.trim();
        if (clean.isEmpty()) return "empty";

        boolean matched;
        if ("guess".equals(mode)) {
            matched = matchesRiddle(clean, currentRiddle);
        } else {
            matched = matchesCharades(clean, secretWord);
        }

        if (matched) {
            if ("charades".equals(mode)) {
                awardCharadesWinner(cleanName);
            } else {
                roundWinner = cleanName;
                revealed = true;
                revealedAtMs = System.currentTimeMillis();
                scores.put(cleanName, scores.getOrDefault(cleanName, 0) + 150);
                lastActivityMsg = "🎉 أصابها " + cleanName + " (+150)!";
                promptText = "✅ الإجابة الصحيحة: «" + secretWord + "» — الفائز: " + cleanName;
            }
            return "win";
        }

        String feedItem = cleanName + ": «" + clean + "»";
        guessFeed.add(0, feedItem);
        if (guessFeed.size() > 5) guessFeed.remove(guessFeed.size() - 1);
        lastActivityMsg = "💬 " + feedItem;
        return "miss";
    }

    private static boolean matchesRiddle(String guessRaw, QuestionBank.RiddleItem item) {
        if (matchesNormalizedAnswer(guessRaw, item.word)) return true;
        if (item.aliases != null) {
            for (String alias : item.aliases) {
                if (matchesNormalizedAnswer(guessRaw, alias)) return true;
            }
        }
        return false;
    }

    private static boolean matchesCharades(String guessRaw, String targetRaw) {
        if (matchesNormalizedAnswer(guessRaw, targetRaw)) return true;
        String ng = stripAl(normalizeAr(guessRaw));
        String nt = stripAl(normalizeAr(targetRaw));
        if (ng.length() < 4) return false;
        String[] gTokens = ng.split("\\s+");
        String[] tTokens = nt.split("\\s+");
        int hits = 0;
        for (String gt : gTokens) {
            if (gt.length() < 3) continue;
            for (String tt : tTokens) {
                if (tt.equals(gt) || (tt.length() >= 4 && gt.length() >= 4 && (tt.contains(gt) || gt.contains(tt)))) {
                    hits++;
                    break;
                }
            }
        }
        return hits >= Math.min(2, Math.max(1, tTokens.length));
    }

    private static boolean matchesNormalizedAnswer(String guessRaw, String ansRaw) {
        String ng = normalizeAr(guessRaw).replaceAll("[^\\p{L}0-9\\s]", "").trim();
        String na = normalizeAr(ansRaw).replaceAll("[^\\p{L}0-9\\s]", "").trim();
        if (ng.isEmpty() || na.isEmpty()) return false;
        String sg = stripAl(ng);
        String sa = stripAl(na);
        if (ng.equals(na) || (!sg.isEmpty() && sg.equals(sa))) return true;
        if (sg.length() >= 3 && sa.length() >= 3) {
            if (sa.contains(sg) && sg.length() * 10 >= sa.length() * 6) return true;
            if (sg.contains(sa) && sa.length() >= 3) return true;
        }
        return false;
    }

    private static String stripAl(String s) {
        String[] parts = s.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            String w = p.startsWith("ال") && p.length() > 3 ? p.substring(2) : p;
            if (sb.length() > 0) sb.append(' ');
            sb.append(w);
        }
        return sb.toString();
    }

    public static synchronized void finishNow() {
        mode = "finished";
        subPhase = "result";
        revealed = true;
        paused = false;
        revealedAtMs = 0L;
        lastActivityMsg = "🏆 انتهت المنافسة — الترتيب النهائي للأبطال!";
    }

    public static synchronized List<String> realPlayers() {
        List<String> list = new ArrayList<>();
        for (String k : scores.keySet()) {
            if (!TV_SOLO_PLAYER.equals(k)) list.add(k);
        }
        return list;
    }

    public static synchronized List<Map.Entry<String, Integer>> sortedLeaderboard() {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(scores.entrySet());
        Collections.sort(list, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return list;
    }

    private static String normalizeAr(String in) {
        if (in == null) return "";
        return in.trim()
                .replaceAll("[\\u064B-\\u065F\\u0640]", "")
                .replace('أ', 'ا')
                .replace('إ', 'ا')
                .replace('آ', 'ا')
                .replace('ى', 'ي')
                .replace('ة', 'ه')
                .replace('ؤ', 'و')
                .replace('ئ', 'ي')
                .toLowerCase(Locale.US);
    }
}
