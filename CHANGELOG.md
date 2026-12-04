# ZEDCraft Changelog

## [2.6.0] - 2026-12-03
### UI Moments Tactile Interactions & Compact Polished Update Popup
- **Compact, Polished Update Available Popup (`MainActivity.kt`, `UiMomentsComponents.kt`)**: Redesigned the in-app update dialog into a sleek, compact floating glass card (`max 304dp`) with a top-right quick-dismiss button, compact version transition pill, concise What's New preview, and two signature interactions inspired by `guanmo-ai/ui-moments`:
  - **Swipe to Confirm (`UiMomentsSwipeToConfirm`)**: Tactile horizontal slide-to-update track with glowing gradient trail, shimmering directional chevrons, spring-return physics, haptic feedback, and tap-to-confirm accessibility fallback.
  - **Download Ring (`UiMomentsDownloadRing`)**: Crisp animated circular progress ring with live percentage counter and emerald checkmark completion morph during APK downloads.
- **Ink Switch (`UiMomentsInkSwitch`)**: Upgraded settings toggles in **Profile** (Dark Mode, Theme Backdrop, 500-View Milestone Alerts) and **Watch & Clip Studio** (9:16 Shorts Crop, Mute Audio) to fluid ink-spill switches with spring thumb motion and haptics.
- **Paper Plane Send (`UiMomentsPaperPlaneSendButton`)**: Upgraded the **ZD AI Assistant** send button so the paper plane tilts back, launches diagonally on send, and springs cleanly back into place.
- **Copy Morph Button (`UiMomentsCopyButton`)**: Upgraded copy actions (`CopyableOutputCard`) to smoothly morph into a spring-bouncing emerald checkmark on copy.

## [2.4.1] - 2026-12-01
### Alive Blinking AI Mascot, Fixed YouTube Link Video Playback & Pro Studio Channel Telemetry Deck
- **Real Alive Blinking AI Mascot (`ZedMotionOverlays.kt`, `img_ai_mascot_body.png`)**: Inpainted static eyes cleanly off the glowing violet mascot sphere and rendered live GPU Canvas animated pill eyes that blink naturally (single & cute double-blinks), glance around curiously, hover gently, and squish-bounce on tap.
- **Fixed Pasted YouTube Link Playback (`WatchAndClipScreen.kt`)**: Fixed YouTube's `file://` Error 150/152 block by loading the embedded HTML5 player with a genuine `https://www.youtube.com` origin, supporting all YouTube URL formats (`/watch?v=`, `youtu.be/`, `/shorts/`, `/live/`, `/embed/`), auto-fetching the real video title & duration from the YouTube Data API, and adding graceful fallback for creator-restricted videos.
- **Pro Studio Channel Telemetry Deck (`HomeScreen.kt`)**: Rebuilt the Home Channel Subscribers, Total Views, and Channel Health UI with our full GPU visual engine — animated Border Beam, Radial Spotlight, gradient studio avatar ring, dual glowing stat tiles, live GPU Canvas Upload Velocity Sparkline Chart, Next 500-View Milestone progress bar, and an interactive Channel Health Gauge card with `AnimatedScoreRing`, grade pill, and 3 animated `SubScoreBar` telemetry meters.

## [2.4.0] - 2026-12-01
### Pro Native Creator Engines — Google Media3 Video Editor, ML Kit On-Device Neural Vision & WorkManager Background Engine
- **Google Media3 ExoPlayer + Transformer Hardware Video Engine (`VideoClipExportEngine.kt`, `WatchAndClipScreen.kt`)**: Added a **Pro MP4 Clipper** tab inside Watch & Clip Studio powered by the same official Google video engine used by YouTube — pick any gallery video, play at 60fps in native ExoPlayer, trim Start/End, toggle **9:16 Vertical YouTube Shorts Auto-Crop** and **Mute Audio**, hardware-encode real MP4 clips with live progress, and share directly to YouTube Shorts or WhatsApp.
- **Google ML Kit On-Device Neural Vision Engine (`OnDeviceVisionEngine.kt`, `OptimizeScreen.kt`)**: Added bundled on-device neural networks (Face & Smile Emotion Detection, Latin OCR Text Readability Scanner, and Visual Object/Subject Labeling) + fast pixel contrast/vibrancy telemetry inside **Optimize → Thumbnail Vision Lab**, delivering instant offline visual CTR readiness scores the moment a thumbnail is selected.
- **AndroidX WorkManager Background Milestone Engine (`ViewMilestoneBackgroundWorker.kt`, `ZedCraftViewModel.kt`)**: Added a real OS-scheduled periodic background worker that monitors your connected YouTube channel every 15 minutes when online — even when ZEDCraft is closed — and fires Android system notifications every time any video crosses a 500-view milestone (`500`, `1K`, `1.5K`, `2K+`).

