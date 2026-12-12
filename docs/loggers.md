# 记录器

## 地狱门POI
`/log displaypoi`  
通过在poi上渲染一个玻璃来显示POI  
<div align="center"> 
<img src="./img/loggers/log_poi.png" width="400px">
</div>  

属性:
- 默认选项: `portal`
- 参考选项: `village`, `portal`, `bee_home`, `full`

## 查看区块加载情况
`/log loadedChunks`  
一个 HUD 记录器
显示整个游戏世界里指定/全部维度的区块加载情况
<div align="center"> 
<img src="./img/loggers/log_loadChunks-zh.png" width="800x">
</div>  

从左到右分别是:`全部世界`,`主世界`,`地狱`,`末地`  
左侧数字代表强加载区块数量，右侧数字代表弱加载加上强加载的区块总数

属性:
- 默认选项: `brief`
- 参考选项: `brief`, `overworld`, `nether`, `end`, `full`

## 自动保存倒计时

`/log autosave`

一个 HUD 记录器，在 Tab 玩家列表中显示距离下次自动保存的剩余时间，例如：

```text
自动保存: 4:59 (5980 gt)
```

`4:59` 表示剩余 4 分 59 秒，`5980 gt` 表示剩余 5980 游戏刻。时间按服务器设定的 tick 速率换算，卡服时实际等待可能更长。所有维度均关闭保存时，显示“自动保存: 已关闭”。

再次执行 `/log autosave` 可取消订阅。

属性:

- 无需选项。
