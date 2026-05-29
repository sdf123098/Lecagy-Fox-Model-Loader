# OpenYSM Legacy 的 Cleanroom Loader 兼容策略（审查修订版）

## 背景

OpenYSM Legacy 的目标是将 OpenYSM 迁移到：

```text
Minecraft: 1.12.2
Forge: 1.12.2 Forge
```

如果迁移后的 Forge 模组还希望在 **Cleanroom Loader** 上运行，则需要额外做兼容性测试与少量适配。

本文件是在原计划基础上的审查修订版，重点调整了以下内容：

- 保留“标准 Forge 1.12.2 优先”的主路线。
- 明确 Cleanroom 是重要兼容目标，而不是第一阶段唯一目标。
- 将 Cleanroom Java 测试矩阵改为“当前推荐 Java 版本优先”。
- 弱化“Java 8 target 必然可在新 Java 上无风险运行”的表述。
- 将测试矩阵分为 P0 / P1 / P2，降低第一阶段组合爆炸。
- 修正 Mixin 失败降级、OpenGL 状态保护等过于理想化的表述。

---

## 一、总体结论

OpenYSM Legacy 第一阶段应优先保持为标准 Forge 1.12.2 模组：

```text
openysm-legacy-1.12.2-forge.jar
```

该 jar 的目标应为：

```text
普通 Forge 1.12.2 可运行
Cleanroom Loader 尽量可运行
不直接依赖 Cleanroom-only API
编译目标保持 Java 8
```

Cleanroom 应作为重要兼容运行环境，而不是第一阶段的主开发环境。

推荐路线：

```text
标准 Forge 1.12.2 可启动
  ↓
标准 Forge 1.12.2 静态模型可渲染
  ↓
标准 Forge 1.12.2 基础动画可运行
  ↓
标准 Forge 1.12.2 多人同步可运行
  ↓
Cleanroom Loader 可启动
  ↓
Cleanroom 渲染基础测试
  ↓
Cleanroom + GeckoLib 测试
  ↓
Cleanroom + OptiFine / Vintagium 测试
  ↓
再考虑 Cleanroom 专属优化
```

最终判断：

> 需要做 Cleanroom 兼容性，但 Cleanroom 不应该成为第一阶段唯一目标。  
> 第一版应保持标准 Forge 1.12.2 模组形态，Cleanroom 作为重点兼容环境进行测试和少量降级适配。

---

## 二、为什么需要 Cleanroom 兼容测试

Cleanroom Loader 面向 Minecraft 1.12.2，但它并不完全等同于传统 Forge 1.12.2 环境。

传统 Forge 1.12.2 通常涉及：

```text
Java 8
LWJGL2
ForgeGradle 2.3
旧式启动链
LaunchWrapper
旧式依赖与类加载行为
```

Cleanroom 可能涉及：

```text
较新的 Java 版本
LWJGL3
现代化启动链
内置 Mixin 支持
更多 Forge 兼容补丁
不同的类加载行为
```

OpenYSM Legacy 又属于高风险类型模组，因为它会涉及：

```text
玩家模型替换
RenderPlayerEvent.Pre / Post
第一人称手臂渲染
OpenGL 状态管理
贴图绑定
骨骼动画
GeckoLib
OptiFine / Vintagium 兼容
皮肤模组兼容
可能的 Mixin / Coremod
```

因此不能简单认为：

> 能在 Forge 1.12.2 跑，就一定能在 Cleanroom 下完全正常。

---

## 三、第一阶段原则

### 1. 保持 Java 8 编译目标

即使 Cleanroom 可以运行在较新的 Java 上，OpenYSM Legacy 第一版也建议保持：

```gradle
sourceCompatibility = targetCompatibility = "1.8"
```

原因：

```text
Java 8 target 的 jar 能被传统 Java 8 Forge 环境加载
Java 17 / Java 21 / Java 25 target 的 jar 无法被传统 Java 8 Forge 环境加载
```

但需要注意：

```text
Java 8 target 只代表字节码层面兼容新版 JVM；
不代表在 Java 17 / Java 21 / Java 25 上运行时完全无风险。
```

仍然需要重点验证：

```text
反射访问
Unsafe
ClassLoader 行为
ASM / Mixin
JNI / native library
OpenGL / LWJGL 行为
旧依赖库行为
```

