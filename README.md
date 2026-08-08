# MapPrinter

## 📎 Minecraft mod to create custom in-game images

- _`Currently only supports Minecraft version 1.21.11`_
- _`Supported languages: 🇬🇧 English, 🇫🇷 French, 🇩🇪 German, 🇪🇸 Spanish, 🇮🇹 Italian, 🇵🇱 Polish, 🇷🇺 Russian, 🇺🇦 Ukrainian`_

## Author

- 👤 [**Baptiste5403**](https://github.com/baptiste5403)

---

<details open="open">
  <summary><h2 style="display: inline-block">Table of contents</h2></summary>
  <ol>
    <li>
      <a href="#about-the-project">About the project</a>
      <ul>
        <li><a href="#how-it-works">How it works</a></li>
      </ul>
    </li>
    <li>
      <a href="#prerequisites">Prerequisites</a>
      <ul>
        <li><a href="#system-requirements">System requirements</a></li>
        <li><a href="#installation-and-building">Installation and building</a></li>
      </ul>
    </li>
    <li>
      <a href="#technologies-used">Technologies used</a>
    </li>
  </ol>
</details>

<h2 id="about-the-project">About the project</h2>

<p align="center">
  <img src="src/main/resources/assets/mapprinter/icon.png" alt="MapPrinter Logo"/>
</p>

MapPrinter is a Minecraft client-side mod that allows players to quickly and easily create custom images in item frames in-game. It is particularly useful for servers where players have Operator (OP) permissions but do not have direct access to internal server files to manipulate NBT files.

> ⚠️ **Operator (OP) rights are required** on the server to use this mod, as it relies on commands to print the image block-by-block.

---

<h2 id="how-it-works">How it works</h2>

### 1. Toggle the map grid
Press the **G** key on your keyboard to toggle a red helper grid around you. This grid visualizes the exact boundaries of a Minecraft map, helping you align where your image will be built. You can disable the grid at any time by pressing **G** again.

<p align="center">
  <img src="src/main/resources/assets/mapprinter/images/2026-07-27_22.09.40.png"/>
</p>

### 2. Prepare the image and run the command
The core command of the mod is:
```text
/mapprinter <type> <source> <width> <height> [tick]
```

* **`type`**: must be either `local` or `url`.
  * **`local`**: place your image file in the `.minecraft/mapprinter` folder and rename the file with a simple name (e.g. `image.png`).
  * **`url`**: provide a direct link to the image enclosed in double quotes (e.g. `"https://minecraft.wiki/images/Minecraft_Twitter_logo.jpg"`).
* **`width`**: the number of horizontal maps for the image.
* **`height`**: the number of vertical maps for the image.
* **`tick`** (optional): the number of commands sent per tick (there are 20 ticks in a second). It defaults to `20`. This parameter is highly useful on multiplayer servers to avoid sending too many packets and getting kicked/banned. For example, on Hypixel SMP, a value of `20` might work, but it depends and can sometimes get you kicked, so if that happens, you can lower it down to `5`.

**Examples:**
```text
/mapprinter local image.png 4 3
/mapprinter url "https://minecraft.wiki/images/Minecraft_Twitter_logo.jpg" 2 2 15
```

> ⚠️ **Image size limit**: the maximum allowed size is **25 maps** total (e.g. 5x5 grid max). Your source image will be automatically resized to fit the specified `width` and `height` grid (each map is 128x128 blocks). It is highly recommended to pre-crop or resize your image to the correct aspect ratio before using the mod, otherwise the image may appear stretched or squished.

### 3. Preview and choose dithering algorithm
Once the command is executed and the image is loaded, press the **V** key on your keyboard to open the preview interface if desired. Here you can choose between two image rendering algorithms:
* **Floyd-Steinberg** (default): slower but offers high detail using dithering.
* **Pixel by pixel**: faster build speed but slightly less detailed.

> 💡 The best rendering algorithm depends entirely on the image you are printing; there is no single "best" algorithm. Each has its own strengths and weaknesses depending on the image colors, detail levels, and your preferred printing speed.

<p align="center">
  <img src="src/main/resources/assets/mapprinter/images/2026-07-27_22.12.54.png"/>
</p>

You can exit the preview screen by pressing **V** again or by clicking the **X** button.

### 4. Build/Print the image
Press the **B** key to start printing. The image is built at the absolute top of the map (Y=319). As soon as the first block is placed, MapPrinter automatically teleports you above the top-left corner of the build at height Y=320 so you can watch the build progress smoothly!

<p align="center">
  <img src="src/main/resources/assets/mapprinter/images/2026-07-27_22.15.16.png"/>
</p>

> 💡 For large images, if you get too far from ungenerated chunks, MapPrinter will display an action bar notification above your hotbar indicating pending commands waiting for chunk loading. Move closer to ungenerated areas to resume printing.

### 5. Automatic map generation and item allocation
Once the building structure is finished:

> ⚠️ **Inventory warning**: when map generation starts, your inventory is automatically cleared (`/clear @s`) to ensure there is enough free inventory space for the automatic map generation and item distribution! Make sure not to hold valuable items before starting.

MapPrinter automatically:
1. Clears your inventory and gives you the exact required items in your hotbar:
   - Slot 1: **Cartography Table** (1)
   - Slot 2: **Item Frames** (count = number of maps)
   - Slot 3: **Glass Panes** (count = number of maps)
   - Slot 4: **Empty Maps** (count = number of maps)
2. Teleports you sequentially to the center of each map section.
3. Activates the empty map, holds it in hand to discover 100% of the terrain, and automatically shift-clicks the generated map into your main inventory.

<p align="center">
  <img src="src/main/resources/assets/mapprinter/images/2026-08-08_22.23.09.png"/>
</p>

### 6. Lock the maps and clean the build
Place the provided **Cartography Table** down and put each filled map in the table with a **glass pane** to lock it, preventing the maps from resetting if the printed blocks in the sky are modified.

<p align="center">
  <img src="src/main/resources/assets/mapprinter/images/2026-08-08_22.24.51.png"/>
</p>

Once all maps are locked, press the **B** key again to delete the printed blocks from the sky, then mount your locked maps into the provided **Item Frames** on a wall to display your custom image!

<p align="center">
  <img src="src/main/resources/assets/mapprinter/images/2026-07-27_22.20.12.png"/>
</p>

---

<h2 id="prerequisites">Prerequisites</h2>

Requirements and steps to run this project.

<h3 id="system-requirements">System requirements</h3>

* **For players (to use the mod)**:
  * **Minecraft version**: `1.21.11`
  * **Fabric Loader**: required mod loader to run Fabric mods in your Minecraft launcher
    * 📥 [Install Fabric Loader](https://fabricmc.net/use/installer)
  * **Fabric API**: required essential library for Fabric mods (must be placed in your `.minecraft/mods` folder)
    * 📥 [Download Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api/files/all)
* **For developers (to build/compile the project)**:
  * **Java Development Kit (JDK 21)**: required to compile the Java code
    * 📥 [Install Eclipse Temurin JDK 21](https://adoptium.net/fr/temurin/releases?version=21&os=any&arch=any)

<h3 id="installation-and-building">Installation and building</h3>

1. Clone the repository to your personal machine using [Git](https://git-scm.com/downloads) or download the files manually (green arrow then "Download ZIP")
   ```bash
   git clone https://github.com/Baptiste5403/MapPrinter.git
   ```

2. Open your terminal and move into the project directory
   ```bash
   cd MapPrinter
   ```

3. Initialize the project (download Minecraft assets and generate source files)
   * **On Windows**:
     ```cmd
     .\gradlew genSources
     ```
   * **On Linux/macOS**:
     ```bash
     chmod +x gradlew
     ```
     ```bash
     ./gradlew genSources
     ```

4. Test and run the mod in a development Minecraft client
   * **On Windows**:
     ```cmd
     .\gradlew runClient
     ```
   * **On Linux/macOS**:
     ```bash
     ./gradlew runClient
     ```

5. Build the final mod jar file
   * **On Windows**:
     ```cmd
     .\gradlew build
     ```
   * **On Linux/macOS**:
     ```bash
     ./gradlew build
     ```

6. The built mod `.jar` file will be located in `build/libs/`. Move it to your `.minecraft/mods` directory to play!

---

<h2 id="technologies-used">Technologies used</h2>

| Languages / Frameworks | Applications / Tools |
| :--------------------: | :------------------: |
|    Java 21 (JDK 21)    |  Minecraft 1.21.11   |
|      Fabric Loader     |     Git / GitHub     |
|       Fabric API       |                      |
|         Gradle         |                      |