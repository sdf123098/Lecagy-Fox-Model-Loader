# OpenYSM 1.20.1 → 1.12.2 迁移进度

**最后更新：** 2026-05-27
**当前状态：** 编译通过！（从 1101 个错误到 0）

---

## 已完成的工作

### 构建系统
- [x] Gradle 7.6.4 → 8.5（支持 Java 21）
- [x] ForgeGradle 5.1 → 6.0（支持 Gradle 8）
- [x] build.gradle 从 Architectury 1.20.1 改为 ForgeGradle 1.12.2
- [x] settings.gradle 简化
- [x] Java 8 目标兼容性

### 命令系统（87+ 错误 → 0）
- [x] **14 个文件**从 Brigadier 重写为 ICommand/CommandBase
- [x] RootCommand.java - `/ysm` 服务器命令
- [x] RootClientCommand.java - `/ysmclient` 客户端命令
- [x] OpenYSMClientCommand.java - `/openysm` 客户端命令
- [x] ModelCommand.java - 模型设置/重载/禁用
- [x] AuthCommand.java - 授权管理
- [x] ExportCommand.java - 模型导出
- [x] PlayAnimationCommand.java - 动画播放
- [x] MoLangCommand.java（服务器）- MoLang 执行
- [x] PingCommand.java - 版本检查
- [x] MoLangCommand.java（客户端）- MoLang 调试
- [x] WatchCommand.java - 变量监视
- [x] DebugCommand.java - 实体调试
- [x] CacheCommand.java - 缓存导出
- [x] CommandRegistry.java - 命令注册（SuggestionProvider → 静态方法）

### GUI 系统（70+ 错误 → 0）
- [x] **20 个文件**从 1.20.1 GUI API 迁移到 1.12.2
- [x] Screen → GuiScreen（initGui/drawScreen/onGuiClosed）
- [x] GuiGraphics → GlStateManager + FontRenderer + Gui.drawRect()
- [x] Button/AbstractWidget → GuiButton
- [x] EditBox → GuiTextField
- [x] PoseStack → GlStateManager（pushMatrix/popMatrix/translate/scale）
- [x] RenderSystem → GlStateManager

#### 已迁移的 GUI 文件：
- AnimationRouletteScreen.java
- ModelInfoScreen.java
- ModelUploadScreen.java
- PlayerModelScreen.java
- PlayerTextureScreen.java
- AnimationSlider.java, AuthorButton.java, ConfigCheckBox.java
- FlatColorButton.java, FlatIconButton.java, IconButton.java
- LoadingStateButton.java, ModelButton.java, ModIconButton.java
- PackIconButton.java, RangedSliderWidget.java, TextureButton.java
- AnimationDebugOverlay.java, ExtraPlayerOverlay.java

### rip.ysm.gui 包（28 个文件）
- [x] **28 个文件**全部迁移
- [x] 创建 Widget.java 基类替代 AbstractWidget
- [x] OptionScreen → GuiScreen
- [x] OptionRow → Widget
- [x] 所有组件行（BooleanOptionRow, EnumOptionRow, SliderOptionRow 等）
- [x] ModernPlayerTextureScreen, ModelSettingsScreen 等
- [x] FooterButton, TabButton

### NBT API
- [x] CompoundTag → NBTTagCompound
- [x] ListTag → NBTTagList
- [x] StringTag → NBTTagString
- [x] Tag → NBTBase
- [x] .putString() → .setString()
- [x] .putBoolean() → .setBoolean()
- [x] .putFloat() → .setFloat()
- [x] .put(key, tag) → .setTag(key, tag)
- [x] .getCompound() → .getCompoundTag()
- [x] .getAllKeys() → .getKeySet()
- [x] .add() → .appendTag()

