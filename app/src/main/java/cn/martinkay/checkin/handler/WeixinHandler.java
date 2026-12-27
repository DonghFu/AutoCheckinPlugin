package cn.martinkay.checkin.handler;

import android.view.accessibility.AccessibilityEvent;
import io.github.donghfu.checkin.WeComPage;
import cn.martinkay.checkin.handler.pageprocessor.weixin.CompleteProcessor;
import cn.martinkay.checkin.handler.pageprocessor.weixin.MessagePageProcessor;
import cn.martinkay.checkin.handler.pageprocessor.weixin.SiginInProcessor;
import cn.martinkay.checkin.handler.pageprocessor.weixin.WorkPageProcessor;
import cn.martinkay.checkin.service.MyAccessibilityService;
import cn.martinkay.checkin.utils.AutoSignPermissionUtils;

public class WeixinHandler implements BaseHandler {
    private static final String TAG = "WeixinHandler";
    public static final String packageName = "com.tencent.wework";
    private WorkPageProcessor workPageProcessor = new WorkPageProcessor();
    private MessagePageProcessor messagePageProcessor = new MessagePageProcessor();
    private SiginInProcessor siginInProcessor = new SiginInProcessor();

    private CompleteProcessor completeProcessor = new CompleteProcessor();

    @Override
    public void doHandle(AccessibilityEvent event, MyAccessibilityService myAccessibilityService)
            throws Exception {
        if (!AutoSignPermissionUtils.INSTANCE.isMobileAutoSignLaunch()) {
            return;
        }
        WeComPage page = WeComPage.read(myAccessibilityService.getRootInActiveWindow());
        if (page.messages) {
            messagePageProcessor.processPage(event, myAccessibilityService);
        } else if (page.workbench) {
            workPageProcessor.processPage(event, myAccessibilityService);
        } else if (page.attendance && page.button != null && !page.completed) {
            siginInProcessor.processPage(event, myAccessibilityService);
        } else if (page.attendance && completeProcessor.canParse(event, myAccessibilityService)) {
            completeProcessor.processPage(event, myAccessibilityService);
        }
    }

    @Override public boolean canHandler(String packageName2) {
        return packageName.equals(packageName2);
    }
}