package meigo.tulpar.server.apg

import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SignatureVerifierTest {

    private val keysDir: File = Files.createTempDirectory("tulpar-keys-test").toFile()
    private val data = "package-bytes".toByteArray()

    @AfterTest
    fun cleanup() = keysDir.deleteRecursively().let {}

    @Test
    fun `valid signature from a catalog key passes`() {
        val key = ApgTestFixtures.newSigningKey()
        ApgTestFixtures.writePublicKey(keysDir, "pkg.apg.pub.key", key)
        assertTrue(SignatureVerifier(keysDir).verify(data, ApgTestFixtures.sign(key, data)))
    }

    @Test
    fun `signature from an unknown key fails`() {
        ApgTestFixtures.writePublicKey(keysDir, "a.pub.key", ApgTestFixtures.newSigningKey())
        val other = ApgTestFixtures.newSigningKey()
        assertFalse(SignatureVerifier(keysDir).verify(data, ApgTestFixtures.sign(other, data)))
    }

    @Test
    fun `signature over different bytes fails`() {
        val key = ApgTestFixtures.newSigningKey()
        ApgTestFixtures.writePublicKey(keysDir, "a.pub.key", key)
        assertFalse(SignatureVerifier(keysDir).verify("other".toByteArray(), ApgTestFixtures.sign(key, data)))
    }

    @Test
    fun `signature of wrong length fails`() {
        val key = ApgTestFixtures.newSigningKey()
        ApgTestFixtures.writePublicKey(keysDir, "a.pub.key", key)
        assertFalse(SignatureVerifier(keysDir).verify(data, "short".toByteArray()))
    }

    @Test
    fun `files without key suffix are ignored`() {
        val key = ApgTestFixtures.newSigningKey()
        ApgTestFixtures.writePublicKey(keysDir, "a.pub", key)
        assertFalse(SignatureVerifier(keysDir).verify(data, ApgTestFixtures.sign(key, data)))
    }

    @Test
    fun `missing keys directory fails`() {
        val key = ApgTestFixtures.newSigningKey()
        assertFalse(SignatureVerifier(File(keysDir, "absent")).verify(data, ApgTestFixtures.sign(key, data)))
    }
}
