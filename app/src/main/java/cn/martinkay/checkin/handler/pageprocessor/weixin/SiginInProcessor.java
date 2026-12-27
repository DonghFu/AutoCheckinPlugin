package cn.martinkay.checkin.handler.pageprocessor.weixin;

import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import cn.martinkay.checkin.handler.pageprocessor.BasePageProcessor;
import cn.martinkay.checkin.service.MyAccessibilityService;
import io.github.donghfu.checkin.WeComPage;

public class SiginInProcessor extends BasePageProcessor {
    private long cooldownUntil;

    @Override public boolean canParse(AccessibilityEvent event, MyAccessibilityService service) {
        return WeComPage.read(service.getRootInActiveWindow()).attendance;
    }

    @Override public void processPage(AccessibilityEvent event, MyAccessibilityService service) {
        long now = SystemClock.elapsedRealtime();
        if (now < cooldownUntil) return;
        WeComPage page = WeComPage.read(service.getRootInActiveWindow());
        if (page.button == null || page.completed || page.waiting) return;
        // A click is not proof of attendance. Leave result handling to CompleteProcessor.
        if (WeComPage.click(page.button)) cooldownUntil = now + 60_000L;
    }
}