除非明确决定做 Cleanroom-only 版本，否则不要提高 class version。

---

### 2. 不直接依赖 Cleanroom-only API

第一阶段不要在主代码中直接 import Cleanroom 专属类。

推荐目标：

```text
一个 jar
同时兼容 Forge 1.12.2 和 Cleanroom
Cleanroom 仅通过运行时检测做兼容分支
```

不推荐：

```text
强依赖 Cleanroom API
强依赖 Cleanroom 专属 Gradle 环境
强依赖 Cleanroom-only Mixin 路径
强依赖 Java 21 / Java 25
```

---

### 3. 优先使用 Forge 标准事件

第一版尽量使用 Forge 1.12.2 标准事件，而不是 Mixin 或 Coremod。

优先使用：

```text
RenderPlayerEvent.Pre
RenderPlayerEvent.Post
RenderSpecificHandEvent
RenderGameOverlayEvent
PlayerEvent
EntityJoinWorldEvent
ClientChatEvent
FMLNetworkEvent
```

暂缓使用：

```text
Mixin
Coremod
ASM Transformer
LaunchWrapper 深度 Hook
Cleanroom 专属启动入口
```

原因：

```text
事件方案在 Forge 与 Cleanroom 下更容易保持一致
Mixin / Coremod 在不同启动链下更容易出现加载顺序问题
OptiFine / Vintagium 等渲染优化模组会进一步放大注入风险
```

---

## 四、Cleanroom 运行时环境检测

可以添加一个轻量的运行环境检测类，但不要让主功能强依赖它。

检测结果只应用于：

```text
启用兼容模式
启用调试日志
禁用高风险渲染路径
切换 OpenGL 状态恢复策略
禁用 native renderer
```

不应用于：

```text
阻止模组启动
阻止标准 Forge 逻辑运行
强制要求 Cleanroom API 存在
```

推荐检测顺序：

```text
1. Loader / ModContainer / 已加载 mod 列表
2. Launch blackboard
3. 系统属性
4. Cleanroom 官方暴露的稳定标识
5. 兜底反射检测特定类
```

示例代码仅作为思路：

```java
public final class RuntimeCompat {
    private static Boolean cleanroom;

    private RuntimeCompat() {
    }

    public static boolean isCleanroom() {
        if (cleanroom == null) {
            cleanroom =
                isClassPresent("com.cleanroommc.boot.CleanroomBootstrap") ||
                isClassPresent("com.cleanroommc.loader.CleanroomLoader") ||
                isClassPresent("com.cleanroommc.common.CleanroomContainer");
        }
        return cleanroom.booleanValue();
    }

    private static boolean isClassPresent(String name) {
        try {
            Class.forName(name, false, RuntimeCompat.class.getClassLoader());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
```

注意：

```text
上面的类名只是检测思路
实际类名必须在目标 Cleanroom 环境中验证
检测失败不能导致模组不可用
不要把 Cleanroom 检测写成强依赖逻辑
```

---

## 五、渲染兼容重点

OpenYSM Legacy 最大风险是玩家渲染。

### 必须重点测试的玩家状态

```text
玩家第三人称模型显示
玩家第一人称手臂
潜行状态
疾跑状态
跳跃 / 下落
骑乘
睡觉
死亡动画
鞘翅飞行
披风
护甲
手持物
名字牌
半透明部件
贴图切换
shader 环境
```

---

### OpenGL 状态管理

Cleanroom 可能使用 LWJGL3，虽然兼容旧 Forge 模组，但直接操作 OpenGL 时仍需谨慎。

需要重点检查：

```text
矩阵是否正确恢复
blend 状态是否正确恢复
alpha 状态是否正确恢复
depth 状态是否正确恢复
cull 状态是否正确恢复
lighting 状态是否正确恢复
active texture 是否正确恢复
贴图绑定是否泄漏
异常模型是否污染后续世界渲染
```

默认建议：

```text
手动保存与恢复关键 OpenGL 状态
避免默认依赖 GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS)
```

可选兼容模式：

```text
B:forceLegacyGLStateRestore=true
```

用于在特定环境中启用更重的状态保护，但不建议作为默认策略。

推荐结构：