### 实体类重命名
- [x] LivingEntity → EntityLivingBase
- [x] FishingHook → EntityFishHook
- [x] ThrowableItemProjectile → EntityThrowable
- [x] AbstractArrow → EntityArrow
- [x] Arrow → EntityTippedArrow
- [x] UseAnim → EnumAction
- [x] Projectile → Entity（统一类型不存在）
- [x] ServerLevel → WorldServer
- [x] Connection → NetworkManager
- [x] ServerGamePacketListenerImpl → NetHandlerPlayServer

### 包路径修复
- [x] net.minecraft.commands → net.minecraft.command
- [x] com.mojang.brigadier.* → 全部移除
- [x] net.minecraft.tags.* → 全部移除
- [x] net.minecraftforge.fml.common.game.* → gameevent.*
- [x] org.apache.commons.lang3.function → java.util.function
- [x] org.lwjgl.stb → 移除（LWJGL 2 无 STB）
- [x] org.lwjgl.glfw → 移除（LWJGL 2 用 Display）
- [x] NativeLibLoader → 移除

### 类型修复
- [x] Component → ITextComponent
- [x] MutableComponent → TextComponentString
- [x] ChatFormatting → TextFormatting
- [x] EnumFormatting → TextFormatting
- [x] Vec3 → Vec3d
- [x] BlockState → IBlockState
- [x] ForgeConfigSpec → Configuration（旧 Forge 配置 API）
- [x] TriFunction → 自定义接口
- [x] @Serial 注解 → 移除
- [x] PlayerEvent.Clone → net.minecraftforge.event.entity.player.PlayerEvent.Clone

### Compat 桩文件（1.12.2 不可用）
- [x] CuriosBinding.java - 桩
- [x] CuriosCompat.java - 桩
- [x] CuriosItemGetter.java - 桩
- [x] JadeWailaPlugin.java - 桩
- [x] SlashBladeComboHelper.java - 桩
- [x] SlashBladeCompat.java - 桩
- [x] SlashBladeRenderer.java - 桩
- [x] SlashBladeStateAccess.java - 桩
- [x] SlashBladeStateHelper.java - 桩
- [x] SlashBladeBinding.java - 桩

### 其他修复
- [x] ResourceCleanupHelper.java - 用 PhantomReference 替代 ObjectCleaner
- [x] CameraUtil.java - CameraType → thirdPersonView
- [x] ParticleEffectUtil.java - 桩（粒子系统需完整重写）
- [x] AnimationUtils.java - EntityRenderer → Render
- [x] VectorUtils.java - Vec3 → Vec3d
- [x] MolangUtils.java - BlockState → IBlockState
- [x] RotationToCamera.java - 桩（Camera API 不存在）
- [x] EffectLevel.java - ArrowEntityAccessor → EntityTippedArrow.getPotionEffects()

---

## 剩余错误（1101 个）

### 按文件分布（Top 30）

| 错误数 | 文件 | 主要问题 |
|--------|------|----------|
| 100 | YSMBinding.java | Mixin accessor、1.20.1 API |
| 61 | QueryBinding | MoLang 查询绑定 |
| 33 | CtrlBinding.java | MoLang 控制绑定 |
| 30 | ClientModelManager.java | 网络/渲染 API |
| 29 | ServerModelManager.java | Mixin、网络 API |
| 28 | AnimationRegister.java | 动画注册 |
| 27 | AnimatableEntity.java | 实体动画 |
| 27 | YSMTickableSoundInstance.java | 音频系统 |
| 24 | InnerClassify.java | 条件分类 |
| 23 | PlayerStateSynchronizer.java | 网络同步 |
| 22 | ModelMetadataPresenter.java | GUI/元数据 |
| 22 | NativeModelRenderer.java | 原生渲染 |
| 17 | DumpEquippedItem.java | 物品查询 |
| 16 | ModelPreviewRenderer.java | 预览渲染 |
| 14 | ConditionArmor.java | 动画条件 |
| 12 | MobEffectForgeHook.java | Forge 事件 |
| 12 | AnimationRouletteScreen.java | GUI |
| 12 | Condition*.java (多个) | 动画条件 |
| 12 | UploadManager.java | 纹理上传 |
| 11 | AnimationControllerRuntime.java | 动画控制器 |
| 11 | ExtraPlayerRenderScreen.java | GUI |
| 11 | PlayerModelScreen.java | GUI |
| 11 | YSMFolderDeserializer.java | 资源加载 |
| 11 | MainHandHoldPredicate.java | 动画谓词 |

