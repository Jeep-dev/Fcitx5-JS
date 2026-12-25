# 小企鹅 · JS

基于 [Fcitx5 for Android 0.1.3](https://github.com/fcitx5-android/fcitx5-android/tree/048f581c)。在原版字母键上增加蓝色提示，上滑松手输入半角代码符号。点按、下滑、长按仍按原来的方式使用。保留「滑动输入符号」的默认方向「向下」，以免上滑和原有标点手势冲突。点「小企鹅 · JS」设置首页的「自定义上滑键位」，选择字母后可填写符号或代码片段，支持多行和末尾空格。点保存立即生效，留空保存可关闭这个键的上滑。蓝底键已修改，长片段只显示开头。可逐键恢复默认，也可全部恢复。试打区不会保存或执行代码。

```
 Q    W    E    R    T      Y    U    I    O    P
 `    $    [    {    (      )    }    ]    :    ;

   A    S    D    F    G    H    J    K    L
   &    &&   <    =    =>   ===  >    ||   |

       Z    X    C    V      B    N    M
       %    _    ...  ?.     ??   !==  //
```

输入法包名为 `org.fcitx.fcitx5.android.js`，可与原版并存，未申请网络权限。两个版本的个人词库和设置独立。点桌面「小企鹅 · JS」图标即可进入设置。可在系统输入法管理中切回原版。

## 本地构建

通过 JDK 21、Gradle 9.6.1、Android SDK 36 和 Build Tools 36.0.0 构建，仅面向 arm64-v8a、Android 12L 或更新版本。此工程使用本机原版 0.1.3 的原生库及输入法数据，避免在手机上重编 C++ 部分。保留上游许可文件，测试包使用本地调试签名。默认按键映射见 CodeSwipes.kt。

已包含原版 APK 的 arm64 原生库和随包词库，无需下载子模块。原生代码和依赖版本见[上游源码](https://github.com/fcitx5-android/fcitx5-android/tree/048f581c)。本项目修改了键盘手势、键位编辑器、桌面入口、包名和构建配置。上游说明保存在 [README.upstream.md](README.upstream.md)。

配置好 Android SDK 后，在项目根目录执行以下命令。

```sh
./gradlew :app:assembleRelease
```

产物位于 `app/build/outputs/apk/release/app-release.apk`。构建使用本机 Android 调试密钥。使用其他密钥构建的 APK 无法覆盖安装已有版本。

安装 Node.js 后可运行 `node check-js.mjs` 检查默认符号映射及 JavaScript 示例。
