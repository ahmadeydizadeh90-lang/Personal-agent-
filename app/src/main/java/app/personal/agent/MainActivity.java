package app.personal.agent;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.provider.Settings;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
 private LinearLayout messages,root; private EditText input; private ScrollView scroll;
 private TextToSpeech tts; private boolean ttsReady=false,speakEnabled=true,busy=false;
 private final ArrayList<JSONObject> history=new ArrayList<>();
 private android.content.SharedPreferences prefs;
 private static final String API="https://text.pollinations.ai/openai";
 private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density);}
 private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
 private TextView label(String s,int z,int c){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);return t;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Color.rgb(13,15,20));getWindow().setNavigationBarColor(Color.rgb(13,15,20));prefs=getSharedPreferences("personal_agent",0);speakEnabled=prefs.getBoolean("speak",true);
  tts=new TextToSpeech(this,x->{if(x==TextToSpeech.SUCCESS){int v=tts.setLanguage(new Locale("fa","IR"));ttsReady=v!=TextToSpeech.LANG_MISSING_DATA&&v!=TextToSpeech.LANG_NOT_SUPPORTED;}});
  build();loadHistory();if(history.isEmpty())addMessage("سلام! من Personal agent هستم. می‌تونم گفتگو کنم، برنامه باز کنم، وب رو جستجو کنم و با اجازهٔ تو بعضی کارهای گوشی رو انجام بدم.",false,false);
 }
 private void build(){
  root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(Color.rgb(13,15,20));setContentView(root);
  LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setPadding(dp(16),dp(12),dp(12),dp(12));
  TextView dot=label("●",22,0xffed394b);top.addView(dot);TextView title=label("  Personal agent",19,Color.WHITE);title.setTypeface(null,Typeface.BOLD);top.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  Button menu=button("⋮",0xff252832);top.addView(menu,new LinearLayout.LayoutParams(dp(46),dp(42)));menu.setOnClickListener(v->showMenu());root.addView(top);
  View divider=new View(this);divider.setBackgroundColor(0xff30333c);root.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));
  scroll=new ScrollView(this);messages=new LinearLayout(this);messages.setOrientation(1);messages.setPadding(dp(14),dp(16),dp(14),dp(12));scroll.addView(messages);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout tools=new LinearLayout(this);tools.setPadding(dp(10),dp(3),dp(10),dp(3));tools.setGravity(Gravity.CENTER_VERTICAL);
  String[] hints={"باز کن تلگرام","جستجو کن اخبار امروز","اسکرول پایین"};
  for(String h:hints){TextView chip=label(h,11,0xffd5d6dc);chip.setPadding(dp(9),dp(7),dp(9),dp(7));chip.setBackground(shape(0xff252832,16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.setMargins(0,0,dp(6),0);tools.addView(chip,p);chip.setOnClickListener(v->{input.setText(h);send();});}
  root.addView(tools);
  LinearLayout bar=new LinearLayout(this);bar.setPadding(dp(9),dp(7),dp(9),dp(10));bar.setGravity(Gravity.CENTER_VERTICAL);bar.setBackgroundColor(0xff14161c);
  input=new EditText(this);input.setTextColor(Color.WHITE);input.setHintTextColor(0xff92949c);input.setHint("پیامت رو بنویس...");input.setTextSize(15);input.setMaxLines(4);input.setPadding(dp(13),dp(9),dp(13),dp(9));input.setBackground(shape(0xff252832,20));bar.addView(input,new LinearLayout.LayoutParams(0,-2,1));
  Button mic=button("🎙",0xff30333c);bar.addView(mic,new LinearLayout.LayoutParams(dp(48),dp(46)));mic.setOnClickListener(v->listen());
  Button go=button("➤",0xffb92336);LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(dp(48),dp(46));gp.setMargins(dp(5),0,0,0);bar.addView(go,gp);go.setOnClickListener(v->send());root.addView(bar);
 }
 private Button button(String s,int c){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setTextSize(15);b.setPadding(0,0,0,0);b.setBackground(shape(c,22));return b;}
 private void addMessage(String s,boolean user,boolean save){
  TextView t=label(s,15,Color.WHITE);t.setPadding(dp(13),dp(10),dp(13),dp(10));t.setTextIsSelectable(true);t.setBackground(shape(user?0xff702632:0xff252832,17));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams((int)(getResources().getDisplayMetrics().widthPixels*.83f),-2);p.gravity=user?Gravity.RIGHT:Gravity.LEFT;p.setMargins(0,0,0,dp(10));messages.addView(t,p);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
  if(save){try{JSONObject o=new JSONObject();o.put("role",user?"user":"assistant");o.put("content",s);history.add(o);if(history.size()>40)history.remove(0);persist();}catch(Exception ignored){}}
 }
 private void persist(){JSONArray a=new JSONArray();for(JSONObject o:history)a.put(o);prefs.edit().putString("history",a.toString()).apply();}
 private void loadHistory(){try{JSONArray a=new JSONArray(prefs.getString("history","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);String s=o.optString("content");boolean u=o.optString("role").equals("user");history.add(o);addMessage(s,u,false);}}catch(Exception ignored){}}
 private void send(){if(busy)return;String q=input.getText().toString().trim();if(q.isEmpty())return;input.setText("");((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);addMessage(q,true,true);if(local(q))return;busy=true;TextView wait=label("در حال فکر کردن…",13,0xffb8bac2);messages.addView(wait);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
  new Thread(()->{String ans;try{ans=ask(q);}catch(Exception e){ans="ارتباط با سرویس هوش مصنوعی برقرار نشد. ممکن است سرویس عمومی موقتاً محدود یا قطع باشد. "+e.getMessage();}String result=ans;runOnUiThread(()->{busy=false;messages.removeView(wait);addMessage(result,false,true);if(speakEnabled&&ttsReady)tts.speak(result,TextToSpeech.QUEUE_FLUSH,null,"answer");});}).start();
 }
 private boolean local(String q){String s=q.trim();String l=s.toLowerCase(Locale.ROOT);
  if(l.equals("پاک کردن گفتگو")||l.equals("حذف تاریخچه")){history.clear();persist();messages.removeAllViews();addMessage("گفتگو پاک شد.",false,false);return true;}
  if(l.contains("فعال سازی دسترس پذیری")||l.contains("فعال‌سازی دسترس‌پذیری")||l.equals("تنظیمات کنترل گوشی")){startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));addMessage("در تنظیمات، Personal agent را در بخش Accessibility فعال کن. این مجوز فقط با انتخاب خودت فعال می‌شود.",false,false);return true;}
  if(l.startsWith("باز کن ")||l.startsWith("برنامه ")){String name=s.substring(s.indexOf(' ')+1).trim();for(ApplicationInfo ai:getPackageManager().getInstalledApplications(0)){String n=getPackageManager().getApplicationLabel(ai).toString();if(n.toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT))){Intent i=getPackageManager().getLaunchIntentForPackage(ai.packageName);if(i!=null){startActivity(i);addMessage("برنامهٔ "+n+" باز شد.",false,false);return true;}}}addMessage("برنامه‌ای با این نام پیدا نکردم.",false,false);return true;}
  if(l.startsWith("جستجو کن ")||l.startsWith("سرچ کن ")){String term=s.substring(s.indexOf(' ')+1);try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com/search?q="+URLEncoder.encode(term,"UTF-8"))));addMessage("نتایج جستجو در مرورگر باز شد.",false,false);}catch(Exception e){addMessage("مرورگر در دسترس نیست.",false,false);}return true;}
  AgentAccessibilityService a=AgentAccessibilityService.getInstance();
  if(l.contains("اسکرول")||l.contains("پایین برو")||l.contains("برو پایین")){addMessage(a!=null&&a.scroll(true)?"پیمایش انجام شد.":"سرویس دسترس‌پذیری را فعال کن یا صفحه قابل پیمایش نیست.",false,false);return true;}
  if(l.contains("بالا برو")||l.contains("اسکرول بالا")){addMessage(a!=null&&a.scroll(false)?"پیمایش انجام شد.":"سرویس دسترس‌پذیری را فعال کن یا صفحه قابل پیمایش نیست.",false,false);return true;}
  if(l.equals("عقب")||l.contains("برگرد عقب")){addMessage(a!=null&&a.goBack()?"بازگشت انجام شد.":"سرویس دسترس‌پذیری فعال نیست.",false,false);return true;}
  if(l.equals("صفحه اصلی")||l.equals("هوم")){addMessage(a!=null&&a.home()?"به صفحه اصلی برگشتی.":"سرویس دسترس‌پذیری فعال نیست.",false,false);return true;}
  if(l.contains("اعلان‌ها را باز کن")||l.contains("نوار اعلان")){addMessage(a!=null&&a.notifications()?"نوار اعلان باز شد.":"سرویس دسترس‌پذیری فعال نیست.",false,false);return true;}
  if(l.startsWith("روی ")&&l.endsWith(" بزن")){String target=s.substring(4,s.length()-4).trim();addMessage(a!=null&&a.clickText(target)?"روی "+target+" کلیک شد.":"مورد پیدا نشد یا سرویس دسترس‌پذیری فعال نیست.",false,false);return true;}
  if(l.startsWith("بنویس ")){String value=s.substring(7);addMessage(a!=null&&a.typeText(value)?"متن وارد شد.":"فیلد متنی فعال نیست یا سرویس دسترس‌پذیری فعال نیست.",false,false);return true;}
  if(l.equals("راهنمای فرمان‌ها")){addMessage("فرمان‌های مستقیم:\nباز کن [نام برنامه]\nجستجو کن [عبارت]\nاسکرول پایین / اسکرول بالا\nعقب / صفحه اصلی / نوار اعلان\nروی [متن دکمه] بزن\nبنویس [متن]\nتنظیمات کنترل گوشی\nپاک کردن گفتگو",false,false);return true;}
  return false;
 }
 private String ask(String q)throws Exception{
  JSONArray m=new JSONArray();
  JSONObject sys=new JSONObject();sys.put("role","system");sys.put("content","تو Personal agent هستی، یک دستیار فارسی دقیق و کاربردی. طبیعی و مفصل اما بدون حاشیه جواب بده. ابزارهای محلی این برنامه فقط فرمان‌های مستقیم بازکردن اپ، جستجوی مرورگر، اسکرول، عقب، خانه، اعلان، کلیک روی متن و تایپ را پشتیبانی می‌کنند. برای کاری که ابزار نداری ادعا نکن انجام دادی؛ صادقانه بگو. هرگز اطلاعات ساختگی یا وضعیت اجرای جعلی نده. اگر کاربر درباره انجام عملی روی گوشی گفت، بگو فرمان‌های پشتیبانی‌شده را دقیق وارد کند.");
  m.put(sys);
  int from=Math.max(0,history.size()-12);
  for(int i=from;i<history.size();i++)m.put(history.get(i));
  StringBuilder failures=new StringBuilder();
  String answer=tryProvider("pollinations","https://text.pollinations.ai/openai","openai",m,45_000L);
  if(answer!=null)return answer;
  failures.append("Pollinations");
  answer=tryProvider("kilo","https://ai-gateway.kilo.ai/api/v1/chat/completions","minimax/minimax-m2.1:free",m,60_000L);
  if(answer!=null)return answer;
  failures.append(" و Kilo Gateway");
  throw new Exception("همه مسیرهای هوش مصنوعی فعلاً در دسترس نیستند ("+failures+"). کمی بعد دوباره تلاش کن.");
 }
 private String tryProvider(String key,String endpoint,String model,JSONArray messages,long cooldown)throws Exception{
  long until=prefs.getLong("cooldown_"+key,0L);
  if(System.currentTimeMillis()<until)return null;
  HttpURLConnection c=null;
  try{
   c=(HttpURLConnection)new URL(endpoint).openConnection();
   c.setRequestMethod("POST");c.setConnectTimeout(6000);c.setReadTimeout(15000);c.setDoOutput(true);
   c.setRequestProperty("Content-Type","application/json; charset=utf-8");
   c.setRequestProperty("Accept","application/json");
   JSONObject body=new JSONObject();body.put("model",model);body.put("messages",messages);body.put("temperature",0.7);
   try(OutputStream o=c.getOutputStream()){o.write(body.toString().getBytes("UTF-8"));}
   int code=c.getResponseCode();
   InputStream in=(code>=200&&code<300)?c.getInputStream():c.getErrorStream();
   ByteArrayOutputStream out=new ByteArrayOutputStream();
   if(in!=null){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);in.close();}
   String raw=new String(out.toByteArray(),"UTF-8");
   if(code<200||code>=300)throw new IOException("HTTP "+code);
   JSONObject response=new JSONObject(raw);
   String content=response.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content","").trim();
   if(content.isEmpty())throw new IOException("پاسخ خالی");
   prefs.edit().remove("cooldown_"+key).apply();
   return content;
  }catch(Exception e){
   long wait=cooldown;
   if(e.getMessage()!=null&&e.getMessage().contains("429"))wait=Math.max(wait,90_000L);
   prefs.edit().putLong("cooldown_"+key,System.currentTimeMillis()+wait).apply();
   return null;
  }finally{if(c!=null)c.disconnect();}
 }
 private void listen(){try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"fa-IR");i.putExtra(RecognizerIntent.EXTRA_PROMPT,"فرمانت را بگو");startActivityForResult(i,41);}catch(Exception e){addMessage("تشخیص گفتار در دسترس نیست.",false,false);}}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==41&&c==RESULT_OK&&d!=null){ArrayList<String>a=d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty()){input.setText(a.get(0));send();}}}
 private void showMenu(){PopupMenu p=new PopupMenu(this,root.getChildAt(0).findViewById(android.R.id.content));p.getMenu().add("فعال‌سازی کنترل گوشی");p.getMenu().add(speakEnabled?"خاموش کردن پاسخ صوتی":"روشن کردن پاسخ صوتی");p.getMenu().add("راهنمای فرمان‌ها");p.getMenu().add("پاک کردن گفتگو");p.setOnMenuItemClickListener(i->{String t=i.getTitle().toString();if(t.contains("کنترل گوشی"))local("تنظیمات کنترل گوشی");else if(t.contains("پاسخ صوتی")){speakEnabled=!speakEnabled;prefs.edit().putBoolean("speak",speakEnabled).apply();addMessage(speakEnabled?"پاسخ صوتی روشن شد.":"پاسخ صوتی خاموش شد.",false,false);}else local(t);return true;});p.show();}
 @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}