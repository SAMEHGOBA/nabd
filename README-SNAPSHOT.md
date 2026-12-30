# nabd — source snapshot 1.5.1 (versionCode 7)

This tree is the source of the published `nabd-1.5.1.apk`
(SHA-256 133aba60d67b8352ce7234db2df7ea42f790fdb2b23d75218969e58a7fc89b4f), recovered from that
signed APK with a Java decompiler. It is **not the authored source**: local variable names are gone and
the code is machine-written. It is here so the repo describes 1.5.1 instead of 1.2.0.

It is **not buildable as-is**: there are no build files, no dependency list and no signing config.
`src/`, `res/`, `assets/` and `AndroidManifest.xml` are the pieces a build needs.

Two things to know before building from it:
- the decoded `AndroidManifest.xml` carries no `android:versionCode` / `android:versionName` attribute;
  the published build is 1.5.1 / versionCode 7.
- `SOURCE-NOTE.txt` says 31 Java classes; the tree holds 29.

The signing keystore is deliberately **not** included.

What changed in 1.5.1 and 1.5.0, and how a future build should be made, are in `SOURCE-NOTE.txt`.
