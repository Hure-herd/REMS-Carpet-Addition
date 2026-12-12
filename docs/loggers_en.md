# Logger

## Netherportal_POI_Display
`/log displaypoi`  
Displaying POI by rendering a glass on POI
<div align="center"> 
<img src="./img/loggers/log_poi.png" width="400px">
</div>  

Attributes:
- Default option: `portal`
- Suggested options: `village`, `portal`, `bee_home`, `full`

## Check_chunkloading_Status
`/log loadedChunks`  
A HUD Logger
Displays the chunk loading status of a specified/all dimensions within the entire game world.
<div align="center"> 
<img src="./img/loggers/log_loadChunks-us.png" width="800px">
</div>  

From left to right are::`All Worlds`,`Overworld`,`Nether`,`End`  

The number on the left represents the number of strongly loaded blocks, and the number on the right represents the total number of weakly loaded and strongly loaded blocks combined.

Attributes:
- Default option: `brief`
- Suggested options: `brief`, `overworld`, `nether`, `end`, `full`

## Autosave countdown

`/log autosave`

A HUD logger that displays the time remaining until the next automatic save in the Tab player list. Example:

```text
Autosave: 4:59 (5980 gt)
```

`4:59` means 4 minutes and 59 seconds remaining; `5980 gt` means 5980 game ticks remaining. Time is calculated using the server's configured tick rate, so the actual wait may be longer when the server is lagging. When saving is disabled in every dimension, the logger displays `Autosave: disabled`.

Run `/log autosave` again to unsubscribe.

Attributes:

- No options required.
