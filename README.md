# OBS Web Studio

A browser-based live production workspace inspired by OBS Studio. It is a static website deployed through GitHub Pages; no desktop installation is required.

## Current workspace

- Multi-scene canvas studio with camera, screen, image/video, text and colour sources.
- Browser panel with an embedded web view, URL navigation and an option to open the same URL in a separate browser tab.
- Screen capture source with a crop tool. The crop is applied to the captured video before it is drawn into the studio canvas.
- Browser-based WebM recording and local download.
- Basic audio mixing for audio tracks exposed by camera/screen capture.
- Facebook Live Producer and YouTube Live Control Room shortcuts.

## Browser and crop workflow

1. Try opening a site in the embedded Browser panel.
2. Some sites block embedding through browser security headers. Use the external-open button for those sites.
3. Add a Screen source and choose the browser tab/window/screen in the browser's permission picker.
4. In Sources, press **Crop** next to that Screen source and drag over the area to keep.
5. Start a local recording, or use the destination workflow below.

The crop tool operates on a screen-capture source. It does not bypass a website's iframe restrictions or browser permission prompts.

## Local Facebook / YouTube workflow

Use the destination buttons to open the official Facebook Live Producer or YouTube Live Control Room. Sign in there, then use the platform's screen/tab-sharing option to select the OBS Web Studio tab and share the studio preview. The platform controls the actual broadcast and may require channel/page eligibility, setup, and a final confirmation.

**Important:** this is a local browser-sharing workflow, not direct RTMP output. The website does not currently authenticate Facebook/YouTube accounts through OAuth, create broadcasts through their APIs, or automatically start a stream. No stream keys or passwords are collected or stored by this site. Browser/platform support varies. If a platform does not offer tab/screen sharing in its live workflow, direct streaming will need a separate supported integration.

## Install on Android

This project is an installable Progressive Web App (PWA), not a Play Store APK. Open the deployed GitHub Pages URL in Chrome on Android, open the ⋮ menu, and choose **Install app** or **Add to Home screen**. Launch it from the new home-screen icon. The app shell can load offline after its first successful visit; camera/screen capture and all live-network features still require connectivity and browser permissions.

## Run it

Open the deployed GitHub Pages URL over HTTPS. Camera and screen capture require a supported browser and user permission. You can also open `index.html` locally, but browser capture may be blocked outside HTTPS/localhost.

## Enable GitHub Pages

In repository Settings → Pages, set **Build and deployment → Source** to **GitHub Actions**. The workflow `.github/workflows/deploy-pages.yml` deploys the site after pushes to `main`. Check the Actions run and Pages environment before treating a deployment as live.

## Browser-only limits

This is not the native OBS application. Browser APIs do not provide native OBS plugins, virtual camera output, direct RTMP/stream-key output, arbitrary desktop audio capture on every browser/OS, or guaranteed access to websites that block iframe embedding. Capture and live-sharing availability depends on browser, operating system, permissions, and platform account features.
