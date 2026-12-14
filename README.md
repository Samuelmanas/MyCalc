
# MyCalc

A modern calculator application built for **Android and iOS**, with a focus on simplicity, customisation, and a consistent user experience across platforms.

MyCalc brings essential calculator functionality together with personalised themes, colour customisation, and calculation history — all in a clean, intuitive interface.

---

## Platforms & Technologies

| Platform | Technology |
|---|---|
| Android | Kotlin, Jetpack Compose |
| iOS | Swift, SwiftUI |
| Development | Android Studio, Xcode |

## Features

- **Calculator:** Perform everyday arithmetic operations.
- **Calculation History:** Review previous calculations and manage your history.
- **Theme Customisation:** Personalise the app's appearance with different themes.
- **Colour Picker:** Choose custom colours to create your own look.
- **Persistent Preferences:** Retain saved appearance settings between sessions.
- **Platform-Native Experience:** Designed independently for Android and iOS.

## Screenshots

<p align="center">
  <img src="assets/Screenshots/IMG_0068.PNG" width="22%" />
  <img src="assets/Screenshots/IMG_0069.PNG" width="22%" />
  <img src="assets/Screenshots/IMG_0070.PNG" width="22%" />
  <img src="assets/Screenshots/IMG_0071.PNG" width="22%" />
</p>

---

## Repository Structure

```text
MyCalc/
│
├── android/                 # Android application
│
├── ios/                     # iOS application
│
├── assets/
│   ├── logo/                # Application logo
│   └── screenshots/         # App screenshots
│
├── .gitignore
├── LICENSE
└── README.md
```

## Getting Started

### Android

**Requirements**
- Android Studio
- Android SDK
- Kotlin support

**Steps**
1. Clone this repository.
2. Open the `android/` directory in Android Studio.
3. Allow Gradle to sync.
4. Select an emulator or connect an Android device.
5. Run the application.

### iOS

**Requirements**
- macOS
- Xcode
- iOS Simulator or a compatible iPhone

**Steps**
1. Clone this repository.
2. Open the `ios/` directory.
3. Open the `.xcodeproj` or `.xcworkspace` file in Xcode.
4. Select an iOS simulator or connected iPhone.
5. Build and run the application.

---

## Development

MyCalc maintains separate native implementations for Android and iOS rather than relying on a cross-platform framework.

This allows each version to use the tools, interface conventions, and capabilities of its respective platform.

## Roadmap

- [ ] Finalise Android and iOS repository setup
- [ ] Add application screenshots
- [ ] Add app icons and branding
- [ ] Explore home-screen widget support
- [ ] Continue UI and usability improvements

## Contributing

Suggestions, bug reports, and feedback are welcome. If you find an issue or have an idea for improvement, feel free to open an issue.

## License

See the `LICENSE` file for licensing and usage terms.

---

**MyCalc** — Simple calculations. Your style. 
