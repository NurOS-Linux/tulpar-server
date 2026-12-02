package meigo.tulpar.server.apg

import org.bouncycastle.crypto.params.Ed25519PublicKeyParameters
import org.bouncycastle.crypto.signers.Ed25519phSigner
import java.io.File

class SignatureVerifier(private val keysDir: File) {

    fun verify(apgBytes: ByteArray, sigBytes: ByteArray): Boolean {
        if (sigBytes.size != SIGNATURE_SIZE) return false
        return loadKeys().any { key -> verifyWith(key, apgBytes, sigBytes) }
    }

    private fun loadKeys(): List<ByteArray> =
        keysDir.listFiles { f -> f.isFile && f.name.endsWith("key") }
            .orEmpty()
            .map { it.readBytes() }
            .filter { it.size >= KEY_SIZE }
            .map { it.copyOf(KEY_SIZE) }

    private fun verifyWith(key: ByteArray, apgBytes: ByteArray, sigBytes: ByteArray): Boolean {
        val verifier = Ed25519phSigner(ByteArray(0))
        verifier.init(false, Ed25519PublicKeyParameters(key, 0))
        verifier.update(apgBytes, 0, apgBytes.size)
        return verifier.verifySignature(sigBytes)
    }

    private companion object {
        const val SIGNATURE_SIZE = 64
        const val KEY_SIZE = 32
    }
}
