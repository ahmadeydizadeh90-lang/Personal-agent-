package app.aez.claudescheduler;
import android.accessibilityservice.AccessibilityService;import android.view.accessibility.*;import android.os.Bundle;import android.content.*;import java.util.*;
public class ClaudeAccessibilityService extends AccessibilityService {
 private boolean attempted=false;private long lastTry=0;
 @Override public void onAccessibilityEvent(AccessibilityEvent e){if(e==null||e.getPackageName()==null||!"com.anthropic.claude".contentEquals(e.getPackageName()))return;
  String msg=getSharedPreferences("schedule",0).getString("message","");if(msg.isEmpty()||attempted||System.currentTimeMillis()-lastTry<3000)return;lastTry=System.currentTimeMillis();
  AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null)return;AccessibilityNodeInfo field=findEditable(root);if(field==null)return;
  Bundle args=new Bundle();args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,msg);if(!field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,args))return;
  root.refresh();AccessibilityNodeInfo send=findSend(root);if(send!=null&&send.isClickable()){send.performAction(AccessibilityNodeInfo.ACTION_CLICK);attempted=true;getSharedPreferences("schedule",0).edit().remove("message").apply();}
 }
 private AccessibilityNodeInfo findEditable(AccessibilityNodeInfo n){if(n==null)return null;if(n.isEditable())return n;for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo r=findEditable(n.getChild(i));if(r!=null)return r;}return null;}
 private AccessibilityNodeInfo findSend(AccessibilityNodeInfo n){if(n==null)return null;String s=((n.getText()==null?"":n.getText())+" "+(n.getContentDescription()==null?"":n.getContentDescription())).toLowerCase(Locale.ROOT);if((s.contains("send")||s.contains("ارسال"))&&n.isClickable())return n;for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo r=findSend(n.getChild(i));if(r!=null)return r;}return null;}
 @Override public void onInterrupt(){}
}