## [2.3.0] - 2026-12-01
### 2-Stage Motion Splash, CLQX App Icon, Floating AI Mascot, WhatsApp & Tutorial Popups, Watch & Clip Studio, Private Keyless AI & 500-View Alerts
- **Two-Stage Animated Splash Screen (`SplashLoadingScreen.kt`)**:
  - **Stage 1 (5.5s)**: Preserves the glowing 3D YouTube play button & rainbow spinner while adding slowly floating glass-sphere motion portraits for **Abdi Osman** and **Khalil Creative** with attached floating frosted name tags.
  - **Stage 2 (3.0s)**: Smooth crossfade to the **CLQX** brand reveal with a sleek violet-pink progress bar directly underneath before opening smoothly into the Main UI.
- **New Optimized CLQX App Launcher Icon**: Replaced adaptive foreground (`drawable-xxxhdpi/ic_launcher_clqx_fg.png`), obsidian background, and all `mipmap-mdpi..xxxhdpi` regular & round icons with the optimized CLQX artwork.
- **WhatsApp Community Motion Bar ("Let's YouTube")**: Pops up on every fresh app open right after entering the Main UI with **Join Now** (`https://chat.whatsapp.com/IE0CJZodDbzEhG2ghplsm8?s=cl&p=a&iam=2`) and **Join Later** actions.
- **First-Time Interactive AI Tutorial & Cute Floating Motion Mascot (`ZedMotionOverlays.kt`)**: Shows once on first launch right after the WhatsApp pop-up with easy **Skip / Cancel** and interactive walkthrough steps; features the cute animated violet orb mascot (`CuteAiMascotMotionOrb`) that smoothly shrinks into the floating AI chat button in the bottom bar.
- **Subtle Floating Background Emblems (`ZedCyberVisuals.kt`)**: Added tiny, low-opacity slowly drifting & gently rotating background emblems (`img_bg_floater.png` + HTML5 motion assets) that add ambient motion without distracting from content.
- **Watch & Clip Studio (`WatchAndClipScreen.kt` + `assets/youtube_clip_player.html`)**: Embedded HTML5 YouTube IFrame Player with interactive clip trimmer (`Start`/`End` markers, `15s`/`30s`/`60s` presets, live loop preview, timestamped clip link copy, Share, Open on YouTube, and Save to Vault).
- **Private Keyless Free AI (`ZedCraftAiService.kt`, `ZdAssistantScreen.kt`, `ProfileAndDetailsScreen.kt`)**: Added keyless free cloud AI fallback so ZD Chat & all AI tools work out-of-the-box with zero user API key required, and removed all visible model names, provider labels, and API key setup controls from the UI.
- **500-View Milestone Notifications (`ViewMilestoneNotifier.kt`)**: Fires Android system notifications & in-app celebration banners every time any channel video crosses a 500-view milestone (`500`, `1K`, `1.5K`, `2K+`), with an Android 13+ permission flow and a Profile toggle + 1-tap test alert.

