# Releasing

Builds go to internal testing first (Play internal testing, TestFlight), then to production after the device checklist below passes.

## Versions

Set `app.version.name` and `app.version.code` in `product.properties`. The code must grow with every upload to either store; both platforms read the same values.

## Android

### Keys

Google Play App Signing keeps the key that signs what users install; you sign uploads with an upload key that stays with you.

```sh
keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
```

Keep `upload.jks` and its passwords out of the repository (a password manager, or CI secrets). The build reads them from environment variables or Gradle properties:

| Name | Value |
|---|---|
| `APP_UPLOAD_KEYSTORE` | Path to `upload.jks` |
| `APP_UPLOAD_KEYSTORE_PASSWORD`, `APP_UPLOAD_KEY_ALIAS`, `APP_UPLOAD_KEY_PASSWORD` | Its passwords and alias |

Without them the release build is unsigned, which is what CI uses for size checks.

### Build and upload

```sh
./gradlew :androidApp:bundleRelease
```

Upload `androidApp/build/outputs/bundle/release/androidApp-release.aab` to **Testing → Internal testing** in Play Console.

### Certificates the backend and the website need

After the first upload, Play Console → **Test and release → App integrity** shows the SHA-256 of the app signing key and of the upload key. Both go to:

- the frontend, as `APP_LINKS_ANDROID_FINGERPRINTS` (`AB:CD:…`), so App Links verify;
- the backend, as `IDENTITY_ANDROID_APK_KEY_HASHES` in base64url, for passkeys and Play Integrity:

```sh
echo "AB:CD:…" | tr -d : | xxd -r -p | base64 | tr '+/' '-_' | tr -d '='
```

In the same page, link a Google Cloud project for Play Integrity and put its number in `google.cloud.project.number`.

## iOS

### Apple Developer

1. Register the bundle id (`app.id`) with the capabilities **Associated Domains**, **Push Notifications**, **App Attest** and **Sign in with Apple**.
2. Put the team id in `ios.team.id` and run `scripts/ios-config.sh`.
3. Create an APNs key (`.p8`) for the backend's `PUSH_APNS_*` settings.
4. Create the app in App Store Connect with the same bundle id.

### Build and upload

```sh
scripts/ios-config.sh
xcodegen --spec iosApp/project.yml
xcodebuild -project iosApp/App.xcodeproj -scheme App -configuration Release -destination "generic/platform=iOS" -archivePath build/App.xcarchive -allowProvisioningUpdates archive
xcodebuild -exportArchive -archivePath build/App.xcarchive -exportPath build/export -exportOptionsPlist ExportOptions.plist -allowProvisioningUpdates
```

`ExportOptions.plist` needs `method` set to `app-store-connect` and `destination` to `upload`, so the export uploads the build to App Store Connect. Opening the project in Xcode and choosing **Product → Archive**, then **Distribute App → TestFlight & App Store**, does the same. The build appears in TestFlight after processing.

## Device checklist

None of these run on an emulator, a simulator or CI. Check them on one Android phone and one iPhone, with the release build against the staging backend:

| Area | Check |
|---|---|
| Sign-in | Password, magic link from the email app (opens the app), sign-up confirmation link, password reset link |
| Passkeys | Create a passkey in Settings, sign out, sign in with it |
| Providers | Sign in with Apple (native sheet on iOS, web on Android) and Google return to the app; on iOS Google shows only next to Apple |
| Invitations | An invitation link opens the app and joins the organization |
| Attestation | With the backend's limits lowered, a flood of sign-ins is answered without Turnstile (Play Integrity, App Attest) |
| Push | Request an export, allow notifications from the banner, close the app; the notification arrives and opens Export your data |
| Data | Download an export through the share sheet; schedule and cancel the account deletion |
| Appearance | Light and dark, Spanish and English, large text, TalkBack and VoiceOver reach every control |
| Offline | Start without network after signing in: the home opens from the last snapshot |

Record the result in the release's pull request.