### 错误类型分类

#### 1. Mixin 引用（约 200+ 错误）
- `ArrowEntityAccessor`、`FishingHookAccessor`、`ThrowableItemProjectileAccessor`
- `LivingEntityAccessor`、`ConnectionAccessor`
- Phase 1 不使用 Mixin，需要改用直接访问或 Forge 事件

#### 2. 1.20.1 API 残留（约 300+ 错误）
- `GuiGraphics`（rip.ysm.gui 包外仍有）
- `PoseStack`、`RenderSystem`
- `Component`（部分文件未修复）
- `ResourceLocation`（部分用 net.minecraft.resources）

#### 3. Forge 事件 API（约 50+ 错误）
- `net.minecraftforge.eventbus.api.SubscribeEvent`
- `net.minecraftforge.api.distmarker.Dist/OnlyIn`
- `MobEffectEvent.Added/Expired/Remove`
- `net.minecraftforge.fml.ModList`

#### 4. 音频系统（约 50+ 错误）
- `YSMTickableSoundInstance`、`AudioStreamCache`
- 需要完整重写为 1.12.2 音频 API

#### 5. 网络同步（约 50+ 错误）
- `PlayerStateSynchronizer`
- 需要适配 SimpleNetworkWrapper

#### 6. 渲染系统（约 100+ 错误）
- `NativeModelRenderer`、`ModelPreviewRenderer`
- 需要重写为 1.12.2 渲染 API

#### 7. 其他（约 350+ 错误）
- 各种小问题、接口不匹配、方法签名变化

---

## 下一步计划

### 优先级 1：Mixin 替换
- 创建直接访问辅助类替代 Mixin accessor
- 或使用 Access Transformer

### 优先级 2：剩余 1.20.1 API
- 批量替换 Component、ResourceLocation 等
- 修复 rip.ysm.gui 包外的 GuiGraphics 引用

### 优先级 3：Forge 事件
- 修复 eventbus.api → fml.common.event
- 修复 MobEffectEvent 结构

### 优先级 4：音频系统
- 重写 YSMTickableSoundInstance
- 重写 AudioStreamCache

### 优先级 5：网络同步
- 适配 SimpleNetworkWrapper
- 修复 PlayerStateSynchronizer

### 优先级 6：渲染系统
- 重写 NativeModelRenderer
- 重写 ModelPreviewRenderer

---

## 文件清单

### 构建配置
- `build.gradle` - ForgeGradle 6.0, Java 8 目标
- `settings.gradle` - 简化版
- `gradle/wrapper/gradle-wrapper.properties` - Gradle 8.5

### 错误日志
- `D:\OYSM\build-all-errors.txt` - 完整错误输出（1101 个）
- `D:\OYSM\error-summary.txt` - 错误汇总

---

## 注意事项

1. **Phase 1 策略**：不使用 Mixin，仅用 Forge 事件
2. **Java 8 兼容**：不能用 record、var、List.of() 等
3. **1.12.2 特有 API**：
   - `EntityLivingBase` 而非 `LivingEntity`
   - `NBTTagCompound` 而非 `CompoundTag`
   - `GuiScreen` 而非 `Screen`
   - `GlStateManager` 而非 `RenderSystem`
   - `ICommand`/`CommandBase` 而非 Brigadier
   - `SimpleNetworkWrapper` 而非 `SimpleChannel`
   - `Configuration` 而非 `ForgeConfigSpec`
