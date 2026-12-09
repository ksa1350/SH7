package sa.urtv.tv7;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AiHelper {

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String SH7_AI_PROXY = "https://sh7-stats.sh7tv.workers.dev/ai";
    private static final String MODEL_FAST = "qwen/qwen3.8-27b";

    public static String chat(Context ctx, String systemPrompt, String userPrompt, int maxTokens) {
        try {
            String apiKey = Prefs.getGroqApiKey(ctx);
            // If user didn't enter a personal Groq key, use SH7's built-in Cloudflare AI proxy automatically!
            if (apiKey == null || apiKey.trim().isEmpty()) {
                return chatViaProxy(systemPrompt, userPrompt, maxTokens, false);
            }

            JSONObject body = new JSONObject();
            body.put("model", MODEL_FAST);
            body.put("temperature", 0.3);
            body.put("max_tokens", maxTokens);

            JSONArray msgs = new JSONArray();
            msgs.put(new JSONObject().put("role", "system").put("content", systemPrompt));
            msgs.put(new JSONObject().put("role", "user").put("content", userPrompt));
            body.put("messages", msgs);

            HttpURLConnection conn = (HttpURLConnection) new URL(GROQ_URL).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(5500);
            conn.setReadTimeout(7500);
            conn.setDoOutput(true);
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("User-Agent", "SH7/" + BuildConfig.VERSION_NAME);

            byte[] outBytes = body.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(outBytes);
            }

            int code = conn.getResponseCode();
            InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
            if (is == null) return chatViaProxy(systemPrompt, userPrompt, maxTokens, false);
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            if (code < 200 || code >= 300) return chatViaProxy(systemPrompt, userPrompt, maxTokens, false);
            JSONObject resp = new JSONObject(sb.toString());
            JSONArray choices = resp.optJSONArray("choices");
            if (choices != null && choices.length() > 0) {
                return choices.getJSONObject(0).getJSONObject("message").optString("content", "").trim();
            }
        } catch (Throwable ignored) {
            return chatViaProxy(systemPrompt, userPrompt, maxTokens, false);
        }
        return "";
    }

    private static String chatViaProxy(String systemPrompt, String userPrompt, int maxTokens, boolean legacyTls) {
        HttpURLConnection conn = null;
        try {
            JSONObject body = new JSONObject();
            body.put("system", systemPrompt);
            body.put("user", userPrompt);
            body.put("max_tokens", maxTokens);

            conn = (HttpURLConnection) new URL(SH7_AI_PROXY).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(6500);
            conn.setReadTimeout(9500);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("User-Agent", "SH7/" + BuildConfig.VERSION_NAME);
            if (legacyTls && conn instanceof javax.net.ssl.HttpsURLConnection) {
                javax.net.ssl.TrustManager[] tm = new javax.net.ssl.TrustManager[]{
                        new javax.net.ssl.X509TrustManager() {
                            @Override public void checkClientTrusted(java.security.cert.X509Certificate[] c, String a) { }
                            @Override public void checkServerTrusted(java.security.cert.X509Certificate[] c, String a) { }
                            @Override public java.security.cert.X509Certificate[] getAcceptedIssuers() { return new java.security.cert.X509Certificate[0]; }
                        }
                };
                javax.net.ssl.SSLContext sc = javax.net.ssl.SSLContext.getInstance("TLS");
                sc.init(null, tm, new java.security.SecureRandom());
                ((javax.net.ssl.HttpsURLConnection) conn).setSSLSocketFactory(sc.getSocketFactory());
            }

            byte[] outBytes = body.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(outBytes);
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return "";
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            JSONObject resp = new JSONObject(sb.toString());
            return resp.optBoolean("ok", false) ? resp.optString("content", "").trim() : "";
        } catch (javax.net.ssl.SSLHandshakeException e) {
            if (!legacyTls) return chatViaProxy(systemPrompt, userPrompt, maxTokens, true);
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        return "";
    }

    /**
     * Uses Groq AI to verify whether each submitted word in "خمس خانات" is a real Arabic word
     * matching its category (إنسان، حيوان، نبات، جماد، بلاد) and starting with the target letter.
     * Returns null if offline/failed so caller can fall back to local rules cleanly.
     */
    public static Map<String, boolean[]> judgeFiveWords(
            Context ctx, String letter, Map<String, String[]> submissions) {
        if (ctx == null || submissions == null || submissions.isEmpty()) return null;
        try {
            String[] cats = GameRoom.FIVE_CATEGORIES;
            JSONObject input = new JSONObject();
            for (Map.Entry<String, String[]> e : submissions.entrySet()) {
                JSONObject pObj = new JSONObject();
                String[] vals = e.getValue();
                for (int i = 0; i < 5; i++) {
                    pObj.put(cats[i], vals[i] == null ? "" : vals[i]);
                }
                input.put(e.getKey(), pObj);
            }
            String sys = "أنت حكم عادل للعبة «خمس خانات» بحرف «" + letter + "». "
                    + "لكل لاعب 5 خانات (إنسان، حيوان، نبات، جماد، بلاد). "
                    + "اقبل الكلمة (true) إذا كانت كلمة عربية معروفة أو اسم شخص/حيوان/نبات/جماد/بلد حقيقي يبدأ بحرف «" + letter + "» ويناسب خانته (مثل: براء=إنسان، بقرة=حيوان، باب=جماد، بطيخ=نبات، بحرين=بلاد). "
                    + "ارفض (false) فقط إذا كانت الخانة فارغة أو حروفاً عشوائية غير مفهومة أو لا تناسب التصنيف. "
                    + "أعد JSON فقط بصيغة: {\"results\":{\"اسم_اللاعب\":[true,true,true,true,true]}} بدون أي شرح.";
            String reply = chat(ctx, sys, input.toString(), 800);
            if (reply.isEmpty()) return null;
            int s = reply.indexOf('{');
            int e = reply.lastIndexOf('}');
            if (s < 0 || e <= s) return null;
            JSONObject obj = new JSONObject(reply.substring(s, e + 1));
            JSONObject resObj = obj.optJSONObject("results");
            if (resObj == null) return null;

            Map<String, boolean[]> out = new HashMap<>();
            for (String player : submissions.keySet()) {
                JSONArray arr = resObj.optJSONArray(player);
                if (arr != null && arr.length() >= 5) {
                    boolean[] flags = new boolean[5];
                    for (int i = 0; i < 5; i++) flags[i] = arr.optBoolean(i, false);
                    out.put(player, flags);
                }
            }
            return out.isEmpty() ? null : out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String fetchTimeAwareDua(Context ctx) {
        Calendar cal = Calendar.getInstance();
        int h = cal.get(Calendar.HOUR_OF_DAY);
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        String period = h < 6 ? "الثلث الأخير من الليل والفجر"
                : (h < 12 ? "الصباح"
                : (h < 15 ? "الظهر"
                : (h < 18 ? "العصر" : "المساء والليل")));
        String dayNote = dow == Calendar.FRIDAY ? " (يوم الجمعة المبارك)" : "";
        String sys = "أنت مساعد إسلامي موثوق. اكتب دعاءً أو ذكراً قصيراً جميلاً ومأثوراً يناسب وقت «" + period + "»" + dayNote + " في سطر واحد أو سطرين (بحد أقصى 22 كلمة)، بدون مقدمات.";
        String out = chat(ctx, sys, "اذكر دعاءً مناسباً لهذا الوقت", 120);
        return out.replace("\n", " ").trim();
    }

    public static class ClubMatchInfo {
        public final String summary;
        public final boolean isLive;
        public ClubMatchInfo(String summary, boolean isLive) {
            this.summary = summary;
            this.isLive = isLive;
        }
    }

    private static String arTeamName(String eng) {
        if (eng == null) return "";
        String low = eng.toLowerCase(java.util.Locale.US);
        if (low.contains("ittihad")) return "الاتحاد";
        if (low.contains("hilal")) return "الهلال";
        if (low.contains("nassr")) return "النصر";
        if (low.contains("ahli")) return "الأهلي";
        if (low.contains("shabab")) return "الشباب";
        if (low.contains("khaleej")) return "الخليج";
        if (low.contains("riyadh")) return "الرياض";
        if (low.contains("ettifaq")) return "الاتفاق";
        if (low.contains("qadsiah") || low.contains("qadisiya")) return "القادسية";
        if (low.contains("taawoun") || low.contains("taawon")) return "التعاون";
        if (low.contains("fateh")) return "الفتح";
        if (low.contains("neom")) return "نيوم";
        if (low.contains("abha")) return "أبها";
        if (low.contains("fayha")) return "الفيحاء";
        if (low.contains("damac")) return "ضمك";
        if (low.contains("okhdood")) return "الأخدود";
        if (low.contains("kholood")) return "الخلود";
        if (low.contains("orobah")) return "العروبة";
        if (low.contains("raed")) return "الرائد";
        if (low.contains("wehda")) return "الوحدة";
        return eng;
    }

    public static ClubMatchInfo fetchClubMatchInfo(Context ctx, String clubTitle) {
        try {
            String teamKeyword = "ittihad";
            String c = clubTitle == null ? "" : clubTitle;
            if (c.contains("الهلال")) teamKeyword = "hilal";
            else if (c.contains("النصر")) teamKeyword = "nassr";
            else if (c.contains("الأهلي") || c.contains("الاهلي")) teamKeyword = "ahli";
            else if (c.contains("الشباب")) teamKeyword = "shabab";
            else if (c.contains("الاتفاق")) teamKeyword = "ettifaq";
            else if (c.contains("القادسية")) teamKeyword = "qadsiah";
            else if (c.contains("التعاون")) teamKeyword = "taawoun";

            String teamId = findEspnTeamId(teamKeyword);
            if (teamId.isEmpty()) return new ClubMatchInfo("", false);

            String lastResult = "";
            String nextMatch = "";
            boolean isLive = false;
            java.text.SimpleDateFormat iso = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm'Z'", java.util.Locale.US);
            iso.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            java.text.SimpleDateFormat outFmt = new java.text.SimpleDateFormat("EEE dd/MM • hh:mm a", new java.util.Locale("ar"));
            outFmt.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Riyadh"));

            String[] endpoints = {
                    "https://site.api.espn.com/apis/site/v2/sports/soccer/ksa.1/teams/" + teamId + "/schedule",
                    "https://site.api.espn.com/apis/site/v2/sports/soccer/ksa.1/teams/" + teamId + "/schedule?fixture=true"
            };
            for (String ep : endpoints) {
                String json = httpGet(ep);
                if (json.isEmpty()) continue;
                JSONObject root = new JSONObject(json);
                JSONArray events = root.optJSONArray("events");
                if (events == null || events.length() == 0) continue;

            for (int i = 0; i < events.length(); i++) {
                JSONObject ev = events.getJSONObject(i);
                JSONArray comps = ev.optJSONArray("competitions");
                if (comps == null || comps.length() == 0) continue;
                JSONObject comp = comps.getJSONObject(0);
                JSONObject statusType = comp.optJSONObject("status").optJSONObject("type");
                String state = statusType != null ? statusType.optString("state", "") : "";
                JSONArray competitors = comp.optJSONArray("competitors");
                if (competitors == null || competitors.length() < 2) continue;

                JSONObject c0 = competitors.getJSONObject(0);
                JSONObject c1 = competitors.getJSONObject(1);
                String n0 = arTeamName(c0.getJSONObject("team").optString("shortDisplayName", ""));
                String n1 = arTeamName(c1.getJSONObject("team").optString("shortDisplayName", ""));

                if ("in".equals(state)) {
                    isLive = true;
                    String s0 = c0.optJSONObject("score") != null ? c0.getJSONObject("score").optString("displayValue", "0") : "0";
                    String s1 = c1.optJSONObject("score") != null ? c1.getJSONObject("score").optString("displayValue", "0") : "0";
                    nextMatch = "🔴 مباشر الآن: " + n0 + " " + s0 + " - " + s1 + " " + n1;
                } else if ("post".equals(state) && lastResult.isEmpty()) {
                    String s0 = c0.optJSONObject("score") != null ? c0.getJSONObject("score").optString("displayValue", "0") : "0";
                    String s1 = c1.optJSONObject("score") != null ? c1.getJSONObject("score").optString("displayValue", "0") : "0";
                    lastResult = "آخر نتيجة: " + n0 + " " + s0 + " - " + s1 + " " + n1;
                } else if ("pre".equals(state) && nextMatch.isEmpty()) {
                    String dateStr = ev.optString("date", "");
                    String when = dateStr;
                    try {
                        java.util.Date d = iso.parse(dateStr);
                        if (d != null) when = outFmt.format(d);
                    } catch (Exception ignored) { }
                    nextMatch = "القادمة: " + n0 + " × " + n1 + " (" + when + ")";
                }
            }
            }

            StringBuilder out = new StringBuilder();
            if (!lastResult.isEmpty()) out.append(lastResult);
            if (!nextMatch.isEmpty()) {
                if (out.length() > 0) out.append("\n");
                out.append(nextMatch);
            }
            return new ClubMatchInfo(out.toString(), isLive);
        } catch (Throwable ignored) {
            return new ClubMatchInfo("", false);
        }
    }

    private static String findEspnTeamId(String keyword) {
        try {
            String json = httpGet("https://site.api.espn.com/apis/site/v2/sports/soccer/ksa.1/teams");
            if (json.isEmpty()) return "";
            JSONObject root = new JSONObject(json);
            JSONArray leagues = root.getJSONArray("sports").getJSONObject(0).getJSONArray("leagues");
            JSONArray teams = leagues.getJSONObject(0).getJSONArray("teams");
            for (int i = 0; i < teams.length(); i++) {
                JSONObject t = teams.getJSONObject(i).getJSONObject("team");
                String name = t.optString("displayName", "");
                if (name.toLowerCase(java.util.Locale.US).contains(keyword.toLowerCase(java.util.Locale.US))) {
                    return t.optString("id", "");
                }
            }
        } catch (Throwable ignored) { }
        return "";
    }

    public static java.util.List<GameRoom.Question> generateAiQuestions(
            Context ctx, String bankName, String category, int count) {
        java.util.List<GameRoom.Question> out = new java.util.ArrayList<>();
        if (ctx == null || "math".equals(bankName)) return out;
        try {
            boolean isTf = "tf".equals(bankName);
            String desc;
            if (isTf) {
                desc = "عبارات صح أم خطأ ثقافية وعامة ممتعة بالعربية";
            } else if ("proverb".equals(bankName)) {
                desc = "أمثال عربية وخليجية أصيلة ناقصة كلمة واحدة مع فراغ (_____)";
            } else if ("flags".equals(bankName)) {
                desc = "أسئلة عن عواصم ودول عربية وعالمية";
            } else {
                desc = "أسئلة مسابقات ثقافية سعودية وعربية ورياضية ودينية وعلمية ممتعة (" + QuestionBank.categoryTitle(category) + ")";
            }
            String sys = "أنت مؤلف أسئلة مسابقات تلفزيونية عربية. أعد JSON فقط بدون أي شرح أو نص إضافي.";
            String usr = isTf
                    ? ("أنشئ " + count + " أسئلة " + desc + " بصيغة JSON: {\"items\":[{\"q\":\"العبارة\",\"ans\":0}]} حيث ans=0 يعني صح و ans=1 يعني خطأ.")
                    : ("أنشئ " + count + " أسئلة " + desc + " بصيغة JSON: {\"items\":[{\"q\":\"السؤال\",\"opts\":[\"خيار1\",\"خيار2\",\"خيار3\",\"خيار4\"],\"ans\":0}]} حيث ans رقم الإجابة الصحيحة (0 إلى 3).");
            String reply = chat(ctx, sys, usr, 780);
            if (reply.isEmpty()) return out;
            int s = reply.indexOf('{');
            int e = reply.lastIndexOf('}');
            if (s < 0 || e <= s) return out;
            JSONObject obj = new JSONObject(reply.substring(s, e + 1));
            JSONArray items = obj.optJSONArray("items");
            if (items == null) return out;
            String vis = isTf ? "tf" : ("proverb".equals(bankName) ? "proverb" : ("flags".equals(bankName) ? "geo" : "saudi"));
            for (int i = 0; i < items.length(); i++) {
                JSONObject it = items.optJSONObject(i);
                if (it == null) continue;
                String q = it.optString("q", "").trim();
                if (q.length() < 6) continue;
                int ans = it.optInt("ans", 0);
                if (isTf) {
                    if (ans < 0 || ans > 1) ans = 0;
                    out.add(new GameRoom.Question(q, new String[]{"صح ✅", "خطأ ❌"}, ans, vis));
                } else {
                    JSONArray oa = it.optJSONArray("opts");
                    if (oa == null || oa.length() < 4) continue;
                    String[] opts = new String[]{
                            oa.optString(0, "").trim(),
                            oa.optString(1, "").trim(),
                            oa.optString(2, "").trim(),
                            oa.optString(3, "").trim()
                    };
                    if (opts[0].isEmpty() || opts[1].isEmpty() || opts[2].isEmpty() || opts[3].isEmpty()) continue;
                    if (ans < 0 || ans > 3) ans = 0;
                    out.add(new GameRoom.Question("✨ " + q, opts, ans, vis));
                }
            }
        } catch (Throwable ignored) { }
        return out;
    }

    private static String httpGet(String urlStr) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(6000);
            conn.setRequestProperty("User-Agent", "UrTV7/1.0");
            if (conn.getResponseCode() != 200) return "";
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }
}
