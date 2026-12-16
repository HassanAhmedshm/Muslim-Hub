# Contributing to Muslim Hub

Thank you for helping make **Muslim Hub** better for everyone! All code contributions are licensed under the project's [MIT License](LICENSE).

## Ways to Contribute
- **Report bugs** using the [Bug Report](.github/ISSUE_TEMPLATE/bug_report.yml) template (please include your Android version, device model, and reproduction steps).
- **Suggest features or improvements** via the [Feature Request](.github/ISSUE_TEMPLATE/feature_request.yml) template or [GitHub Discussions](https://github.com/HassanAhmedshm/Muslim-Hub/discussions).
- **Improve translations, accessibility, or code** via Pull Requests.

## Local Setup
1. Fork this repository and clone your fork.
2. Ensure you have **JDK 17** and **Android SDK 35** installed (`ANDROID_HOME` set, or add `sdk.dir=...` to a gitignored `local.properties`).
3. Create a feature branch from `main`:
   ```bash
   git checkout -b fix/short-description
   ```

## Checks Before Opening a PR
Run the unit tests and debug APK build locally:
```bash
./gradlew testDebugUnitTest assembleDebug
```
- Keep the app **offline-first, ad-free, and tracker-free**.
- Preserve RTL/LTR parity and accessibility labels across Arabic and English strings (`app/src/main/java/com/muslimhub/app/core/localization/AppStrings.kt`).
- Never commit `local.properties`, `keystore.properties`, `.jks`, `.keystore`, `.p12`, or API credentials.
- Avoid altering bundled religious texts or fonts without citing verified primary sources.
- **IslamHouse / HadeethEnc partner terms:** Keep all HadeethEnc and IslamHouse texts complete and unchanged, always display `Source: HadeethEnc.com` under each hadith and author/translator + `Source: IslamHouse.com` with a page link on each book/item, keep all content free and ad-free, and report any textual errors to `admin@islamhouse.com`.
- **Release checklist for offline content:** Before cutting a new release, refresh bundled offline HadeethEnc content from the API via `python3 scripts/prepare_assets.py` so embedded hadiths stay up to date with upstream revisions.

## Pull Request Process
1. Rebase or merge the latest `main`.
2. Verify all unit tests pass.
3. Open a Pull Request describing the change, motivation, and test steps (include screenshots for UI changes).
