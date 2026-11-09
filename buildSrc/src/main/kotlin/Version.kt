/**
 * Single source of truth for KirinClicker app versions.
 * Bump major/minor/patch for the next stable release.
 */
data class AppVersion(val major: Int, val minor: Int, val patch: Int) {
    val name: String
        get() = "$major.$minor.$patch"

    val code: Int
        get() = major * 100_000_000 + minor * 1_000_000 + patch * 10_000 + 400

    val preReleaseCode: Int
        get() = major * 100_000_000 + minor * 1_000_000 + patch * 10_000 + 100
}

val currentVersion = AppVersion(major = 1, minor = 0, patch = 0)
