# 功能列表

## 活塞头加载(PistonBlockChunkLoader)
开启后，当该活塞/黏性活塞头产生活塞头的推出/拉回事件时，在创建推出/拉回事件的那一游戏刻为**活塞头方块所在区块**添加类型为"piston_block"的加载票，持续时间为60gt（3s）。
### 在任何维度，活塞上方有钻石矿时可以弱加载1x1的区块
### 在任何维度，活塞上方有红石矿时可以强加载1x1的区块
### 在地狱下方有基岩，后一格上方是红石火把时可以弱加载1x1的区块
### 当有3X3的弱加载区块的时候，最中心的区块会变成强加载区块
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet pistonBlockChunkLoader ture`
* 分类: `REMS` , `Survival`
> 如果不想使用地狱门加载链的话，此规则可作为替代方案。

## 更好的TNT合并(MergeTNTPro)
合并大量TNT以减小实体及爆炸带来的卡顿，能显著降低mspt

* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet mergeTNTPro true`
* 分类: `REMS`, `Feature`, `Survival`,`TNT`

## 重新引入POI传送(TeleportToPoiWithoutPortals)~~
重新添加传送至没有传送门方块的传送门POI的规则~~

* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet teleportToPoiWithoutPortals true`
* 分类: `REMS`, `Experimental`

## 末影珍珠加载(PearlTickets)
#### MC<1.21.5时存在
这个规则允许末影珍珠实体选择性地加载即将通过的区块，这样珍珠炮打出的珍珠就不会因为进入未加载区块而丢失。在1.14+中可以替代地狱门加载链使用。   
该mod相比于@gnembon/carpet-extra mod的enderPearlChunkLoading功能有显著的性能提升。  
(Minecraft>=1.21.2时开启后，可以显著提升珍珠炮的性能)
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet pearlTickets true`
* 分类: `REMS` , `Survival`

**移植自：**
SunnySlopes 的[PearlTickets](https://github.com/SunnySlopes/PearlTickets)

## 末影真实位置(PearlPosVelocity)
在开启末影珍珠加载(PearlTickets)的时候，珍珠只会显示第一gt的位置，查看不到珍珠的真实位置和速度，开启这个后，会在公屏显示出来。
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet pearlPosVelocity true`
* 分类: `REMS` , `Survival`

## 末地石农场(Endstonefram)
你可以像1.16一样建造末地石农场，这个规则可以让他工作
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet endstonefram true`
* 分类: `REMS` , `Experimental`

## 投掷物Raycast长度(ProjectileRaycastLength)
更改Raycast的距离。如果设置为0，将检查所有到达目的地的块。  
这减少了快速移动的延迟。在1.12中该值为200。
* 默认值: `0`
* 可选参数: `0`, `200`
* 开启方法: `/carpet ProjectileRaycastLength 200`
* 分类: `REMS` , `Survival`

**移植自：**[EpsilonSMP](https://github.com/EpsilonSMP/Epsilon-Carpet)

## 声音抑制器范围控制(SoundSuppressionRadius)
#### MC>1.19.4时存在
控制声音抑制器的监听范围半径，可输入一个正整数，原版默认为16格，最大不能超过64
* 默认值: `false`
* 可选参数: `8`,`16`,`32`
* 开启方法: `/carpet soundSuppressionRadius true`
* 分类: `REMS` , `Feature`

## 放置声音抑制器命令开关(Commandsetnoisesuppressor)
#### MC>1.19.4时存在
启用/setnoisesuppressor命令来放置声音抑制器
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet commandsetnoisesuppressor true`
* 分类: `REMS` , `CREATIVE`

## 比较器忽略来自下方的状态更新(ComparatorIgnoresStateUpdatesFromBelow)
#### MC>=1.20.2时存在
比较器会忽略来自下方的状态更新,意味着开启活板门不会破坏比较器
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet ComparatorIgnoresStateUpdatesFromBelow true`
* 分类: `REMS` , `Feature`

## 珍珠超传(PortalPearlWarp)
可以在某些特定的位置触发超传。  
开启后，位于超传坐标范围内的珍珠会跳过地狱门自身的跨维度传送，继续撞击黑曜石门框以触发超传。
下面是地狱门的位置，都是正正或者负负

| 地狱传送门位置（正中央)  |   主世界传送门位置（正中央)    |
|:-------------:|:------------------:|
|    915,915    | 29999600,29999600  |
|   7324,7324   |  3749942,3749942   |
|  58592,58592  |   468735,468735    |
| 468743,468743 |   58585,58585      |
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet PortalPearlWarp true`
* 分类: `REMS` , `Feature`

## 箱子矿车加载区块(ChestMinecartChunkLoader)
箱子矿车可以强加载1x1的区块持续2s,当箱子矿车的名字是Load时生效。
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet chestMinecartChunkLoader true`
* 分类: `REMS` , `Feature`

