# OBS Web Studio

A browser-based live production workspace inspired by OBS Studio. The first version is a static website and runs on GitHub Pages; no local installation or server is required.

## Current features

- Multi-scene workspace
- Browser camera capture (permission required)
- Screen/window/tab capture (permission required)
- Image and video file sources
- Text and solid-colour sources
- Source visibility and layer ordering
- Canvas preview with landscape and portrait resolutions
- Browser WebM recording and local download
- Basic audio input mixing for audio tracks exposed by camera/screen capture

## Run it

Open the deployed GitHub Pages URL over HTTPS. Camera and screen capture require a supported browser and user permission. You can also open `index.html` locally, but browser capture may be blocked outside HTTPS/localhost.

## Enable GitHub Pages

In the repository settings, open **Pages** and set **Build and deployment → Source** to **GitHub Actions**. The workflow `.github/workflows/deploy-pages.yml` deploys the site automatically after pushes to `main`. The first deployment can take a few minutes.

## Important browser-only limits

This is not the native OBS application. Browser APIs do not provide the full native OBS feature set. In particular, this version does not implement RTMP/stream-key live output, native OBS plugins, virtual camera output, arbitrary desktop audio capture on every browser/OS, or professional-grade scene transitions and filters. Screen/audio capture availability depends on browser and operating-system permissions.

## Project direction

Build the browser-native studio incrementally: improve scene/source properties and transforms, add audio meters and filters, add transitions, improve recording controls, and add automated browser tests. Keep features honest about browser permission and API limitations.
