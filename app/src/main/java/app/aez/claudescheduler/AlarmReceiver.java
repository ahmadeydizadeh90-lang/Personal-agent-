package app.aez.claudescheduler;
import android.app.*;import android.content.*;import android.os.Build;
public class AlarmReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent in){String msg=c.getSharedPreferences("schedule",0).getString("message","");if(msg.isEmpty())return;
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);String channel="claude_schedule";
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel(channel,"Claude scheduled messages",NotificationManager.IMPORTANCE_HIGH));
  Intent open=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://claude.ai"));open.setPackage("com.anthropic.claude");if(open.resolveActivity(c.getPackageManager())==null){open=new Intent(c,MainActivity.class);}
  open.putExtra("scheduled_message",msg);open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  PendingIntent action=PendingIntent.getActivity(c,77,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,channel):new Notification.Builder(c);
  b.setSmallIcon(android.R.drawable.ic_dialog_email).setContentTitle("زمان ارسال پیام Claude رسید").setContentText("برای باز کردن Claude و ارسال پیام ضربه بزن.").setAutoCancel(true).setContentIntent(action).addAction(new Notification.Action.Builder(null,"باز کردن Claude",action).build());nm.notify(77,b.build());
 }
}