## 关闭末地折跃门冷却(disableEndGatewayCooldown)

同时关闭折跃门方块冷却和折跃门传送施加给实体的冷却。物品等实体离开一个折跃门后，可以立即进入另一个折跃门；进入折跃门时也会忽略已有的实体传送冷却。其他类型传送门的冷却判定保持原样。

* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet disableEndGatewayCooldown true`
* 分类: `REMS`, `Feature`, `Survival`

## 末地折跃门加载(EndGatewayChunkLoader)
#### MC<1.21时存在
当实体穿越末路之地折跃门时，目标区块会像下界传送门一样使目标区块获得3s的加载。
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet endGatewayChunkLoader true`
* 分类: `REMS` , `Survival`

## 计划刻催熟植物(ScheduledRandomTickPlants)
可以让计划刻事件触发以下所有植物的随机刻生长行为，用于恢复1.15版本的强制催熟特性。  
仙人掌、竹子、紫颂花、甘蔗、海带、缠怨藤、垂泪藤
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet scheduledRandomTickPlants true`
* 分类: `REMS` , `Feature`,`Survival`

**移植自：**[OhMyVanillaMinecraft](https://github.com/hit-mc/OhMyVanillaMinecraft)

## 保持实体更新(KeepWorldTickUpdate)
在服务器当前维度没有玩家的300tick后，Minecraft会停止实体相关的更新，这条规则会绕过这个限制。
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet keepWorldTickUpdate true`
* 分类: `REMS` , `Feature`

## 禁止蝙蝠生成(DisableBatCanSpawn)
阻止蝙蝠自然生成
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet disableBatCanSpawn true`
* 分类: `REMS` , `Feature`

## 仙人掌扳手音效(CactusWrenchSound)
使用仙人掌扳手时播放 'BLOCK_DISPENSER_LAUNCH' 音效
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet cactusWrenchSound true`
* 分类: `REMS` , `Survival` ,`Creative`

## 禁止传送门更新(DisablePortalUpdate)
下界传送门方块收到方块更新后不会做出反应
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet disablePortalUpdate true`
* 分类: `REMS` , `Survival` ,`Experimental`

## 重新引入拌线骗特性(StringDupeReintroduced)
#### MC>1.21.2时存在
重新引入拌线骗特性，可以通过此规则来继续使用刷线机
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet stringDupeReintroduced true`
* 分类: `REMS` , `Survival` ,`Experimental`

## 共享打折(SharedVillagerDiscounts)
玩家将僵尸村民治疗为村民后的获得的折扣将共享给所有玩家
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet sharedVillagerDiscounts true`
* 分类: `REMS` , `Survival`,`Feature`

## 命令告示牌(SignCommand)
玩家右键单击标牌，执行标牌上的命令  
在告示牌以/开头（只允许say tick和player）
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet SignCommand true`
* 分类: `REMS` , `Survival`

## 告示牌允许指令列表(SignAllowedCommands)
设置在告示牌上允许使用的指令的列表，使用逗号分隔，例如: say,tick,player
* 默认值: `false`
* 可选参数: `false`, `say`, `player,tick`, `say,player,tick`
* 开启方法: `/carpet SignCommand XXX`
* 分类: `REMS` , `Survival`

