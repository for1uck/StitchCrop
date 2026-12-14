# StitchCrop

基于 [ekibun/Stitch](https://github.com/ekibun/Stitch) 的截图拼接工具，新增**自动裁剪状态栏与标题栏**功能。

截图拼接小工具：滚动截屏 → 自动拼接成一张长图。

## 本版本新增

- **自动裁剪顶部固定区域**：截图入库时自动去掉状态栏，以及随页面固定不动的标题栏（返回箭头 / 右上角更多按钮所在的一条），拼接结果天然干净无残留
- 主界面提供「自动裁剪状态栏与标题栏」开关，默认开启，关闭后行为与上游一致
- 裁剪高度按系统状态栏高度 + 42dp 标题栏计算，适配不同机型

> 裁剪发生在**图片入库**时（截图 / 相册导入），而不是在最终合成图上二次裁剪，避免把第一张图的真实内容再切掉一截。

## 安装

前往 [Releases](https://github.com/for1uck/StitchCrop/releases) 下载 APK。

- 仅支持 **arm64-v8a** 设备（Android 5.0+）
- 包名 `com.stitch.crop`，可与官方版 Stitch 共存

## 编译

```bash
git clone https://github.com/for1uck/StitchCrop.git
cd StitchCrop
./gradlew assembleRelease
```

需要 JDK 17 与 Android SDK（compileSdk 34）。

原生库为预编译产物 `app/src/main/jniLibs/arm64-v8a/libstitch.so`（含静态链接的 OpenCV），因此无需 NDK / CMake / OpenCV 源码即可编译。

## 使用

1. 点击导入 / 截图添加图片
2. 截图模式下，点击悬浮按钮添加屏幕截图，长按按钮打开编辑窗口
3. 点击圆圈选择图片修改拼接参数，或拖动圆圈移动位置
4. 自动拼接采用 OpenCV 计算，请保持足够的重合区域
5. 拼接数据将在软件重启或点击快捷按钮后清除，编辑完成后请尽快导出

## 致谢

- 原始项目：[ekibun/Stitch](https://github.com/ekibun/Stitch)
- 自动拼接由 OpenCV 提供

## License

见 [LICENSE](LICENSE)。
