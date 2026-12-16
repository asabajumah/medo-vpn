# Medo VPN

Medo VPN is a branded Android-first VPN service built around SoftEther VPN Server's OpenVPN-compatible listener. This repository contains the service API, admin portal, Android client shell/profile hand-off, and deployment assets.

## Important architecture note
SoftEther is the only VPN server engine in this project. The uploaded TrustTunnel archive is a separate VPN implementation and is deliberately not linked into this SoftEther-only build. It contains a Rust endpoint and links to a separate Flutter client repository; it is not an Android client for SoftEther.

The Android app currently downloads a per-user OpenVPN profile and hands it to an installed OpenVPN-compatible Android client using Android's secure document/view flow. This gives the user a real SoftEther/OpenVPN tunnel when the server is configured, but the tunnel engine is supplied by that client app, not embedded in this APK. A fully self-contained APK requires integrating and building OpenVPN 3 Core (including its native libraries, tun builder, and compliance testing); it is not honest to claim this source alone already embeds that engine.

## Components
- `backend/`: Node.js/TypeScript API, SQLite persistence, JWT auth, admin portal.
- `android/`: Kotlin/Jetpack Compose client with login, server list, profile retrieval and OpenVPN profile hand-off.
- `deploy/`: SoftEther setup helper and Docker Compose for API.

## Requirements
- Node.js 20+
- JDK 17 and Android Studio (Android SDK 35)
- Linux VPS with a public IP/domain, root access, and SoftEther VPN Server installed

## Run API locally
```bash
cd backend
cp .env.example .env
npm install
npm run dev
```
On first run, create the initial admin using `npm run create-admin -- admin@example.com 'Use-A-Long-Unique-Password'`.

## Android
Open `android/` in Android Studio. Set `MEDO_API_BASE_URL` in `android/local.properties` or replace the BuildConfig field in `app/build.gradle.kts` with your HTTPS API URL. Build with `./gradlew assembleDebug` after Android Studio creates the Gradle wrapper.

Install an OpenVPN-compatible Android client (for example OpenVPN for Android) to import and connect using the generated `.ovpn` profile. The profile is not a secret-free file; protect it and revoke the user's VPN credentials if a device is lost.

## SoftEther server setup
1. Install the SoftEther **Stable Edition** on a supported Linux VPS for production. The upstream Developer Edition repository is experimental.
2. Create a Virtual Hub (default `MEDO`), enable SecureNAT or configure a local bridge/routing, and enable the OpenVPN clone server function.
3. Export/download the OpenVPN configuration from SoftEther Server Manager (`OpenVPN / MS-SSTP Setting`) and inspect the generated server address/port and CA material.
4. Configure API environment variables `VPN_PUBLIC_HOST`, `VPN_OPENVPN_PORT`, `VPN_HUB`, and `VPN_PROFILE_CA_PEM` (base64-encoded PEM CA certificate). The API builds per-user Openvpn profiles from this trusted server config.
5. Create the corresponding SoftEther user for each account. This initial release creates app accounts but does not yet provision SoftEther users through JSON-RPC; do that manually until the server RPC adapter is configured and tested against your exact SoftEther build.

Do not expose SoftEther's management port or JSON-RPC API publicly. Restrict it to localhost/private management network and use a separate admin password. Put the API behind HTTPS/reverse proxy, set strong secrets, enable firewall rules, backups, monitoring and abuse controls before public launch.

## Admin portal
- `https://YOUR_API_HOST/admin/` — admin login and management UI.
- `/adminpass` redirects to `/admin/`; it is not a password endpoint. Never put passwords in URLs.

## Production gaps before public launch
- Embed OpenVPN 3 Core if you require a single self-contained Android APK.
- Implement and test SoftEther JSON-RPC provisioning for user create/disable/session revoke, behind a private network.
- Configure real billing provider/webhooks, email verification, password reset, privacy policy, terms, support and abuse response.
- Add security review, penetration testing, Android release signing, Play policy review, and jurisdiction-specific legal review.

## License
Medo VPN application code in this repository is provided under Apache-2.0. SoftEther VPN and the uploaded TrustTunnel code retain their own upstream licenses and notices; see their upstream repositories and the included TrustTunnel archive for applicable terms. Do not remove upstream notices when redistributing upstream components.

## User credential provisioning limitation
The registration API creates Medo app accounts and random VPN credentials encrypted at rest. The current backend does not automatically create matching SoftEther accounts. Until the SoftEther management adapter is implemented, an operator must provision the matching VPN username/password in the `MEDO` Virtual Hub and use the credential endpoint from an authenticated app session to retrieve the generated password. For production, add a restricted server-side SoftEther RPC/CLI provisioning worker and never expose SoftEther management access to the mobile app.

For manual provisioning, first create the matching user in the SoftEther `MEDO` hub using `vpncmd`, then call the admin-only endpoint `POST /api/admin/users/:id/vpn-credentials` with JSON `{ "username": "...", "password": "a-long-random-password" }`. The API encrypts the password using `VPN_CREDENTIALS_KEY`; the app can then retrieve it after sign-in. Protect the admin token and never paste credentials into chat or public logs.

## Build a test APK using GitHub (no PC required)

This repository includes a GitHub Actions workflow at `.github/workflows/android-debug.yml`.

1. On your phone, sign in to GitHub and create a **private** repository (for example, `medo-vpn`).
2. Upload the contents of this project ZIP to that repository, keeping the `.github/workflows/android-debug.yml` path intact. If the GitHub mobile website makes folder uploads difficult, use GitHub's web upload page in your phone browser with desktop-site mode enabled.
3. Open the repository's **Actions** tab, select **Build Medo VPN test APK**, and tap **Run workflow**. The first run may also start automatically after uploading the workflow.
4. When the run finishes successfully, open the run, scroll to **Artifacts**, and download `medo-vpn-debug-apk`.
5. Extract the downloaded ZIP on your phone and tap `app-debug.apk` to install. Android may ask you to allow installs from that browser or file manager.

This is an unsigned-for-release **debug/test APK**. It is not a Play Store release. The app still needs a real HTTPS backend URL and a configured SoftEther/OpenVPN-compatible server to establish a VPN connection; the placeholder API URL does not connect to a live service. The Android app currently hands imported VPN profiles to a separate compatible VPN app rather than bundling its own VPN engine.
