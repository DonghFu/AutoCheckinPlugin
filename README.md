# AutoCheckinPlugin · Android 兼容修复

此分支基于 [MartinKayJr/AutoCheckinPlugin](https://github.com/MartinKayJr/AutoCheckinPlugin)，修复了企业微信 5.0.16（87754）中文界面的标题、工作台入口及上下班按钮识别。保留上游历史以便审阅修复。

**[下载独立兼容版](https://github.com/DonghFu/AutoCheckinPlugin/releases/latest) · [安装、只读检查、限制及构建说明](compat/README.md)**

兼容版 1.2.0 新增可选的打卡结果邮件和独立发信测试。继续支持按日期跳过任务、无密码设备息屏唤醒，以及识别到打卡成功后自动息屏。

发行 APK 使用单独包名和签名，默认关闭定时任务。上游公开代码与其 2.9 发行包有差异，以下原项目介绍不代表本分支 APK 的功能。兼容版不含消息监听、Root 或 Shizuku 模块。

---

## 上游 README

# 企业微信自动打卡

## 项目介绍
将手机放在公司，每天自动打卡，不用每天都带着手机去公司了。

## 群聊
![二维码](img/qrcode_2.jpg)
群号： 1093125358

## 预览
![预览](img/preview.jpg)
![预览2](img/preview2.jpg)
![预览3](img/preview3.jpg)

## 全新功能预览
![设置预览](img/preview_setting.jpg)

![邮箱预览](img/preview_email.jpg)

![监听预览](img/preview_listen.jpg)

## 全新功能说明
- [x] 支持通知保活，一些有杀后台的系统也可以保证后台存活
- [x] 支持兼容不同版本的企微，只需要设置好id即可
- [x] 支持邮箱通知，如：查询电量、签到状态的邮件通知
- [x] 支持消息监听QQ\TIM\支付宝\微信 远程控制 如 电量、签到 等基础指令
- [x] 支持超级指令 设置时间段是否开启、设置邮箱、重载配置、关闭程序

## ROOT优化
- [x] 优化无障碍服务，root情况下，不需要每次都开启无障碍服务
- [x] 优化无障碍服务，shizuku情况下，不需要每次都开启无障碍服务
- [x] 优化屏幕状态，自动完成开屏和息屏(需要ROOT或者Shizuku(免root))
- [x] 时间抖动功能，不在固定的时间，而是会有秒或者分的抖动，增加随机性
- [x] 增加日历功能，可以选择哪一天打卡

## 防检测优化
- [x] 增加生成随机包名功能，在下载原版程序后，在程序内生成全新的包名，防止针对性检测插件的原版包名

## 继续优化
- [ ] 增加控制端，支持远程关闭自动签到，适用于突发请假的情况。


## 部分技术

### ROOT权限或Shizuku下开启无障碍服务
```shell
# 获取无障碍服务列表 拿到cn.martinkay.autocheckinplugin/cn.martinkay.checkin.service.MyAccessibilityService
adb shell settings get secure enabled_accessibility_services
```

```shell
adb shell settings put secure enabled_accessibility_services cn.martinkay.autocheckinplugin/cn.martinkay.checkin.service.MyAccessibilityService
```

```shell
adb shell settings put secure accessibility_enabled 1
```


## 构建
Shizuku使用Android中的隐藏api。为了避免反射，使用一个特殊的SDK JAR来直接访问这些api。要成功构建，您需要从[这里](https://github.com/Reginer/aosp-android-jar)获取Android 14 (API 34) JAR，并按照说明安装它。


