#!/bin/bash
set -e

echo "=== Building Sticky Notes.app ==="
echo ""

# Check for Java
if ! command -v javac &> /dev/null; then
    echo "Error: javac not found. Install JDK with: brew install openjdk"
    exit 1
fi

# Clean previous builds
rm -rf build
rm -rf "Sticky Notes.app"

# Create build directory
mkdir -p build

# Compile
echo "1. Compiling..."
javac -d build $(find src -name "*.java")

# Create JAR
echo "2. Creating JAR..."
jar --create --file build/stickynotes.jar --main-class com.stickynotes.Main -C build .

# Generate icon
echo "3. Generating icon..."
java -cp build com.stickynotes.IconGenerator
mv icon.png build/

# Create .icns
echo "4. Creating .icns..."
mkdir -p build/icon.iconset
sips -z 16 16 build/icon.png --out build/icon.iconset/icon_16x16.png 2>/dev/null
sips -z 32 32 build/icon.png --out build/icon.iconset/icon_32x32.png 2>/dev/null
sips -z 128 128 build/icon.png --out build/icon.iconset/icon_128x128.png 2>/dev/null
sips -z 256 256 build/icon.png --out build/icon.iconset/icon_256x256.png 2>/dev/null
sips -z 512 512 build/icon.png --out build/icon.iconset/icon_512x512.png 2>/dev/null
iconutil -c icns build/icon.iconset -o build/StickyNotes.icns
rm -rf build/icon.iconset

# Create .app structure
echo "5. Creating app bundle..."
APP="Sticky Notes.app"
mkdir -p "$APP/Contents/MacOS"
mkdir -p "$APP/Contents/Resources"

# Copy resources
cp build/stickynotes.jar "$APP/Contents/Resources/"
cp build/StickyNotes.icns "$APP/Contents/Resources/"

# Create Info.plist
cat > "$APP/Contents/Info.plist" << 'PLIST'
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>CFBundleName</key>
    <string>Sticky Notes</string>
    <key>CFBundleDisplayName</key>
    <string>Sticky Notes</string>
    <key>CFBundleIdentifier</key>
    <string>com.stickynotes.app</string>
    <key>CFBundleVersion</key>
    <string>1.0.0</string>
    <key>CFBundleShortVersionString</key>
    <string>1.0.0</string>
    <key>CFBundlePackageType</key>
    <string>APPL</string>
    <key>CFBundleExecutable</key>
    <string>launcher</string>
    <key>CFBundleIconFile</key>
    <string>StickyNotes</string>
    <key>LSMinimumSystemVersion</key>
    <string>10.13</string>
    <key>NSHighResolutionCapable</key>
    <true/>
    <key>LSUIElement</key>
    <false/>
</dict>
</plist>
PLIST

# Create launcher script
cat > "$APP/Contents/MacOS/launcher" << 'LAUNCHER'
#!/bin/bash
DIR="$(cd "$(dirname "$0")" && pwd)"
exec java -jar "$DIR/../Resources/stickynotes.jar"
LAUNCHER

chmod +x "$APP/Contents/MacOS/launcher"

# Clean up build directory
rm -rf build

echo ""
echo "=== Done! ==="
echo ""
echo "Created: Sticky Notes.app"
echo ""
echo "To install:"
echo "  1. Drag 'Sticky Notes.app' to your Applications folder"
echo "  2. Double-click to run"
echo ""
