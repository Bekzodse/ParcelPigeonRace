# Parcel Pigeon Race

Android Jetpack Compose app that downloads six randomized square images in parallel, updates each row in place in launch order as soon as its download completes, and reports each image's real network transfer duration, transferred byte size in MB, and overall parallel completion time.

## Architecture & Key Details

- **UI (`ParcelPigeonScreen.kt`)**: Jetpack Compose + Material 3 screen with the initial centered card (`Run Loading`), fixed-order 6-item list (`Fetching...` -> thumbnail, size in MB, duration in seconds), `Total Time:` footer, and `Run Again` restart button.
- **Concurrency (`ParcelPigeonViewModel.kt`)**: Launches 6 independent child coroutines (`launch(Dispatchers.IO)`) inside `coroutineScope` so all downloads run concurrently and update only their own indexed row via `MutableStateFlow.update`.
- **Real Transfer Measurement (`OkHttpImageDownloader.kt`)**: Downloads raw image bytes via OkHttp with `CacheControl.FORCE_NETWORK`, `maxRequestsPerHost = 10`, and monotonic `System.nanoTime()` timing so size and duration reflect real wire transfer rather than decoded bitmap memory or HTTP caches, then renders the downloaded `ByteArray` through Coil 3 (`AsyncImage`).
- **Dynamic URLs (`ImageUrlGenerator.kt`)**: Generates 3 small (`200x200`) and 3 large (`1600x1600`) square image URLs from `picsum.photos` on each run with unique per-run query tokens (since `source.unsplash.com` was discontinued).

## Demo Video

<details>
<summary>Demo Screen Recording (click to expand)</summary>

<!-- Replace with your <=20s screen recording uploaded to GitHub or committed in the repository -->
Demo recording placeholder: add your screen recording (`.mp4` or `.gif`) here before final submission.

</details>
