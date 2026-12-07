# TorosamyWife

> 给你的服务器加一位会跟着你到处跑、还会陪你说话的「老婆」。

TorosamyWife 是一款 Paper 服务端插件，玩家可以召唤一位专属于自己的「老婆」（人偶 NPC）。她会用固定皮肤出现，自动跟随主人翻山越岭：你走她就走、你飞她也会飞，累了还会用动作栏对你撒娇说话，并配上可爱的音效。

## 功能特色

- **专属老婆**：每位老婆都有自己的皮肤、头顶称号和主人，只有主人才能召唤。
- **真正会走路**：不是生硬地瞬移到你身边，而是迈步跟在你后面，遇到一格高的台阶会自己跳上去。
- **上天入地**：主人飞行、使用鞘翅滑翔或高度差较大时，她也能跟着升降，不会掉队。
- **会撒娇**：每隔一段时间在动作栏（ActionBar）说一句随机台词，并播放音效。
- **不会添乱**：召唤出的人偶无敌、不碰撞、不可被推动，不影响正常游戏。
- **自动收拾**：玩家退出、死亡、重生或切换世界时自动遣散，避免残留实体。

## 环境要求

- **服务端**：Paper（需要支持人偶 `Mannequin` 实体，即 1.21.9 及以上版本）
- **前置插件**：[TorosamyCore](https://github.com/ToroSamy/TorosamyCore)

## 安装方法

1. 下载 [TorosamyCore](https://github.com/ToroSamy/TorosamyCore) 与本插件。
2. 将两个插件的 `.jar` 一起放入服务端的 `plugins` 文件夹。
3. 重启服务器，插件会自动生成 `config.yml`、`lang.yml` 与 `wives` 配置文件夹。
4. 按需修改配置后，使用 `/wifeadmin reload` 或重启服务器生效。

## 快速上手

1. 在 `plugins/TorosamyWife/wives/` 中准备好属于你的老婆配置文件（参考[添加老婆](#添加老婆)），并确保 `owner-name` 填的是你的游戏名。
2. 进入游戏，输入 `/wife summon <老婆名字>`，例如：

   ```
   /wife summon 龙猫
   ```

3. 她会出现在你身边并开始跟随。想让她离开时，输入 `/wife dismiss`。

## 命令与权限

| 命令 | 说明 | 权限 |
| --- | --- | --- |
| `/wife summon <名字>` | 召唤属于自己的老婆 | `torosamywife.summon` |
| `/wife dismiss` | 遣散自己的老婆 | `torosamywife.dismiss` |
| `/wifeadmin reload` | 重载插件配置 | `torosamywife.reload` |
| `/wifeadmin play <音效>` | 播放指定音效（用于测试音效是否可用） | `torosamywife.admin.play` |
| `/wifeadmin dismiss` | 强制遣散全服所有老婆 | `torosamywife.admin.dismiss` |

> 权限可使用 LuckPerms 等权限插件分配；默认情况下 OP 拥有全部权限。

## 配置文件

### config.yml

```yml
# 禁止召唤老婆的世界
disable-summon-world:
  - lobby
  - world_the_end
  - world_nether
# 说话音效的音量
volume: 1
# 说话音效的音调
pitch: 1
# 兜底距离：正常情况下老婆会自己走过来，只有拉开这么远（例如走丢/被卡住）才会直接传送
teleport-distance: 16
# 与主人保持的距离
stop-distance: 3
# 跟随速度，1 约等于每秒 5.6 格（玩家疾跑速度）
move-speed: 1
```

| 配置项 | 说明 |
| --- | --- |
| `disable-summon-world` | 列表中的世界不允许召唤老婆，请改成你服务器的实际世界名 |
| `volume` / `pitch` | 老婆说话音效的音量与音调 |
| `teleport-distance` | 距离主人超过该格数时直接传送到主人身边（防止走丢） |
| `stop-distance` | 跟随时与主人保持的距离，太近会停下来看着你 |
| `move-speed` | 跟随速度倍数，1 大约等于玩家疾跑速度 |

### lang.yml

所有提示消息都保存在这里，可自由修改颜色与文字，例如：

```yml
summon-success: "&b[服务器娘]&a召唤成功"
not-owner: "&b[服务器娘]&c他 / 她的主人不是你"
summon-disable-world: "&b[服务器娘]&c当前世界禁止召唤"
```

## 添加老婆

在 `plugins/TorosamyWife/wives/` 中新建一个 `.yml` 文件（文件名随意，建议使用老婆名字），内容示例如下：

```yml
# 老婆名字，也是 /wife summon 时输入的名字
name: 龙猫
# 主人的游戏名，只有该玩家可以召唤
owner-name: yweiyang
# 皮肤数据（textures value 与 signature）
value: "ewogICJ0aW1lc3RhbXAiIDog..."
signature: "Bf3eo70ZUVUNPVk6..."
# 头顶显示的名字，支持颜色代码
display-name: "&a卡哇伊龙猫酱"
# 每隔多少秒尝试说一句话
speak-gap-seconds: 40
# 是否随机挑选台词（false 则按顺序循环）
random-speak: true
# 台词列表
messages:
  ciaolima:
    # 说话内容，支持颜色代码
    message: "<aqua>卡哇伊龙猫酱: &eciaolima"
    # 说话时播放的音效（原版音效名或资源包音效名）
    sound: "temp"
    # 台词在动作栏停留的秒数
    hover-seconds: 10
    # 台词顺序，数字越小越靠前，可自定义排序
    index: 0
  kfc:
    message: "<aqua>卡哇伊龙猫酱: &evivo 50"
    sound: "temp"
    hover-seconds: 10
    index: 1
```

字段说明：

| 字段 | 说明 |
| --- | --- |
| `name` | 老婆名字，`/wife summon <名字>` 使用的就是它 |
| `owner-name` | 主人游戏名，召唤者名字必须完全一致 |
| `value` / `signature` | 皮肤数据，可从 Minecraft 皮肤查询网站获取 |
| `display-name` | 头顶显示称号，支持 `&` 颜色代码 |
| `speak-gap-seconds` | 两句台词之间的间隔秒数 |
| `random-speak` | `true` 随机说台词，`false` 按 `index` 顺序循环 |
| `messages` | 台词集合，每条可单独设置内容、音效与停留时间 |
| `messages.*.sound` | 音效名，可先用 `/wifeadmin play <音效>` 测试 |
| `messages.*.index` | 台词顺序，允许不连续 |

修改完成后执行 `/wifeadmin reload`，即可召唤新的老婆。

## 使用小贴士

- 老婆与主人跨世界后会离队（自动遣散），到新世界重新 `/wife summon` 即可。
- 玩家退出、死亡、重生时老婆也会自动离开，重新召唤即可。
- 她不会挡住你、也不会受到伤害，放心带在身边。
- 台词音效不响时，先确认 `sound` 名称是否有效，可尝试原版音效名，例如 `entity.cat.ambient`。

## 常见问题

**召唤时提示「尚未查找到对应的老婆名字」？**
检查 `wives` 文件夹中的配置是否被正确加载，以及 `/wife summon` 输入的名字与配置里的 `name` 是否完全一致。

**提示「他 / 她的主人不是你」？**
该老婆配置中的 `owner-name` 与你的游戏名不一致，请修改配置或使用对应主人的账号。

**提示「当前世界禁止召唤」？**
当前世界在 `config.yml` 的 `disable-summon-world` 列表中，移除该世界或换一个世界召唤。

**老婆突然不见了？**
切换世界、死亡、重生、退出游戏或服务器重启都会自动遣散，重新召唤即可。

## 联系与反馈

- 官方网站：<https://www.bitlie.net>
- 项目仓库：[ToroSamy/TorosamyWife](https://github.com/ToroSamy/TorosamyWife)

## 开源协议

本项目采用 [GPL-3.0](./LICENSE) 协议开源。
