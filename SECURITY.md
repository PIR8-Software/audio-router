# Security

Audio Router is an accessibility-service experiment. Enabling it lets the app
read and click the system media-output chooser. That is powerful. Enable it
only if you accept that scope.

Automatic dock popups also require separate **Display over other apps** access.
Android grants this broadly. Audio Router uses it only for the compact external
chooser, never for a phone overlay. Revoke it in Settings to disable overlays;
manual Open still works. Display eligibility uses Android's public presentation
category, not authentication of a particular monitor. Connect only trusted screens.

## Reporting

Use GitHub private vulnerability reporting if it is enabled on this
repository, or open an issue that describes the behavior without attaching:

- device serials, MAC addresses, or account identifiers
- network addresses
- screenshots that show real output names, media titles, or personal data
- logs that include those values

A short description and a synthetic reproduction are enough.

## What this app does not do

The app does not request Internet, microphone, or privileged audio-policy
permissions. It does not reset Bluetooth, place calls, or route microphone
audio. It is not a privileged `MODIFY_AUDIO_ROUTING` client and it does not
use root or Shizuku.

Do not send credentials, keystores, or `local.properties` to this repository.