## 末影珍珠加载(Enderpearlloadchunk)
这个末影珍珠加载是从1.21.2移植下来的。十分好用
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet enderpearlloadchunk true`
* 分类: `REMS` , `FEATURE`

## 珍珠加载时间(Pearltime)
这个规则可以控制珍珠在大于20m/gt后多少gt被销毁
* 默认值: `40`
* 可选参数: `40`, `0`
* 开启方法: `/carpet pearltime true`
* 分类: `REMS` , `FEATURE`

## 物品分身(ItemShadowing)
重新引入1.16.5物品栏之间交换的逻辑
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet itemShadowing true`
* 分类: `REMS` , `Experimental`

**移植自：**[CrystalCarpetAddition](https://github.com/Crystal0404/CrystalCarpetAddition)

## 方块实体替换(Blockentityreplacement)
#### MC>=1.20.2时存在
允许方块实体的保存和替换，用于制作CCE和IAE
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet blockentityreplacement true`
* 分类: `REMS` , `ExperimentalL`

## 重载式刷铁机(Reloadrefreshirongolem)
你可以像1.14一样在末地建造重载式刷铁机，这个规则可以让他工作
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet reloadrefreshirongolem true`
* 分类: `REMS` , `survival`

## 恢复1.21.2-的投掷物移动顺序(Pre21ThrowableEntityMovement)
#### MC>=1.21.2时存在
恢复1.21.2-的投掷物移动顺序,你可以使用1.21.2-的珍珠炮
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet pre21ThrowableEntityMovement true`
* 分类: `REMS` , `Feature`

## 修复珍珠加载(Fixedpearlloading)
#### MC>=1.21.2时存在
修复了在高速下，末影珍珠会因为无法加载当前区块而卸载
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet fixedpearlloading true`
* 分类: `REMS` , `bugfix`

## 流商不消失(WanderingTraderNoDisappear)
名字是Load的流浪商人不会消失
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet wanderingTraderNoDisappear true`
* 分类: `REMS` , `feature`

## 珍珠不加载(Pearlnotloadingchunk)
珍珠不加载任何区块
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet pearlnotloadingchunk true`
* 分类: `REMS` , `feature`
* 
## 持久物品分身(DurableItemShadow)
重启后物品分身不消失
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet durableItemShadow true`
* 分类: `REMS` , `feature`
* 
## 重新引入羊驼复制(ReintroduceLlamaItemDuplicating)
重新引入1.14-1.15的羊驼物品复制
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet reintroduceLlamaItemDuplicating true`
* 分类: `REMS` , `feature`

## 生存模式OP编辑命令方块(OpInSurvivalCommandBlocks)
允许 OP 在生存模式下编辑命令方块
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet opInSurvivalCommandBlocks true`
* 分类: `REMS` , `feature`

## 引入高版本投掷物运动(IntroduceHighVersionThrowableEntityMovement)
引入1.21.2+版本的投掷物运动逻辑
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet introduceHighVersionThrowableEntityMovement true`
* 分类: `REMS` , `feature`

## 无感珍珠加载(NoSensationPearlLoad)
珍珠的 X 或 Z 方向速度绝对值首次超过 300 时开始记录轨迹，并利用高度图跳过部分方块射线检测。接近地面时检测可命中的实体；整段轨迹高于沿途最高方块约 4 格时，只检测已加载的激活 TNT。记录和回放都以珍珠本 tick 飞过的线段和 TNT 当时的碰撞箱判断拦截。回放到缓存终点后恢复正常飞行，若未命中则继续记录。
使用 `/clearPearlTrail` 清除当前内存中的轨迹缓存，命令会显示清除的条数。清除时已在记录或回放的珍珠停止使用旧轨迹；尚未达到记录速度的珍珠，之后被加速时仍可开始记录。
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet noSensationPearlLoad true`
* 分类: `REMS` , `feature`

## 禁用AI的实体类型(DisableAIEntitities)
设置移除任意AI的实体列表，使用逗号分隔，例如: zombie,piglin
* 默认值: `false`
* 可选参数: `false`, `zombie`, `creeper`, `zombie,skeleton`
* 开启方法: `/carpet disableAIEntitities XXX`
* 分类: `REMS` , `feature`

## 禁用AI的类别(DisableAiGoals)
选择要删除的 AI 功能 如: move, attack, look
* 默认值: `false`
* 可选参数: `false`, `move`, `attack`, `move,attack,shoot`, `all`
* 开启方法: `/carpet disableAiGoals XXX`
* 分类: `REMS` , `feature`

## 炽足兽去死(Stridergodie)
让炽足兽在地狱170高以上无法生成
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet stridergodie true`
* 分类: `REMS` , `Survival`

## 清理假玩家网络队列(FlushFakePlayerNetworkQueue)
每分钟清空假玩家底层EmbeddedChannel中积压的出站数据包以释放堆内存
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet flushFakePlayerNetworkQueue true`
* 分类: `REMS` , `Bugfix`

## 发射器可以发射矛(DispenserSpearCharge)
发射器可以使用长矛攻击面前的实体
#### MC>=1.21.11时存在
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet dispenserSpearCharge true`
* 分类: `REMS` , `Experimental`

## 引入绊线删除平台(AllowTripwirePlatformDeletion)
允许玩家利用绊线的异常状态来中断末地黑曜石出生平台的生成，从而删除平台
* 默认值: `false`
* 可选参数: `true`, `false`
* 开启方法: `/carpet allowTripwirePlatformDeletion true`
* 分类: `REMS` , `feature`

## 命令方块白名单(CommandBlockWhitelist)
通过后台可以开启与关闭命令方块白名单，禁止某些存在拥有op的人乱使用命令方块。
* 开启方法: `/cbwhitelist open`
* 关闭方法: `/cbwhitelist close`
* 添加白名单方法: `/cbwhitelist add XXX`
* 删除白名单方法: `/cbwhitelist remove XXX`

## 宠物抓取(petCapture)
使用铁砧将末影之眼命名为 `收服之眼` 或 `Capture Eye`（英文不区分大小写），右键发射投射物。每次命中符合条件的生物有 25% 概率收服；允许普通敌对生物、凋灵和末影龙，不允许玩家、其他玩家的宠物以及正在骑乘或载客的生物。未命中或收服失败也会消耗一颗眼，创造模式除外。客户端和服务端均需安装模组。
收服成功后，宠物蛋会进入主人的背包。背包已满时，蛋掉落在生物所在的位置。首次收服时，蛋名根据 Carpet 的 `language` 设置显示为 `宠物：官方名称` 或 `Pet: Official Name`；生物有命名牌名称时使用该名称。之后收回宠物也沿用它当前的命名牌名称，否则使用官方名称。蛋保存原生物 UUID、主人、生命值、名称、装备和其他存档数据。
只有主人能右键方块释放宠物，位置必须有足够空间（Boss 尤其需要大空间）。召唤成功消耗蛋，包括创造模式；失败保留蛋。不能用宠物蛋修改刷怪笼、生成幼崽或让发射器直接生成生物。主人和停留状态会存档；关闭规则会阻止收服和释放，但已释放的宠物仍保持忠诚。
宠物活动时每 200 游戏刻（正常速度下 10 秒）自动恢复 1 点生命值（半颗心）。主人手持鞍右键可骑乘宠物（不消耗鞍）；方向键控制移动，空格跳跃，潜行下骑。飞行宠物可用视角和空格控制高度。宠物不会主动攻击。空手右键切换跟随或停留，潜行时空手右键可直接收回宠物，背包已满时蛋掉落在原地。处于跟随状态且正在更新的宠物会尝试跨维度跟随主人。同维度的普通宠物距离主人至少 12 格时会尝试传送。宠物停留、骑乘、载客或附近缺少安全落脚点时，自动传送会暂停。

收服嘎枝后，宠物脱离嘎枝之心。原心脏在该宠物占用名额期间暂停生成守护者，宠物死亡或解绑后恢复原版生成条件。

开启规则后，以下命令仅管理自己的收服宠物，UUID 支持 Tab 补全。

* `/pet list` 显示种类、UUID、当前位置或最后记录的区块，以及宠物蛋状态和总名额。
* `/pet recall <UUID>` 将宠物召回身边并切换为跟随。若区块已卸载，服务器会临时加载记录的区块寻找原实体。每位玩家同时可以进行一次区块查找，最多等待 100 游戏刻。
* `/pet unbind <UUID>` 解除归属并释放名额。卸载的实体在下次加载时解除归属。**解绑会使宠物蛋和备份失效**，想保留实体时请先召回再解绑。

新收服或收回的宠物蛋会在世界的 `data/rems_pet_capture.json` 中保存备份。丢失宠物蛋后仍可召回，成功后旧蛋失效。旧版记录缺少备份和位置时，请将旧蛋放入背包或让原实体加载，再召回。若两者都找不到，可解绑清理旧记录。

开启 `/carpet commandpetOwnerTransfer true`，主人执行 `/petTransfer <宠物UUID> <目标玩家>` 即可转让这些宠物。需要先释放宠物，不能直接转让手中的蛋。

* 默认值：`false`
* 可选参数：`true`, `false`
* 开启方法：`/carpet petCapture true`
* 分类：`REMS`, `Feature`, `Survival`

## 每种宠物数量上限 (petCaptureLimit)
每位玩家按种类分别计数。设为 `3` 时，每人最多拥有 3 只僵尸、3 只骷髅等。已释放宠物和宠物蛋共用名额，同一 UUID 只计一次。宠物死亡、被永久移除或解绑时释放名额。区块卸载、下线、跨维度、丢失蛋或关闭规则时保留名额。原版驯养的生物只有被收服后才计数。

收服和转让会同时检查接收者的每种上限和总上限。降低上限后，已有宠物仍可收回和放出。登记文件损坏或读写失败时，服务器会阻止新增登记或转让。

* 默认值：`0`（不限）
* 可选参数：任意非负整数，例如 `0`, `3`, `4`
* 设置方法：`/carpet petCaptureLimit 3`
* 分类：`REMS`, `Feature`, `Survival`

## 宠物收服总上限 (petCaptureTotalLimit)

每位玩家所有种类的宠物共用总名额。例如每种上限为 `3`、总上限为 `5` 时，同时拥有 3 只僵尸和 2 只骷髅就会达到总上限。

* 默认值：`0`（不限）
* 可选参数：任意非负整数
* 设置方法：`/carpet petCaptureTotalLimit 5`
* 分类：`REMS`, `Feature`, `Survival`

## 负数物品栈 (negativeItemStacks)
重新实现[旧版教程](https://www.bilibili.com/video/BV1Cs411S7ss/)中的零数量物品和投掷器复制效果，并非完整回退旧版物品系统。
客户端与服务端均需安装本模组。打开装有物品的箱子，在箱子被 TNT 炸毁或被其他玩家破坏后的 6 个游戏刻内（正常刻速下 0.3 秒），用普通点击或数字键取出物品，即可取得零数量物品。
* 默认值：`false`
* 可选参数：`true`, `false`
* 开启方法：`/carpet negativeItemStacks true`
* 分类：`REMS`, `Experimental`

## 漏斗计数器物品白名单（hopperCounterWhitelist）

仅显示各颜色白名单内物品的计数和效率，其余物品继续记录并可点击展开。默认关闭。使用 `/counter [颜色] whitelist add <物品,物品>`，省略颜色默认白色；颜色使用英文名，物品使用 ID，多个物品用英文逗号分隔。空白名单保持显示全部物品。

* 默认值：`false`
* 开启：`/carpet hopperCounterWhitelist true`
* 分类：`REMS`、`feature`、`survival`

## 漏斗计数器白名单物品进入提醒（hopperCounterWhitelistNotify）

白名单物品首次经过对应颜色的计数器时广播时间、维度、漏斗坐标、物品及计数器记录时长。每种物品每个颜色提醒一次，重置计数器后重新触发。需要开启 `hopperCounterWhitelist`。

* 默认值：`false`
* 开启：`/carpet hopperCounterWhitelistNotify true`
* 分类：`REMS`、`feature`、`survival`

## 漏斗计数器白名单物品进入冻结游戏（hopperCounterWhitelistFreeze）

首次进入提醒触发时冻结游戏，并在提醒后注明“游戏已冻结”。需先开启 `hopperCounterWhitelistNotify`，否则拒绝开启并给出提示。

* 默认值：`false`
* 开启：`/carpet hopperCounterWhitelistFreeze true`
* 分类：`REMS`、`feature`、`survival`
* 恢复：`/tick unfreeze`；1.20.1 使用 `/tick freeze`。