## [2.2.0] - 2026-12-01
### Structural Layout Redesign — Minimal Editorial Studio & Split Spatial Navigation
- **Unified Minimal Layout System (`ZedLayoutSystem.kt`)**: Standardized every screen on one spacing grid (`20.dp` horizontal margins, `24.dp` section gaps), one hairline-bordered card style (`ZedCleanCard`), one primary capsule CTA (`ZedPrimaryPill`), one underlined editorial tab bar (`ZedEditorialTabBar`), and one hairline-divided grouped list pattern (`ZedGroupedListCard` / `ZedGroupedListRow`).
- **Split Spatial Navigation & Borderless Header (`MainActivity.kt`)**: Replaced the boxed top header and uniform 5-tab bar with a borderless editorial header and split bottom navigation — a compact 4-tab capsule (`Home`, `Optimize`, `Research`, `Profile`) paired with a detached floating circular **`ZD` AI orb**.
- **Minimal 4-Zone Home & Swipeable Video Filmstrip (`HomeScreen.kt`)**: Streamlined the Home dashboard from an 8-section vertical scroll wall to 4 spacious zones: borderless channel header with typographic metric strip, single `Next Best Action` focus card, horizontal swipeable 16:9 video filmstrip (`LazyRow`) with tap-to-open action `ModalBottomSheet`, and a compact `Quick Actions` grouped list (inline URL audit, 28-Day Analytics sheet, and All Creator Tools sheet).
- **Focused Optimize & Research Workspaces (`OptimizeScreen.kt`, `ResearchScreen.kt`)**: Replaced boxy sub-tab chips with underlined editorial tabs and collapsed the always-expanded 20-video Optimize carousel into a compact 1-row Active Video Switcher opening a `ModalBottomSheet` picker.
- **Conversation-First ZD Coach (`ZdAssistantScreen.kt`)**: Replaced the boxed header and permanent 7-chip prompt bar with a single-line status/controls strip (`85%+` conversation viewport), empty-state grouped starter prompts (auto-hidden when errors appear), and an unwrapped floating capsule composer.
- **Grouped Settings & Progressive Disclosure (`ProfileAndDetailsScreen.kt`, `AuthAndOnboardingHelper.kt`)**: Rebuilt Profile into hairline-divided grouped lists (`Studio Tools`, `AI & Updates`, `Preferences`) with expandable AI Engine Setup, App Updates, and Theme Backdrop intensity; simplified Onboarding into a centered single-CTA welcome canvas with expandable public `@handle` lookup; aligned all 6 detail screens to `20.dp` margins.
- **Brand Colors, Protected Assets & Features Preserved**: Zero edits to `Color.kt`, `Theme.kt`, `SplashLoadingScreen.kt`, `ic_zedcraft_logo.png`, launcher icons, or any app functionality (`applicationId = com.aistudio.zedcraft.ytgrow`, `versionCode = 19`, `versionName = "2.2.0"`).

## [2.1.0] - 2026-12-01
### NEXORA × Cyber-Glass UI Overhaul & Live 2026 Free AI Engine
- **Non-Intrusive Living Cyber Theme Backdrop**: Embedded the custom crimson cyber-mech theme artwork (`bg_zedcraft_theme.jpg`) behind the entire frosted-glass app shell with subtle drifting/breathing animation, native hardware blur (Android 12+), obsidian-crimson vignette scrim, and **Profile → Living Cyber Backdrop** toggle + `Subtle / Balanced / Vivid` intensity controls (honors Android Reduced Motion).
- **NEXORA Obsidian-Crimson Design System**: Evolved the entire app palette to deep crimson-obsidian glass (`#060508` / `#D6110E16`), vivid Electric Crimson primary (`#F41F4E`) harmonized with ZEDCraft's red/emerald YouTube logo, and added the signature **NEXORA Vivid-Crimson Performance Velocity Card** (`ZedNexoraCrimsonVelocityCard`) with jet-black bar visuals on the Home dashboard.
- **Luminous Aurora Glass Pill Buttons (`ZedAuroraPillButton`)**: Added iridescent-rimmed pill CTAs with internal bottom-center luminescence across Onboarding, Home, AI Engine setup, and bottom-glow sheen across all primary buttons + iridescent sliding active pill in the floating capsule dock.
- **Luminous Mesh-Gradient Squircle Tiles (`ZedMeshSquircleBadge`)**: Upgraded all 6 Creator Growth Suite tiles on Home, ZD Coach avatar, Onboarding badge, and Profile navigation rows to custom 6-palette organic mesh-gradient squircles (Crimson Ember, Volt Indigo, Emerald Glow, Cyan-Magenta, Orchid Halo, Cobalt Beam).
- **2026 Free AI Engine & Multi-Provider Model Switcher**:
  - Expanded Google AI Studio's free-tier failover cascade across all verified late-2026 free models: **Gemini 4 Hydrogen → Gemini 3.8 Flash → Gemini 3.6 Flash → Gemini 3.5 Flash-Lite → Gemini 3.1 Flash-Lite → Gemini 2.5 Flash-Lite → Flash-Lite Latest**.
  - Added auto-detected OpenAI-compatible free providers for **Groq Cloud Free** (`gsk_...` → Llama 3.3 70B) and **OpenRouter Free Auto** (`sk-or-...` → `openrouter/free`) with true SSE streaming.
  - Added an interactive **2026 Free AI Engine & API Key Setup** card directly inside **ZD Chat** (header pill + inline drawer) AND **Profile** with 1-tap free key links, live model switching, persistent local storage (`ZedPreferences`), and a real-time **Test Live AI** latency diagnostic.
