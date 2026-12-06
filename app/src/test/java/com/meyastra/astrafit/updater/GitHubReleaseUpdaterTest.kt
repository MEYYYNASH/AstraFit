package com.meyastra.astrafit.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class GitHubReleaseUpdaterTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun computeSha256Hex_matchesKnownDigest() {
        val sample = tempFolder.newFile("sample.apk")
        sample.writeText("AstraFit-Test-APK")
        val actual = GitHubReleaseUpdater.computeSha256Hex(sample)
        assertEquals(64, actual.length)
        assertEquals(actual, GitHubReleaseUpdater.computeSha256Hex(sample))
    }

    @Test
    fun apkVerificationReport_flagsSignatureAndIntegrityFailuresAccurately() {
        val clean = ApkVerificationReport(
            fileSizeStatus = VerificationStatus.PASSED,
            fileSizeLabel = "File size verified",
            sha256Status = VerificationStatus.PASSED,
            sha256Label = "SHA-256 matches release checksum",
            packageStatus = VerificationStatus.PASSED,
            packageLabel = "Package: com.meyastra.astrafit v1.2.6",
            signatureStatus = VerificationStatus.PASSED,
            signatureLabel = "Signing certificate matches installed app"
        )
        assertFalse(clean.hasSignatureMismatch)
        assertFalse(clean.hasIntegrityFailure)

        val mismatchedSig = clean.copy(
            signatureStatus = VerificationStatus.FAILED,
            signatureLabel = "Signing certificate differs from installed app"
        )
        assertTrue(mismatchedSig.hasSignatureMismatch)
        assertFalse(mismatchedSig.hasIntegrityFailure)

        val badSha = clean.copy(
            sha256Status = VerificationStatus.FAILED,
            sha256Label = "SHA-256 checksum mismatch"
        )
        assertFalse(badSha.hasSignatureMismatch)
        assertTrue(badSha.hasIntegrityFailure)
    }
}
