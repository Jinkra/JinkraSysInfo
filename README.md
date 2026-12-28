# JinkraSysInfo

给 TAB 提供整机内存、北京时间和跨年倒计时变量。

## 要求

Velocity 4.4.1，Java 25 以上，并装有 [TAB](https://modrinth.com/plugin/tab-was-taken) 6.1.0。

## 说明

装上后就能在 TAB 的配置里用这些变量，没有配置文件，也没有命令：

| 变量 | 例子 |
| --- | --- |
| `%jinkra-ram%` | `9.5G/24G`，整台服务器的内存 |
| `%jinkra-ram-used%`、`%jinkra-ram-total%` | `9.5`、`24` |
| `%jinkra-time%` | `23:59:58`，北京时间 |
| `%jinkra-newyear%` | `距离 2027 年还有 10天 03:21:45`，元旦当天显示新年快乐 |
| `%jinkra-ny-text%` | 带花边的一整行，最后 60 秒变成“新年倒计时 59 秒” |
| `%jinkra-ny-state%` | `count` 倒计时中，`final` 最后 60 秒，`newyear` 元旦当天 |
| `%jinkra-ny-year%`、`%jinkra-ny-days%` | 目标年份、剩余天数 |
| `%jinkra-ny-hms%`、`%jinkra-ny-secs%` | 剩余时分秒、剩余总秒数 |

倒计时每年自动指向下一个元旦。

## 安装

从 [Releases](https://github.com/Jinkra/JinkraSysInfo/releases) 下载 `JinkraSysInfo.jar`，放进代理的 `plugins` 文件夹，重启。

## 编译

需要 JDK 25 以上。把依赖放进 `libs` 文件夹：

- `velocity-4.4.1-*.jar`
- `TAB*.jar`

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1 -Jdk "JDK 所在的文件夹"
```

成品是 `dist\JinkraSysInfo.jar`。

© Made by [Jinkra](https://jinkra.slatt.cn)
