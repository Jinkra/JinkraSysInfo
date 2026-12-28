package cn.slatt.sysinfo;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import me.neznamy.tab.api.TabAPI;
import me.neznamy.tab.api.event.plugin.TabLoadEvent;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * 给 TAB 提供整台服务器（操作系统）的内存占用占位符：
 *   %jinkra-ram%       例如 9.5G/24G
 *   %jinkra-ram-used%  例如 9.5
 *   %jinkra-ram-total% 例如 24
 *   %jinkra-newyear%   跨年倒计时：距离 2027 年还有 10天 03:21:45；元旦当天显示新年快乐
 *   %jinkra-ny-state%  count（倒计时中）/ final（最后 60 秒）/ newyear（元旦当天）
 *   %jinkra-ny-year%   目标年份（元旦当天就是今年）
 *   %jinkra-ny-days%   剩余天数
 *   %jinkra-ny-hms%    剩余 时:分:秒
 *   %jinkra-ny-secs%   剩余总秒数（最后一分钟用）
 *   %jinkra-ny-text%   倒计时整行（随状态变化）：❄ 距 2027 年还有 10 天 23:31:30 ❄ / ✦ 新年倒计时 59 秒 ✦ / ✦ 2027 新年快乐 · 万事顺遂 ✦
 *   %jinkra-time%      北京时间 23:59:58
 */
public final class SysInfoPlugin {
    private static final double GB = 1024d * 1024 * 1024;
    private static final int REFRESH_MS = 2000;
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter HMS = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final com.sun.management.OperatingSystemMXBean os =
            (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

    // 最后执行：确保 TAB 已经初始化好
    @Subscribe(priority = Short.MIN_VALUE)
    public void onInit(ProxyInitializeEvent event) {
        TabAPI tab = TabAPI.getInstance();
        register(tab);
        // TAB 执行 /btab reload 后重新注册
        tab.getEventBus().register(TabLoadEvent.class, e -> register(TabAPI.getInstance()));
    }

    private void register(TabAPI tab) {
        var pm = tab.getPlaceholderManager();
        pm.registerServerPlaceholder("%jinkra-ram%", REFRESH_MS, () -> fmt(usedGb()) + "G/" + Math.round(totalGb()) + "G");
        pm.registerServerPlaceholder("%jinkra-ram-used%", REFRESH_MS, () -> fmt(usedGb()));
        pm.registerServerPlaceholder("%jinkra-ram-total%", REFRESH_MS, () -> String.valueOf(Math.round(totalGb())));
        pm.registerServerPlaceholder("%jinkra-newyear%", 100, SysInfoPlugin::newYear);
        pm.registerServerPlaceholder("%jinkra-time%", 100, () -> ZonedDateTime.now(ZONE).format(HMS));
        pm.registerServerPlaceholder("%jinkra-ny-state%", 100, () -> state(ZonedDateTime.now(ZONE)));
        pm.registerServerPlaceholder("%jinkra-ny-year%", 100, () -> String.valueOf(targetYear(ZonedDateTime.now(ZONE))));
        pm.registerServerPlaceholder("%jinkra-ny-days%", 100, () -> String.valueOf(left(ZonedDateTime.now(ZONE)) / 86400));
        pm.registerServerPlaceholder("%jinkra-ny-hms%", 100, () -> hms(left(ZonedDateTime.now(ZONE))));
        pm.registerServerPlaceholder("%jinkra-ny-secs%", 100, () -> String.valueOf(left(ZonedDateTime.now(ZONE))));
        pm.registerServerPlaceholder("%jinkra-ny-text%", 100, () -> nyText(ZonedDateTime.now(ZONE)));
    }

    static String nyText(ZonedDateTime t) {
        switch (state(t)) {
            case "newyear": return "✦ " + t.getYear() + " 新年快乐 · 万事顺遂 ✦";
            case "final":   return "✦ 新年倒计时 " + left(t) + " 秒 ✦";
            default:
                long s = left(t);
                return "❄ 距 " + targetYear(t) + " 年还有 " + (s >= 86400 ? (s / 86400) + " 天 " : "") + hms(s) + " ❄";
        }
    }

    static boolean isNewYearDay(ZonedDateTime t) { return t.getMonthValue() == 1 && t.getDayOfMonth() == 1; }
    /** 元旦当天返回今年，否则返回下一年 */
    static int targetYear(ZonedDateTime t) { return isNewYearDay(t) ? t.getYear() : t.getYear() + 1; }
    /** 距下一个元旦 0 点的剩余秒数（向上取整，0 点整时为 0）；元旦当天为 0 */
    static long left(ZonedDateTime t) {
        if (isNewYearDay(t)) return 0;
        ZonedDateTime target = LocalDate.of(t.getYear() + 1, 1, 1).atStartOfDay(ZONE);
        long ms = Duration.between(t, target).toMillis();
        return (ms + 999) / 1000;
    }
    static String state(ZonedDateTime t) {
        if (isNewYearDay(t)) return "newyear";
        return left(t) <= 60 ? "final" : "count";
    }
    static String hms(long s) { return String.format(Locale.ROOT, "%02d:%02d:%02d", s % 86400 / 3600, s % 3600 / 60, s % 60); }

    static String newYear() {
        ZonedDateTime now = ZonedDateTime.now(ZONE);
        // 元旦当天（北京时间）显示祝福
        if (now.getMonthValue() == 1 && now.getDayOfMonth() == 1) return "★ " + now.getYear() + " 新年快乐！★";
        int next = now.getYear() + 1;
        ZonedDateTime target = LocalDate.of(next, 1, 1).atStartOfDay(ZONE);
        long s = Duration.between(now, target).getSeconds();
        long d = s / 86400, h = s % 86400 / 3600, m = s % 3600 / 60, sec = s % 60;
        String hms = String.format(Locale.ROOT, "%02d:%02d:%02d", h, m, sec);
        return "距离 " + next + " 年还有 " + (d > 0 ? d + "天 " : "") + hms;
    }

    private double totalGb() { return os.getTotalMemorySize() / GB; }
    private double usedGb() { return (os.getTotalMemorySize() - os.getFreeMemorySize()) / GB; }
    private static String fmt(double v) { return String.format(Locale.ROOT, "%.1f", v); }
}
