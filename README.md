# BlockEntity Ray

A client-side Fabric mod that shows which entities are in the space where you want to place a block.

mod ฝั่ง client ที่บอกว่ามี entity อะไรขวางช่องที่จะวางบล็อก ([อ่านภาษาไทย](#ภาษาไทย))

## Features

- Press `F12` to turn the overlay on or off. You can change the key in Controls
- A green box marks the space where the block would go
- A list in the bottom-left corner names every entity in that space and counts them
- While the overlay is on, placing, breaking, using and opening the inventory are blocked, so you cannot do anything by accident

## Versions

| Version | Minecraft | Fabric Loader | Fabric API | Java |
|---|---|---|---|---|
| [2.0.0](https://github.com/dioxygen11/blockentity-ray/releases/tag/v2.0.0-mc1.20.1) (latest) | 1.20.1 | 0.16.14 or newer | Required | 17 or newer |
| [2.0.0](https://github.com/dioxygen11/blockentity-ray/releases/tag/v2.0.0-mc1.21.11) | 1.21.11 | 0.18.1 or newer | Required | 21 or newer |

Pick the file that matches your Minecraft version. See [CHANGELOG.md](CHANGELOG.md) for what changed.

## Install

**Where it goes:** Client. The server does not need it.

1. Install [Fabric Loader](https://fabricmc.net/use/).
2. Download the `.jar` for your Minecraft version from [Releases](https://github.com/dioxygen11/blockentity-ray/releases) and put it in the `mods` folder. Do not use the file ending in `-sources.jar`.
3. Put [Fabric API](https://modrinth.com/mod/fabric-api) for the same Minecraft version in the `mods` folder.

## Known issues

- The 1.20.1 build compiles, but has no record of being tested in game
- `F12` can clash with the Steam screenshot key
- The category name in Controls shows as a raw translation key

## Build from source

You need JDK 17.

```bash
./gradlew build
```

The mod is written to `build/libs/`.

Development notes are in [STATUS.md](STATUS.md) (Thai).

## ภาษาไทย

mod ฝั่ง client ที่บอกว่ามี entity อะไรขวางช่องที่จะวางบล็อก

- กด `F12` เปิด/ปิด เปลี่ยนปุ่มได้ในหน้า Controls
- กรอบสีเขียวแสดงช่องที่บล็อกจะถูกวาง
- มุมซ้ายล่างบอกชื่อและจำนวน entity ในช่องนั้น
- ระหว่างเปิดอยู่จะวาง ทุบ ใช้ของ หรือเปิดกระเป๋าไม่ได้ เพื่อกันกดพลาด

**วิธีลง:** ลง Fabric Loader แล้วโหลดไฟล์ `.jar` ที่ตรงกับเวอร์ชัน Minecraft จาก [Releases](https://github.com/dioxygen11/blockentity-ray/releases) ไปใส่ในโฟลเดอร์ `mods` พร้อม Fabric API ข้อจำกัดและแผนพัฒนาอยู่ใน [STATUS.md](STATUS.md)

## License

[CC0 1.0](LICENSE)