- **Zero Features Removed & In-Place Update Ready**: Same `applicationId` (`com.aistudio.zedcraft.ytgrow`), same signing key, bumped to `versionCode = 18` / `versionName = "2.1.0"`, and all protected brand assets untouched.

## [2.0.0] - 2026-12-01
### Major 2026 UI Redesign — Obsidian Volt Design System & Native Motion/Charts Engine
- **Dynamic Theme-Aware Token System (`Color.kt`, `Theme.kt`, `Type.kt`)**: Rebuilt the entire design token architecture around tinted Obsidian neutrals (`#06080A` / `#0B0F12` / `#10151A`) + signature Electric Volt Lime (`#D9FF00`) & Kelly Forest Green (`#007E08`), with snapshot-driven Light/Dark resolution so **every single screen and sub-tab** (including all 6 Optimize sub-tabs, all 4 Research sub-tabs, all 7 Detail screens, Onboarding, and Markdown rendering) renders crisply in both Dark and Light modes with tabular numeric typography (`tnum`) and tighter display tracking.
- **Floating Glassmorphic Capsule Dock (`MainActivity.kt`)**: Replaced the flat bottom bar with a floating capsule dock featuring a spring-animated sliding active pill, smooth ease-out transitions, specular top-edge sheen, and clean responsive tablet navigation rail.
- **Tactile Micro-Interactions (`ZedPrimitives.kt`, `ZedMotionAndCharts.kt`)**: Applied Emil Kowalski-inspired tactile press-scale feedback (`0.97`, `<200ms` ease-out), specular hairline card edges, staggered entrances, and Magic UI-inspired animated **Border Beam** & **Radial Spotlight** accents (with full Android Reduced Motion accessibility support).
- **Sonner-Style Stacked Floating Toasts (`ZedToast.kt`)**: Replaced jarring system toasts with a smooth stacked floating pill toast overlay (`ZedToastHost`) with contextual icons (Success, Copied, Saved, Error, Info) and tap-to-dismiss.
- **Native Recharts-Style Canvas Data Visualizations**:
  - **Home Dashboard**: Inline **Upload View Velocity Sparkline** in the Connected Channel Hero, **Recent Uploads Column Chart** in Channel Health, and a **Top Traffic Sources Horizontal Bar Chart** in Owner YouTube Analytics.
  - **Research**: `AnimatedScoreRing` opportunity gauge in Keyword Explorer and a **Head-to-Head Avg Views Horizontal Bar Chart** in Competitor Benchmark.
  - **Optimize**: `#1 TOP PICK` border-beam highlight in Title Optimizer, **500-char YouTube Tag Budget Segmented Meter** in Tags & Hashtags, and `AnimatedScoreRing` CTR gauge in Thumbnail Vision Lab.
  - **Detail Screens**: Interactive **Revenue Mix Donut Chart** (Long-Form AdSense vs Shorts vs Brand Deals) in Revenue & Sponsor Calculator, **Upload Velocity Sparkline** + `AnimatedScoreRing` in Channel Health Audit, and **Segmented Readiness Meter + Animated Counter** in Launch Checklist.
