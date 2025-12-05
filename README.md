# Radius 📡
**Offline Peer-to-Peer Mesh Messenger for Android**

Radius is a modern, offline chat application that allows users to communicate without Internet or Wi-Fi. It utilizes the **Google Nearby Connections API** to create a local mesh network via Bluetooth, enabling real-time messaging and image sharing between devices in close proximity.

## 📱 Screenshots
*(You can upload screenshots here later!)*

## 🚀 Key Features
* **Offline Mesh Networking:** Connects automatically to nearby devices using P2P_STAR strategy.
* **Real-time Messaging:** Instant text delivery with 0% latency.
* **Multimedia Support:** Send and receive images wirelessly without internet.
* **Auto-Discovery:** Background service automatically finds and connects to peers.
* **Local Persistence:** All chats are saved locally using Room Database.
* **Privacy First:** No cloud servers. Data never leaves the local mesh.

## 🛠 Tech Stack
* **Language:** Kotlin
* **UI Framework:** Jetpack Compose (Material Design 3)
* **Architecture:** MVVM (Model-View-ViewModel)
* **Connectivity:** Google Nearby Connections API
* **Database:** Room (SQLite)
* **Concurrency:** Kotlin Coroutines & Flow

## 🔧 How to Run
1.  Clone the repository.
2.  Open in Android Studio (Koala/Ladybug or newer).
3.  Sync Gradle.
4.  Run on two physical Android devices (Location & Bluetooth permissions required).

---
## *Built with ❤️ by [ShashanthNetha]*