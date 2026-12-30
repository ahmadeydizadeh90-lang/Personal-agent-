package app.personal.agent;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeInfo;
import android.os.Bundle;

public class AgentAccessibilityService extends AccessibilityService {
    private static AgentAccessibilityService instance;
    public static AgentAccessibilityService getInstance() { return instance; }
    @Override public void onServiceConnected() { super.onServiceConnected(); instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
    @Override public void onDestroy() { instance = null; super.onDestroy(); }
    public boolean scroll(boolean forward) {
        return performGlobalAction(forward ? GLOBAL_ACTION_SCROLL_FORWARD : GLOBAL_ACTION_SCROLL_BACKWARD);
    }
    public boolean goBack() { return performGlobalAction(GLOBAL_ACTION_BACK); }
}