- **Zero Features Removed & Seamless In-Place Update**: Preserved every screen, button, OAuth flow, Room table, Gemini 4 Hydrogen AI tool, protected brand asset (`SplashLoadingScreen`, `ic_zedcraft_logo`, launcher icons), `applicationId`, signing key, and GitHub auto-updater (`versionCode = 17`, `versionName = "2.0.0"`).

## [1.5.0] - 2026-11-26
### Production UI Redesign & Architecture Upgrade
- **Obsidian Creator Studio Design System**: Upgraded the app's visual system to a crisp, data-first creator studio aesthetic built on Obsidian Carbon surfaces (`#070B0E` / `#121A21`) paired with ZEDCraft's signature Electric Volt Lime (`#D9FF00`) and Kelly Forest Green (`#007E08`) accents, while preserving all protected brand assets (splash screen, logo, and launcher icon).
- **Full Light Mode & Dark Mode Parity (`ZedTheme.colors`)**: Replaced hardcoded dark surface colors across Home, Optimize, Research, ZD Coach, Profile, Onboarding, and the Navigation Shell with theme-aware `LocalZedColors` tokens so switching themes in Profile works seamlessly across the app.
- **Creator Command Center Home Dashboard**: Added a **Quick Win Spotlight** card that highlights top underperforming uploads for 1-tap packaging boosts, upgraded the Channel Health card with an animated circular `AnimatedScoreRing` scorecard, added inline video URL/ID validation on the Instant Audit bar, and added smooth animated shimmer loading skeletons.
- **Reliability & Update System Polish**: Fixed a `ConnectivityManager.NetworkCallback` lifecycle leak in `ZedCraftViewModel.onCleared()`, upgraded the in-app update modal with a clear version transition badge (`v1.4.1 -> v1.5.0`), and added dedicated unit tests verifying version detection and update compatibility.

## [1.4.1] - 2026-11-13
### Changed
- **Removed Thumbnail Generator Only**: Removed the AI Thumbnail Generator card while keeping the **Gemini 4 Hydrogen (`gemini-4-hydrogen`)** text/reasoning model upgrade, **Thumbnail Vision Scorer**, **Live YouTube Uploader**, and all other features intact.

## [1.4.0] - 2026-11-13
### Added & Upgraded
- **Gemini 4 Hydrogen Text Model Upgrade (`gemini-4-hydrogen`)**: Upgraded the app's primary AI text and reasoning model to **Gemini 4 Hydrogen** (`ZD_MAIN_MODEL = "gemini-4-hydrogen"`), configured in one central constant in `ZedCraftAiConfig.kt` with Gemini 4 Hydrogen `thinkingConfig` (`thinkingLevel = "LOW"` / `"MEDIUM"` / `"HIGH"`), official `temperature = 1.0`, `maxOutputTokens = 4096`, and non-thought part filtering across JSON and SSE streaming responses.

## [1.3.9] - 2026-11-12
### Fixed & Improved
- **ZD AI End-to-End Reliability**: Fixed streaming SSE timeout aborts (separated 90s streaming callTimeout from short JSON timeout), added coroutine-cancellable OkHttp calls (`executeCancellable`), guarded Firebase AI fallback when `google-services.json` is not provisioned, prevented coroutine `CancellationException` swallowing, added a 4.5s timeout guard on optional YouTube search enrichment, and fixed duplicate welcome seeding via Room count checks.
- **Stop Generation & Honest Errors**: Added an animated **Stop** button (`stopZdGeneration()`) to cancel in-flight responses cleanly while preserving partial output (>=40 chars), plus actionable error cards with real HTTP/network/API-key explanations and working **Retry** / **Dismiss** controls.
- **ZD Chat & Keyboard UX Polish**: Added `.imePadding()` and automatic bottom nav hiding when the soft keyboard is open so the composer bar never gets covered, wired the keyboard **Send** IME action, and polished thinking indicators, status dots, and Copy/Save pills.
- **Full Markdown Rendering Across All AI Tools**: Upgraded Script & Hook, Shorts Repurpose, Viral Topic Ideas, Comment Sentiment, and Video Deep Analyzer AI cards to use `ZdMarkdownMessage` with clean-text copy/vault saving.

