# Sticky Notes

A simple, persistent sticky notes app for macOS. Notes are saved as `.txt` files in `~/.stickynotes/`.

## Features

- Floating sticky notes on your desktop
- Auto-saves as you type
- Resize from any edge or corner
- Customizable note colors
- System tray menu for quick access
- Notes persist across restarts

## Requirements

- macOS 10.13+
- Java 17 or later

Install Java with Homebrew:

```bash
brew install openjdk
```

## Build & Install

1. Clone the repository:
   ```bash
   git clone https://github.com/YOUR_USERNAME/stickynotes.git
   cd stickynotes
   ```

2. Run the build script:
   ```bash
   chmod +x build.sh
   ./build.sh
   ```

   This will compile the code, generate the app icon, and create `Sticky Notes.app`.

3. Drag `Sticky Notes.app` to your Applications folder

4. Double-click to launch!

## Usage

- **Create a note**: Click the `+` button on any note, or use the system tray menu
- **Delete a note**: Click the `X` button (with confirmation)
- **Change color**: Click the circle button to open the color picker
- **Resize**: Drag any edge or corner
- **Move**: Drag the title bar

## Where are my notes stored?

Notes are saved as plain text files in `~/.stickynotes/`. Each note is a separate `.txt` file that you can view or edit with any text editor.

## License

MIT
