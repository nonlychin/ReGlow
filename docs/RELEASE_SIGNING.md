# ReGlow release signing

Release APKs must be signed with the same private key for the lifetime of the Android package.
The private key is **not** stored in this repository. GitHub Actions reads it from repository
Actions secrets, writes a temporary PKCS#12 file outside the checkout, and deletes it with the
runner workspace after the job.

## One-time repository setup

In **nonlychin/ReGlow → Settings → Secrets and variables → Actions**, create these four
repository secrets with the exact names below:

- `REGLOW_KEYSTORE_BASE64`: the single-line Base64 value supplied in the private
  `reglow-github-secrets.txt` file.
- `REGLOW_STORE_PASSWORD`: the keystore password from that file.
- `REGLOW_KEY_ALIAS`: the alias from that file.
- `REGLOW_KEY_PASSWORD`: the key password from that file.

Do not paste the values into workflow YAML, commit them, or place the keystore in the repo.
Keep the `.p12` file and the credentials backed up in a secure offline location. Losing
the keystore means future APKs cannot normally update installations signed with it.

## What CI does

- Pushes to trusted branches/tags and manual non-PR runs require all four secrets.
- The keystore is decoded into `RUNNER_TEMP`, permissioned to the current runner, and
  validated with `keytool` before Gradle starts.
- Gradle refuses a trusted release build when signing is missing.
- `tools/apk_check.py` verifies the APK signature and requires the exact certificate
  fingerprint pinned in `shared/kotlin/app/absentmotion/ui/home/UpdateSource.kt`.
- Pull-request builds can be unsigned for compile/package checks, but unsigned PR APKs
  are not uploaded as release artifacts.

## Certificate pin

The expected release certificate SHA-256 is:

`e000633148cb37025af9fefd2a3c82b7cb7c8c8880a6de4ece09fc73c66446cb`

Do not change `RELEASE_SIGNER` unless intentionally rotating the signing identity. A key
rotation is an Android app-update compatibility change and must be planned before release.

## Local release builds

For a local build, an ignored `signing.properties` file is still supported. It should contain
`storeFile`, `storePassword`, `keyAlias` and `keyPassword`. Keep the referenced keystore
outside version control. The same signing identity must be used for every official variant.