```java
GlStateManager.pushMatrix();

try {
    // 保存关键状态：
    // - blend
    // - alpha
    // - depth
    // - cull
    // - lighting
    // - active texture
    // - texture binding

    // OpenYSM model rendering
} catch (Throwable t) {
    // 记录错误
    // 禁用当前损坏模型或回退到原版玩家模型
} finally {
    // 手动恢复关键状态
    GlStateManager.popMatrix();
}
```

不建议第一阶段默认使用：

```java
GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
GL11.glPopAttrib();
```

原因：

```text
在 shader、OptiFine、Vintagium、Angelica 等环境中可能出现兼容风险
状态恢复过重，可能掩盖真正的渲染污染来源
```

---

## 六、GeckoLib 兼容策略

如果第一版使用 GeckoLib 1.12.2，需要单独验证：

```text
Forge 1.12.2 + GeckoLib
Cleanroom + GeckoLib
Cleanroom + GeckoLib + OptiFine
Cleanroom + GeckoLib + Vintagium
```

需要关注：

```text
动画控制器是否正常
骨骼矩阵是否正确
贴图是否正常绑定
模型缓存是否正常
资源 reload 是否正常
客户端与服务端是否都能加载
是否存在 classloader 问题
```

建议：

```text
第一阶段只用 GeckoLib 实现最小动画闭环
不要深度绑定 GeckoLib API
把动画播放逻辑封装在 OpenYSM 自己的接口后面
```

推荐接口：

```java
public interface AnimationRuntime {
    void update(PlayerAnimState state, float partialTicks);
    void apply(ModelPose pose);
}
```

如果 GeckoLib 在 Cleanroom 下问题较多，后续可以替换为自研动画运行时。

---

## 七、Mixin / Coremod 兼容策略

### 第一阶段建议

第一阶段建议：

```text
不要使用 Mixin
不要使用 Coremod
不要使用 ASM Transformer
优先用 Forge 事件完成玩家渲染接管
```

原因：

```text
Mixin / Coremod 的失败常发生在启动或 transformer 阶段
很多失败无法通过业务代码 try-catch 降级
不同启动链下加载顺序不同
OptiFine / Vintagium 可能修改同一批目标类
```

---

### 如果后续必须使用 Mixin

需要分别测试：

```text
传统 Forge + MixinBooter
Cleanroom + 内置 Mixin
Cleanroom + MixinBooter
Cleanroom + 其他 Mixin 模组
Cleanroom + OptiFine
Cleanroom + Vintagium
```

风险点：

```text
Mixin 环境重复初始化
Mixin config 加载顺序不同
目标类名 / SRG 名称差异
Transformer 顺序不同
OptiFine 修改目标类后导致注入失败
Vintagium 修改渲染路径后导致注入失败
启动期注入失败无法运行时降级
```

建议：

```text
Mixin 只用于 Forge 事件无法完成的功能
Mixin config 拆分为最小粒度
Forge / Cleanroom / OptiFine / Vintagium 相关 Mixin 分环境加载
每个 Mixin 尽量使用 require = 0 或等价软失败策略
目标类存在性、mod 存在性、环境类型必须在加载前判断
不要承诺所有 Mixin 都能运行时降级
```

---

## 八、OptiFine / Vintagium / Angelica 兼容

Cleanroom 用户更可能使用现代优化类模组，因此需要测试：

```text
OptiFine
Vintagium
Angelica
其他 1.12.2 渲染优化模组
```

重点检查：

```text
shader 下模型是否显示
半透明部件是否异常
披风是否异常
玩家阴影是否异常
实体轮廓是否异常
手持物是否异常
第一人称是否异常
F5 视角切换是否异常
其他实体渲染是否被污染
世界渲染是否变黑
```

建议新增配置：

```properties
B:compatSafeRenderMode=true
B:disableCustomFirstPersonOnCleanroom=true
B:disableArmorLayerOnShader=true
B:forceLegacyGLStateRestore=false
```

说明：

```text
compatSafeRenderMode
  启用更保守的玩家渲染路径。

disableCustomFirstPersonOnCleanroom
  在 Cleanroom 下默认禁用高风险第一人称自定义手臂。

disableArmorLayerOnShader
  在 shader 环境下禁用自定义护甲层，避免渲染管线冲突。

forceLegacyGLStateRestore
  手动状态恢复失效时，再启用更重的兼容状态保护。
```

---

## 九、配置建议

建议在 `config/openysm.cfg` 中加入 Cleanroom 相关兼容配置：

