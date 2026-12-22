# ReGlow update manifest

The app checks the ReGlow update manifest before it falls back to GitHub releases.
The manifest is a small JSON object served by `https://nonload.nonlychin.workers.dev`.

The app tries these URLs in order:

1. `https://nonload.nonlychin.workers.dev`
2. `https://nonload.nonlychin.workers.dev/update`
3. `https://nonload.nonlychin.workers.dev/manifest.json`

The first body that parses as the object below is used. If none does, or the request
fails, the app falls back to the GitHub releases of `cezii-pixel/ReGlow`.

## Object

```json
{
  "version": "5.7.0",
  "url": "https://nonload.nonlychin.workers.dev/releases/ReGlow-5.7.0-foss.apk",
  "sha256": "<64 hex characters>",
  "size": 85000000,
  "page": "https://nonload.nonlychin.workers.dev",
  "notes": "What is new in 5.7.0"
}
```

| Field | Required | Meaning |
| --- | --- | --- |
| `version` | yes | Version without a leading `v`, for example `5.7.0`. Must be newer than the installed version. |
| `url` | yes | HTTPS direct link to the APK. `apk` is accepted as an alias. |
| `sha256` | no | SHA-256 of the APK, plain hex or with a `sha256:` prefix. |
| `size` | no | APK size in bytes. |
| `page` | no | Page opened when the user taps the update details. Defaults to the worker root. |
| `notes` | no | Optional release notes. |

The APK must be signed with the ReGlow release key. The app verifies the signer before
installing an in-app update. If the APK is not trusted, the app offers the normal
external-install flow instead.

## Notification

When an automatic check finds a newer version, the app posts a notification (if
notifications are allowed). Tapping it opens ReGlow, where the update can be downloaded.
The manual **Check for Update** button still works, and **Update page** in Settings opens
the worker root in a browser.
