package com.example

import com.example.data.remote.GitHubUpdateClient
import com.example.ui.components.ZedToast
import com.example.ui.components.ZedToastKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdateClientTest {

    @Test
    fun `older installed versions detect v2_1_0 as newer update`() {
        assertTrue(GitHubUpdateClient.compareVersions("v2.1.0", "2.0.0") > 0)
        assertTrue(GitHubUpdateClient.compareVersions("2.1.0", "v2.0.0") > 0)
        assertTrue(GitHubUpdateClient.compareVersions("v2.1.0", "1.5.0") > 0)
        assertTrue(GitHubUpdateClient.compareVersions("v2.1.0", "1.4.1") > 0)
        assertTrue(GitHubUpdateClient.compareVersions("v2.0.0", "1.5.0") > 0)
    }

    @Test
    fun `same or older remote tags do not trigger false updates`() {
        assertEquals(0, GitHubUpdateClient.compareVersions("v2.1.0", "2.1.0"))
        assertEquals(0, GitHubUpdateClient.compareVersions("2.1.0", "v2.1.0"))
        assertTrue(GitHubUpdateClient.compareVersions("v2.0.0", "2.1.0") < 0)
        assertTrue(GitHubUpdateClient.compareVersions("v1.5.0", "2.1.0") < 0)
    }

    @Test
    fun `semantic version comparison handles multi-digit and prerelease tags`() {
        assertTrue(GitHubUpdateClient.compareVersions("v1.10.0", "1.9.0") > 0)
        assertTrue(GitHubUpdateClient.compareVersions("v2.1.0", "2.0.9") > 0)
        assertEquals(0, GitHubUpdateClient.compareVersions("v2.1.0-beta.1", "2.1.0"))
    }

    @Test
    fun `package identity and release version metadata remain update-compatible`() {
        assertEquals("com.aistudio.zedcraft.ytgrow", BuildConfig.APPLICATION_ID)
        assertEquals("khalil4ever/ZEDCraft-", GitHubUpdateClient.DEFAULT_GITHUB_REPO)
        assertTrue("versionCode must be > 17 so existing v1.4.1/v1.5.0/v2.0.0 installs upgrade in-place", BuildConfig.VERSION_CODE > 17)
        assertTrue(
            "versionName must be newer than 2.0.0",
            GitHubUpdateClient.compareVersions(BuildConfig.VERSION_NAME, "2.0.0") > 0
        )
        assertTrue(
            "versionName must be newer than 1.4.1",
            GitHubUpdateClient.compareVersions(BuildConfig.VERSION_NAME, "1.4.1") > 0
        )
    }

    @Test
    fun `sonner toast classifier infers contextual toast kinds accurately`() {
        assertEquals(ZedToastKind.Copied, ZedToast.inferKind("Copied to clipboard"))
        assertEquals(ZedToastKind.Saved, ZedToast.inferKind("Saved title to Vault!"))
        assertEquals(ZedToastKind.Error, ZedToast.inferKind("Would exceed YouTube's 500-char tag limit"))
        assertEquals(ZedToastKind.Success, ZedToast.inferKind("Offline cache refreshed"))
        assertEquals(ZedToastKind.Info, ZedToast.inferKind("Checking GitHub releases"))
    }
}
