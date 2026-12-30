package app.personal.agent;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Locale;

public class AgentAccessibilityService extends AccessibilityService {
 private static AgentAccessibilityService instance;
 public static AgentAccessibilityService getInstance(){return instance;}
 @Override protected void onServiceConnected(){super.onServiceConnected();instance=this;}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}
 @Override public void onInterrupt(){}
 @Override public void onDestroy(){instance=null;super.onDestroy();}
 public boolean scroll(boolean forward){AccessibilityNodeInfo r=getRootInActiveWindow();if(r==null)return false;try{return scrollNode(r,forward);}finally{r.recycle();}}
 private boolean scrollNode(AccessibilityNodeInfo n,boolean f){if(n==null)return false;if(n.isScrollable()&&n.performAction(f?AccessibilityNodeInfo.ACTION_SCROLL_FORWARD:AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD))return true;for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null){boolean ok=scrollNode(c,f);c.recycle();if(ok)return true;}}return false;}
 public boolean goBack(){return performGlobalAction(GLOBAL_ACTION_BACK);}
 public boolean home(){return performGlobalAction(GLOBAL_ACTION_HOME);}
 public boolean notifications(){return performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS);}
 public boolean clickText(String value){AccessibilityNodeInfo r=getRootInActiveWindow();if(r==null)return false;try{return click(r,value.toLowerCase(Locale.ROOT));}finally{r.recycle();}}
 private boolean click(AccessibilityNodeInfo n,String s){CharSequence t=n.getText(),d=n.getContentDescription();if(((t!=null&&t.toString().toLowerCase(Locale.ROOT).contains(s))||(d!=null&&d.toString().toLowerCase(Locale.ROOT).contains(s)))&&n.isClickable())return n.performAction(AccessibilityNodeInfo.ACTION_CLICK);for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null){boolean ok=click(c,s);c.recycle();if(ok)return true;}}return false;}
 public boolean typeText(String value){AccessibilityNodeInfo r=getRootInActiveWindow();if(r==null)return false;try{AccessibilityNodeInfo f=r.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);if(f==null)return false;Bundle b=new Bundle();b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,value);boolean ok=f.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,b);f.recycle();return ok;}finally{r.recycle();}}
}