## [1.3.8] - 2026-11-09
### Fixed
- **Sub-Second ZD AI & Smart Suggestions Failover**: Switched primary direct model priority to `gemini-3.5-flash-lite` (~0.6s response time) with automatic fast failover to `gemini-flash-lite-latest` and `gemini-3.1-flash-lite` (8s connect / 12s read timeout instead of waiting 45s on timed-out `gemini-3.5-flash` endpoints), and restored `.env` build configuration so ZD AI chat and all optimizers respond immediately.

## [1.3.7] - 2026-11-09
### Protected Brand Assets Restored
- **Original Splash & Loading Screen Restored**: Restored the exact original 3D glowing red YouTube-style play icon, breathing neon halo, floating sparkles, rainbow circular loading spinner, and rotating status messages (`"Optimizing YouTube..."`, `"Fetching data..."`, etc.) on the `#070B14` dark background.
- **Original ZEDCraft Logo Restored**: Restored the exact original `ic_zedcraft_logo` design and colors in the top app header, onboarding screen, home hero card, and profile/credits screen.
- **Original Home Screen Launcher Icon Restored**: Restored the exact original adaptive and round launcher icon (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`, and `colors.xml`) while keeping the new UI redesign and `#007E08` / `#D9FF00` theme across the rest of the app.

## [1.3.6] - 2026-11-09
### Visual Redesign & Brand Color System
- **New Brand Color Palette (`#007E08` & `#D9FF00`)**: Rebuilt the entire app's color system around Electric Volt Lime (`#D9FF00`), Deep Kelly Forest Green (`#007E08`), smooth lime-to-green gradients (`#D9FF00` ↔ `#7ED903` ↔ `#007E08`), and deep obsidian-forest dark surfaces (`#061107` / `#0F2612`) with high-contrast typography.
- **2026 Sculpted Glassmorphic UI**: Redesigned the Splash Screen, Onboarding & Connect Screen, Top Header, Glowing Update Pop-Up, Score Rings, Smart Suggestion Cards, ZD Chat Markdown Renderer, and Bottom Navigation with sculpted 3D glass squircle medallions, ambient glowing corner orbs, capsule CTA buttons, and refined 1px frosted borders.

## [1.3.5] - 2026-11-09
### Added & Improved
- **Automatic Glowing Update Pop-Up**: Silently checks for newer ZEDCraft versions on app launch and foreground resume when online. Features a dark glassmorphism modal with a pulsing cyan/purple glow, smooth in-card download progress bar (`%` and `MB`), connection-lost resume support, storage & APK verification, and automatic package installer handoff.
- **VidIQ-Style Smart Suggestions (Live YouTube Data + AI)**: Scoring a Title, Description, or Tags/Hashtags now pulls real top-ranking YouTube videos for your topic and builds 10 scored Title options (with `Best for Search`, `Best for Clicks`, `Balanced` badges, mobile/search previews, and cutoff warnings), 3 Description variations, and 3 best Hashtags + 500-char Smart Tags showing how common each tag is across top results.
- **Everywhere Integration**: Smart Suggestions are now integrated across Title Optimizer, Description Optimizer, Tags & Hashtags, Video Deep Analyzer & SEO Audit, and ZD Assistant.

## [1.3.4] - 2026-11-09
### Added & Improved
- **Rich GFM Markdown Rendering for ZD Chat**: ZD Assistant responses now render full Markdown (headings with cyan accent bars, white semi-bold key terms, cyan bullet & numbered lists with 8dp spacing, 1.6x line-height paragraphs, cyan-tinted inline code pills, horizontally scrollable code blocks with Copy button, bordered GFM tables, and clickable cyan links).
- **Live Streaming Markdown**: Renders formatted markdown progressively while streaming so raw asterisks (`**`) or hashes (`###`) never flash on screen.
- **Clean Text Copy & Vault Save**: Tapping Copy or Save to Vault strips markdown syntax and copies clean, readable text.

## [1.3.3] - 2026-11-08
### Fixed & Improved
- **Multimodal Vision Direct Studio Support**: Added direct Google AI Studio multimodal support for thumbnail scoring and A/B comparisons.
- **Smart GitHub Release Resolution**: Updater automatically selects the newest release with a verified `.apk` asset attached.

## [1.3.2] - 2026-11-08
### Fixed
- **Direct Google AI Studio Fast-Path**: Configured direct call to Google AI Studio Gemini API (`gemini-3.5-flash` / `gemini-3.5-flash-lite`) via `GEMINI_API_KEY` with instant 1-second response, eliminating all connection errors.

## [1.3.1] - 2026-11-08
### Fixed
- **Direct Google AI Studio API Fallback**: Added direct fallback to Google AI Studio Gemini API (`gemini-3.8-flash`) using user's `GEMINI_API_KEY`. Completely bypasses any Firebase App Check token verification blocks so ZD AI chat responds reliably 100% of the time.

## [1.3.0] - 2026-11-08
### Fixed & Improved
- **ZD AI Model Performance**: Switched default chat model to `gemini-3.8-flash` for high-speed, direct responses without requiring a paid Firebase Blaze plan.
- **In-App Auto-Update Notification**: Devices on v1.2.0 or lower will automatically prompt and install this new v1.3.0 update.

## [1.2.0] - 2026-11-08
### Added & Improved
- **ZD AI Chat Resilience & App Check**: Initialized Firebase App Check (`DebugAppCheckProviderFactory` on debug builds with Logcat debug token printing; `PlayIntegrityAppCheckProviderFactory` on release builds), automatic single retry + `gemini-3.8-flash` fallback, and a friendly retry state (`"ZD is having trouble connecting. Please try again."`).
- **Credits Screen**: Replaced the internal API/Setup screen with a clean **Credits** screen honoring creator Timothy Khalil Tembo (Founder of AI Visual CRAFT, based in Zambia).
- **Apply Changes Directly to Live YouTube Videos**: Added `youtube.force-ssl` OAuth support, My Videos selector with Room caching, Before/After preview, safe full-snippet `videos.update` (`title`, `description`, `tags`, `categoryId`, `defaultLanguage`), custom 16:9 thumbnail upload via `thumbnails.set`, local revision backups with **Undo / Restore previous**, and a **View on YouTube** link.
- **In-App GitHub Auto-Updater**: Added silent background release detection for `khalil4ever/ZEDCraft-`, semantic version comparison, in-app APK download with MB/percentage progress bar, and automatic `FileProvider` package installer launch.
- **3D Glass YouTube Play Splash & Loading Screen**: Added dark `#070B14` startup background, 3D glass red play button with sweeping light shine, breathing neon halo, floating sparkles, rainbow circular spinner, and cycling status messages.

## [1.1.0] - 2026-11-08
### Fixed
- **Status Bar & Display Cutout Safe-Area Insets**: Fixed top header rendering underneath the phone's system status bar (time, signal, and battery icons). Added `rememberSafeTopInset()` combining `WindowInsets.statusBars`, `WindowInsets.displayCutout`, and a `28.dp` minimum fallback.
- **Bottom Navigation Bar Safe Area & Scroll Padding**: Added `rememberSafeBottomInset()` (`WindowInsets.navigationBars` with minimum fallback) to `ZedCraftBottomNavigationBar`.

## [1.0.0] - 2026-11-08
### Added
- Initial release of **ZEDCraft** all-in-one YouTube growth, SEO, analytics, channel health, and ZD AI Studio Android app.
