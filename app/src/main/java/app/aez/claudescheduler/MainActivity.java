package app.aez.claudescheduler;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.net.Uri;
import android.view.Gravity;
import android.view.accessibility.AccessibilityManager;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
 private EditText message; private TextView chosen; private Calendar when=Calendar.getInstance(); private long alarmId=1;
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
 private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff101014);getWindow().setNavigationBarColor(0xff101014);build();}
 private void build(){
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(25),dp(20),dp(20));root.setBackgroundColor(0xff101014);setContentView(root);
  TextView brand=text("AEZ  /  CLAUDE SCHEDULER",13,0xffef4055);brand.setTypeface(null,Typeface.BOLD);root.addView(brand);
  TextView title=text("ارسال پیام در زمان مشخص",25,Color.WHITE);title.setTypeface(null,Typeface.BOLD);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(18);root.addView(title,tp);
  TextView sub=text("پیامت رو بنویس، زمان رو انتخاب کن و زمان‌بندی رو بسپار به برنامه.",14,0xffb7b7bf);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(8);root.addView(sub,tp);
  message=new EditText(this);message.setTextColor(Color.WHITE);message.setHintTextColor(0xff898993);message.setHint("متنی که باید در Claude ارسال شود...");message.setGravity(Gravity.TOP);message.setMinLines(5);message.setPadding(dp(14),dp(14),dp(14),dp(14));message.setBackground(bg(0xff222229,14));tp=new LinearLayout.LayoutParams(-1,dp(150));tp.topMargin=dp(28);root.addView(message,tp);
  Button pick=button("انتخاب تاریخ و ساعت",0xff282830);tp=new LinearLayout.LayoutParams(-1,dp(52));tp.topMargin=dp(18);root.addView(pick,tp);
  chosen=text("زمان: انتخاب نشده",14,0xffdedee4);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(12);root.addView(chosen,tp);
  pick.setOnClickListener(v->chooseDate());
  Button schedule=button("ثبت زمان‌بندی",0xffb91f38);tp=new LinearLayout.LayoutParams(-1,dp(54));tp.topMargin=dp(24);root.addView(schedule,tp);schedule.setOnClickListener(v->save());
  Button access=button("فعال‌سازی کنترل Claude",0xff282830);tp=new LinearLayout.LayoutParams(-1,dp(50));tp.topMargin=dp(10);root.addView(access,tp);access.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
  TextView note=text("نکته: اندروید ممکن است اجرای خودکار اپ دیگر را هنگام قفل بودن گوشی مسدود کند. در این حالت اعلان زمان‌بندی نمایش داده می‌شود و با لمس آن Claude باز می‌شود. برای درج و ارسال خودکار، سرویس دسترس‌پذیری باید از قبل فعال باشد و Claude اجازه تعامل بدهد.",12,0xff9d9da7);tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(22);root.addView(note,tp);
 }
 private Button button(String s,int c){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setTextSize(15);b.setAllCaps(false);b.setBackground(bg(c,14));return b;}
 private void chooseDate(){Calendar now=Calendar.getInstance();new DatePickerDialog(this,(view,y,m,d)->{when.set(y,m,d);new TimePickerDialog(this,(v,h,min)->{when.set(Calendar.HOUR_OF_DAY,h);when.set(Calendar.MINUTE,min);when.set(Calendar.SECOND,0);chosen.setText("زمان: "+new SimpleDateFormat("yyyy/MM/dd  HH:mm",Locale.getDefault()).format(when.getTime()));},when.get(Calendar.HOUR_OF_DAY),when.get(Calendar.MINUTE),true).show();},now.get(Calendar.YEAR),now.get(Calendar.MONTH),now.get(Calendar.DAY_OF_MONTH)).show();}
 private void save(){String body=message.getText().toString().trim();if(body.isEmpty()){message.setError("اول پیام رو بنویس");return;}if(when.getTimeInMillis()<=System.currentTimeMillis()){toast("یک زمان در آینده انتخاب کن.");return;}
  getSharedPreferences("schedule",0).edit().putString("message",body).putLong("time",when.getTimeInMillis()).putLong("id",alarmId).apply();
  AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);Intent i=new Intent(this,AlarmReceiver.class);i.putExtra("id",alarmId);PendingIntent pi=PendingIntent.getBroadcast(this,(int)alarmId,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms()){startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:"+getPackageName())));toast("مجوز آلارم دقیق رو فعال کن و دوباره ثبت رو بزن.");return;}
  am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when.getTimeInMillis(),pi);toast("زمان‌بندی ذخیره شد.");}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
