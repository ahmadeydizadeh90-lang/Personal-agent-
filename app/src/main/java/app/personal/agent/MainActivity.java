package app.personal.agent;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout messages;
    private EditText input;
    private ScrollView scroll;
    private TextToSpeech tts;
    private boolean ttsReady=false;
    private static final String API = "https://text.pollinations.ai/openai";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(13,15,20));
        getWindow().setNavigationBarColor(Color.rgb(13,15,20));
        tts = new TextToSpeech(this, status -> {
            if(status==TextToSpeech.SUCCESS) {
                int result=tts.setLanguage(new Locale("fa","IR"));
                ttsReady=result!=TextToSpeech.LANG_MISSING_DATA && result!=TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
        buildUi();
        addMessage("سلام! من Personal agent هستم. می‌تونی با من گفتگو کنی، با صدا فرمان بدی یا ازم بخوای برنامه‌ای رو باز کنم.", false);
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }
    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.rgb(13,15,20));
        setContentView(root);
        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL); top.setPadding(dp(18),dp(14),dp(18),dp(14));
        TextView mark = text("●", 22, Color.rgb(235,55,65)); mark.setPadding(0,0,dp(10),0);
        top.addView(mark); TextView title = text("Personal agent",20,Color.WHITE); title.setTypeface(null,Typeface.BOLD); top.addView(title);
        root.addView(top);
        View line = new View(this); line.setBackgroundColor(Color.rgb(43,46,54)); root.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
        scroll = new ScrollView(this); messages = new LinearLayout(this); messages.setOrientation(1); messages.setPadding(dp(14),dp(18),dp(14),dp(18));
        scroll.addView(messages); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bar = new LinearLayout(this); bar.setPadding(dp(10),dp(8),dp(10),dp(10)); bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(Color.rgb(20,22,28));
        input = new EditText(this); input.setTextColor(Color.WHITE); input.setHintTextColor(Color.GRAY); input.setHint("پیام خود را بنویسید...");
        input.setTextSize(15); input.setSingleLine(false); input.setMaxLines(4); input.setPadding(dp(14),dp(10),dp(14),dp(10)); input.setBackground(bg(Color.rgb(34,37,45),22));
        bar.addView(input,new LinearLayout.LayoutParams(0,-2,1));
        Button voice = new Button(this); voice.setText("🎙"); voice.setTextColor(Color.WHITE); voice.setBackground(bg(Color.rgb(48,50,59),24)); bar.addView(voice,new LinearLayout.LayoutParams(dp(52),dp(48)));
        voice.setOnClickListener(v -> listen());
        Button send = new Button(this); send.setText("➤"); send.setTextColor(Color.WHITE); send.setBackground(bg(Color.rgb(190,35,48),24)); bar.addView(send,new LinearLayout.LayoutParams(dp(52),dp(48)));
        send.setOnClickListener(v -> sendMessage());
        root.addView(bar);
    }

    private void addMessage(String value, boolean user) {
        TextView bubble = text(value,15,Color.WHITE); bubble.setPadding(dp(14),dp(11),dp(14),dp(11));
        bubble.setBackground(bg(user ? Color.rgb(105,30,39) : Color.rgb(31,34,42),18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2,-2); lp.setMargins(0,0,0,dp(12));
        if(user) lp.gravity=Gravity.RIGHT; else lp.gravity=Gravity.LEFT;
        lp.width = (int)(getResources().getDisplayMetrics().widthPixels * .82f);
        messages.addView(bubble,lp); scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    private void sendMessage() {
        String q=input.getText().toString().trim(); if(q.isEmpty()) return;
        input.setText(""); ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);
        addMessage(q,true);
        if(handleLocalCommand(q)) return;
        TextView wait = text("در حال فکر کردن…",13,Color.LTGRAY); messages.addView(wait);
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
        new Thread(() -> {
            String answer;
            try { answer = askOnline(q); } catch(Exception e) { answer = "اتصال به سرویس هوش مصنوعی برقرار نشد. اینترنت یا محدودیت سرویس را بررسی کن.\nجزئیات: " + e.getMessage(); }
            final String result=answer;
            runOnUiThread(() -> { messages.removeView(wait); addMessage(result,false); speak(result); });
        }).start();
    }

    private void speak(String value) {
        if(ttsReady && tts!=null) tts.speak(value,TextToSpeech.QUEUE_FLUSH,null,"personal-agent-answer");
    }

    private boolean handleLocalCommand(String q) {
        String s=q.toLowerCase(Locale.ROOT);
        if(s.contains("اسکرول") || s.contains("پایین برو") || s.contains("برو پایین")) {
            AgentAccessibilityService a=AgentAccessibilityService.getInstance();
            if(a!=null) { boolean ok=a.scroll(true); addMessage(ok?"فرمان پیمایش ارسال شد.":"عنصر قابل پیمایش پیدا نشد.",false); }
            else addMessage("برای کنترل پیمایش، سرویس دسترس‌پذیری را از تنظیمات اندروید و با انتخاب خودت فعال کن.",false);
            return true;
        }
        if(s.contains("برگرد عقب") || s.equals("عقب")) {
            AgentAccessibilityService a=AgentAccessibilityService.getInstance();
            if(a!=null) { a.goBack(); addMessage("فرمان بازگشت ارسال شد.",false); }
            else addMessage("برای این کار ابتدا سرویس دسترس‌پذیری را فعال کن.",false);
            return true;
        }
        if(s.startsWith("جستجو کن ") || s.startsWith("سرچ کن ")) {
            String term=q.substring(q.indexOf(' ')+1).trim();
            try { Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com/search?q="+java.net.URLEncoder.encode(term,"UTF-8"))); startActivity(i); addMessage("جستجو در مرورگر باز شد.",false); }
            catch(Exception e) { addMessage("باز کردن مرورگر ممکن نشد.",false); }
            return true;
        }
        if(s.startsWith("باز کن ") || s.startsWith("برنامه ")) {
            String name=q.substring(q.indexOf(' ')+1).trim();
            PackageManager pm=getPackageManager();
            for(android.content.pm.ApplicationInfo ai:pm.getInstalledApplications(0)) {
                String label=pm.getApplicationLabel(ai).toString();
                if(label.toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT))) {
                    Intent launch=pm.getLaunchIntentForPackage(ai.packageName);
                    if(launch!=null) { startActivity(launch); addMessage("برنامه «"+label+"» باز شد.",false); return true; }
                }
            }
            addMessage("برنامه‌ای با این نام پیدا نکردم.",false); return true;
        }
        return false;
    }

    private String askOnline(String prompt) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(API).openConnection();
        c.setRequestMethod("POST"); c.setConnectTimeout(20000); c.setReadTimeout(60000); c.setDoOutput(true);
        c.setRequestProperty("Content-Type","application/json; charset=utf-8");
        JSONObject body=new JSONObject(); body.put("model","openai"); JSONArray msgs=new JSONArray();
        JSONObject system=new JSONObject(); system.put("role","system"); system.put("content","تو دستیار هوشمند Personal agent هستی. فارسی طبیعی و دقیق پاسخ بده. ادعا نکن که کاری روی گوشی انجام دادی مگر برنامه واقعاً نتیجه را گزارش کرده باشد. برای فرمان‌هایی که ابزار محلی ندارند، راهنمایی کن و محدودیت را شفاف بگو.");
        JSONObject user=new JSONObject(); user.put("role","user"); user.put("content",prompt); msgs.put(system); msgs.put(user); body.put("messages",msgs);
        try(OutputStream os=c.getOutputStream()) { os.write(body.toString().getBytes("UTF-8")); }
        int code=c.getResponseCode(); InputStream is=code>=200&&code<300?c.getInputStream():c.getErrorStream();
        ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] buf=new byte[4096]; int n; while((n=is.read(buf))!=-1) out.write(buf,0,n);
        String raw=new String(out.toByteArray(),"UTF-8"); c.disconnect();
        if(code<200||code>=300) throw new Exception("HTTP "+code+" "+raw);
        JSONObject json=new JSONObject(raw); return json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
    }

    private void listen() {
        try {
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"fa-IR"); i.putExtra(RecognizerIntent.EXTRA_PROMPT,"فرمانت را بگو");
            startActivityForResult(i,41);
        } catch(Exception e) { addMessage("تشخیص گفتار روی این دستگاه در دسترس نیست.",false); }
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==41&&resultCode==RESULT_OK&&data!=null) {
            ArrayList<String> r=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if(r!=null&&!r.isEmpty()) { input.setText(r.get(0)); sendMessage(); }
        }
    }
    @Override protected void onDestroy() {
        if(tts!=null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}