```properties
# Cleanroom / advanced runtime compatibility
B:enableCleanroomCompat=true
B:disableFirstPersonArmOnCleanroom=true
B:enableSafeGLStateRestore=true
B:disableNativeRendererOnCleanroom=true
B:enableCompatDebugLog=false
B:forceLegacyGLStateRestore=false
```

说明：

```text
enableCleanroomCompat
  开启 Cleanroom 兼容分支。

disableFirstPersonArmOnCleanroom
  在 Cleanroom 下默认禁用第一人称自定义手臂，降低崩溃风险。

enableSafeGLStateRestore
  启用更保守的 OpenGL 状态恢复。

disableNativeRendererOnCleanroom
  在 Cleanroom 下禁用 C++ native renderer。

enableCompatDebugLog
  输出更详细的运行环境、渲染状态和兼容日志。

forceLegacyGLStateRestore
  手动状态恢复无法解决问题时，再启用更重的遗留状态保护。
```

---

## 十、测试矩阵

为避免第一阶段组合爆炸，测试矩阵应分为 P0 / P1 / P2。

---

### P0：第一阶段必须通过

```text
[ ] Forge 1.12.2 + Java 8
[ ] Forge 1.12.2 + Java 8 + GeckoLib
[ ] Forge 1.12.2 + Java 8 + 多人服务器
[ ] Cleanroom + 当前推荐 Java 版本
[ ] Cleanroom + 当前推荐 Java 版本 + GeckoLib
[ ] Cleanroom + 当前推荐 Java 版本 + 多人服务器
```

说明：

```text
Cleanroom 主测 Java 版本应以当前 Cleanroom 推荐版本为准。
如果当前 Cleanroom 推荐 Java 25，则 Java 25 是主测目标。
Java 21 可作为辅测项。
Java 17 不建议默认列为必测，除非目标 Cleanroom 发行版明确支持。
```

---

### P1：第一版发布前建议覆盖

```text
[ ] Forge 1.12.2 + Java 8 + OptiFine
[ ] Forge 1.12.2 + Java 8 + CustomSkinLoader
[ ] Cleanroom + OptiFine
[ ] Cleanroom + Vintagium
[ ] Cleanroom + CustomSkinLoader
[ ] Cleanroom + GeckoLib + OptiFine
[ ] Cleanroom + GeckoLib + Vintagium
```

---

### P2：稳定后扩展测试

```text
[ ] Cleanroom + Angelica
[ ] Cleanroom + 大型整合包
[ ] Cleanroom + shader pack
[ ] Cleanroom + 多个 Mixin 模组
[ ] Cleanroom + 多个皮肤 / 披风模组
[ ] Cleanroom + 低端显卡环境
[ ] Cleanroom + 高版本 Java 边界测试
```

---

### 玩家状态测试

```text
[ ] idle
[ ] walk
[ ] run
[ ] sneak
[ ] jump
[ ] fall
[ ] fly
[ ] ride
[ ] sleep
[ ] attack
[ ] bow
[ ] elytra
```

---

### 渲染状态测试

```text
[ ] 模型正常显示
[ ] 贴图正常显示
[ ] 半透明部件正常
[ ] 披风不崩溃
[ ] 护甲不崩溃
[ ] 手持物不崩溃
[ ] 名字牌不异常
[ ] 世界渲染不变黑
[ ] 方块渲染不异常
[ ] 其他实体渲染不异常
[ ] shader 下不崩溃
[ ] F5 视角切换不异常
[ ] 第一人称手臂不异常
```

---

### 多人测试

```text
[ ] A 切换模型，B 可见
[ ] B 后加入，能看到 A 当前模型
[ ] 玩家退出后状态清理
[ ] 玩家切换维度后状态保留
[ ] 模型缺失时不崩溃
[ ] 客户端模型 hash 不一致时有降级
[ ] 服务端未安装 OpenYSM 时客户端行为合理
[ ] 服务端安装 OpenYSM 但某客户端未安装时行为合理
```

---

## 十一、是否需要单独 Cleanroom 版本

### 第一阶段：不需要

推荐只发布一个 jar：

```text
openysm-legacy-1.12.2-forge.jar
```

特点：

```text
普通 Forge 可用
Cleanroom 尽量可用
Java 8 target
不依赖 Cleanroom API
```

