package app.personal.agent;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.os.Bundle;
import java.util.List;

public class AgentAccessibilityService extends AccessibilityService {
    private static AgentAccessibilityService instance;
    public static AgentAccessibilityService getInstance() { return instance; }
    @Override public void onServiceConnected() { super.onServiceConnected(); instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
    @Override public void onDestroy() { instance = null; super.onDestroy(); }

    public boolean scroll(boolean forward) {
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null) return false;
        try { return scrollNode(root,forward); }
        finally { root.recycle(); }
    }
    private boolean scrollNode(AccessibilityNodeInfo node,boolean forward) {
        if(node==null) return false;
        if(node.isScrollable()) {
            return node.performAction(forward ? AccessibilityNodeInfo.ACTION_SCROLL_FORWARD : AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
        }
        for(int i=0;i<node.getChildCount();i++) {
            AccessibilityNodeInfo child=node.getChild(i);
            if(child!=null) {
                boolean done=scrollNode(child,forward);
                child.recycle();
                if(done) return true;
            }
        }
        return false;
    }
    public boolean goBack() { return performGlobalAction(GLOBAL_ACTION_BACK); }
}
