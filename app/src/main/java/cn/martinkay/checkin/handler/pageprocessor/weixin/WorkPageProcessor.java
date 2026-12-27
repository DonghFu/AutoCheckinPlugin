package cn.martinkay.checkin.handler.pageprocessor.weixin;


import android.util.Log;
import io.github.donghfu.checkin.WeComPage;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import cn.martinkay.checkin.handler.pageprocessor.BasePageProcessor;
import cn.martinkay.checkin.service.MyAccessibilityService;

/**
 * 在控制台页面中，需要向下滑动直到找到打卡按钮，然后点击
 */
public class WorkPageProcessor extends BasePageProcessor {
    @Override
    public void processPage(AccessibilityEvent event, MyAccessibilityService myAccessibilityService) {
        try {
            Thread.sleep(1000L);
            WeComPage page = WeComPage.read(myAccessibilityService.getRootInActiveWindow());
            if (!page.workbench) return;
            if (page.entry != null) {
                WeComPage.click(page.entry);
            } else if (page.scroller != null) {
                page.scroller.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
            }
        } catch (Exception unused) {
            Log.i("Weixin", "工作台打卡失败");
        }
    }

    @Override
    public boolean canParse(AccessibilityEvent event, MyAccessibilityService myAccessibilityService) {
        return WeComPage.read(myAccessibilityService.getRootInActiveWindow()).workbench;
    }
}
