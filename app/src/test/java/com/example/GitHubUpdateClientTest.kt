package com.example

import com.example.data.remote.GitHubUpdateClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdateClientTest {

    @Test
    fun `older installed v1_4_1 detects v1_5_0 as newer update`() {
        assertTrue(GitHubUpdateClient.compareVersions("v1.5.0", "1.4.1") > 0)
        assertTrue(GitHubUpdateClient.compareVersions("1.5.0", "v1.4.1") > 0)
        assertTrue(GitHubUpdateClient.compareVersions("v1.5.0", "1.3.5") > 0)
    }

    @Test
    fun `same or older remote tags do not trigger false updates`() {
        assertEquals(0, GitHubUpdateClient.compareVersions("v1.5.0", "1.5.0"))
        assertEquals(0, GitHubUpdateClient.compareVersions("1.5.0", "v1.5.0"))
        assertTrue(GitHubUpdateClient.compareVersions("v1.4.1", "1.5.0") < 0)
    }

    @Test
    fun `semantic version comparison handles multi-digit and prerelease tags`() {
        assertTrue(GitHubUpdateClient.compareVersions("v1.10.0", "1.9.0") > 0)
        assertTrue(GitHubUpdateClient.compareVersions("v2.0.0", "1.9.9") > 0)
        assertEquals(0, GitHubUpdateClient.compareVersions("v1.5.0-beta.1", "1.5.0"))
    }

    @Test
    fun `package identity and release version metadata remain update-compatible`() {
        assertEquals("com.aistudio.zedcraft.ytgrow", BuildConfig.APPLICATION_ID)
        assertEquals("khalil4ever/ZEDCraft-", GitHubUpdateClient.DEFAULT_GITHUB_REPO)
        assertTrue("versionCode must be > 15 so existing v1.4.1 installs upgrade in-place", BuildConfig.VERSION_CODE > 15)
        assertTrue(
            "versionName must be newer than 1.4.1",
            GitHubUpdateClient.compareVersions(BuildConfig.VERSION_NAME, "1.4.1") > 0
        )
    }
}