---

### 第二阶段：可选

当基础版稳定后，如果确实需要利用 Cleanroom 的现代能力，可以考虑单独版本：

```text
openysm-legacy-1.12.2-cleanroom.jar
```

该版本可以考虑：

```text
Java 21 / Java 25
Cleanroom 专属开发环境
Cleanroom 专属 Gradle / RFG 路线
Cleanroom 内置 Mixin
更现代的依赖管理
更激进的渲染优化
```

但这会带来额外维护成本：

```text
两个构建目标
两个测试矩阵
两个 bug 复现环境
两个兼容策略
两个发布渠道
```

因此只有在普通 Forge 版稳定后才建议做。

---

## 十二、建议加入迁移主计划的补充段

可以把下面这段加入 `PORTING_1.12.2.md`：

```markdown
## Cleanroom Loader 兼容策略

OpenYSM Legacy 第一阶段仍以标准 Forge 1.12.2 模组为主，不直接依赖 Cleanroom API。

### 原则

- 编译目标保持 Java 8。
- 不使用 Cleanroom-only API。
- 不把 Cleanroom 作为唯一运行环境。
- Cleanroom 作为重点兼容测试环境。
- 第一阶段优先使用 Forge 标准事件，暂缓 Mixin / Coremod。
- 渲染、GeckoLib、OptiFine / Vintagium、皮肤模组、多人与资源同步作为重点兼容对象。

### 必测组合

- Forge 1.12.2 + Java 8
- Forge 1.12.2 + Java 8 + GeckoLib
- Forge 1.12.2 + Java 8 + 多人服务器
- Cleanroom + 当前推荐 Java 版本
- Cleanroom + 当前推荐 Java 版本 + GeckoLib
- Cleanroom + 当前推荐 Java 版本 + 多人服务器

### 建议扩展测试

- Forge 1.12.2 + OptiFine
- Forge 1.12.2 + CustomSkinLoader
- Cleanroom + OptiFine
- Cleanroom + Vintagium
- Cleanroom + CustomSkinLoader
- Cleanroom + GeckoLib + OptiFine
- Cleanroom + GeckoLib + Vintagium

### 风险点

- LWJGL3 下 OpenGL 状态污染
- 新 Java 下反射、Unsafe、ClassLoader 行为差异
- MixinBooter 与 Cleanroom 内置 Mixin 冲突
- GeckoLib 1.12.2 行为差异
- OptiFine / Vintagium 渲染管线冲突
- shader 环境下半透明、护甲、披风与第一人称手臂异常
```

---

## 十三、执行顺序

推荐执行顺序：

```text
1. Forge 1.12.2 启动
2. Forge 1.12.2 静态玩家模型渲染
3. Forge 1.12.2 基础动画
4. Forge 1.12.2 多人同步
5. Forge 1.12.2 + GeckoLib 最小闭环
6. Cleanroom 启动
7. Cleanroom 静态玩家模型渲染
8. Cleanroom 基础动画
9. Cleanroom 多人同步
10. Cleanroom + GeckoLib
11. Cleanroom + OptiFine
12. Cleanroom + Vintagium
13. Cleanroom 专属优化
```

---

## 十四、最终建议

OpenYSM Legacy 的 Cleanroom 兼容策略应为：

```text
主目标：
  标准 Forge 1.12.2 可运行

兼容目标：
  Cleanroom Loader 可运行

暂不推荐：
  Cleanroom-only
  Java 21-only / Java 25-only
  Cleanroom API 强依赖
  第一版启用 native renderer
  第一版依赖 Mixin / Coremod 完成核心功能
```

最终结论：

> 这个计划的主线是科学的，但需要更工程化地分阶段。  
> 第一阶段应发布标准 Forge 1.12.2 jar，Java 8 target，不依赖 Cleanroom-only API。  
> Cleanroom 应作为 P0 兼容目标测试，但 Cleanroom-only 版本应推迟到标准 Forge 版稳定之后。  
> Java 测试矩阵应以当前 Cleanroom 推荐 Java 版本为主，而不是把 Java 17 / 21 / 25 平级列为必测。  
> 渲染兼容应以手动 OpenGL 状态恢复和降级配置为主，不应默认依赖过重的全局状态保护。  
> Mixin / Coremod 应尽量后置，并承认启动期注入失败未必能运行时降级。
