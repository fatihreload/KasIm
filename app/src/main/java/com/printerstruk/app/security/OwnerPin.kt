package com.printerstruk.app.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * PIN pemilik toko: melindungi riwayat penjualan agar tidak bisa dihapus / diubah sembarang orang.
 * PIN tidak disimpan apa adanya, hanya hasil hash-nya (PBKDF2 + salt acak).
 */
object OwnerPin {

    const val MIN_LENGTH = 4
    const val MAX_LENGTH = 6
    const val RECOVERY_LENGTH = 8

    /** Huruf & angka yang tidak mudah tertukar (tanpa 0/O dan 1/I). */
    private const val RECOVERY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val ITERATIONS = 10_000

    fun isValidPin(pin: String): Boolean = pin.length in MIN_LENGTH..MAX_LENGTH && pin.all { it in '0'..'9' }

    /** PIN yang terlalu mudah ditebak: angka sama semua (1111) atau berurutan (1234, 9876). */
    fun isWeak(pin: String): Boolean {
        if (pin.length < 2) return true
        if (pin.all { it == pin[0] }) return true
        val steps = pin.zipWithNext { a, b -> b - a }.toSet()
        return steps == setOf(1) || steps == setOf(-1)
    }

    fun newSalt(random: SecureRandom): String = ByteArray(16).also { random.nextBytes(it) }.toHex()

    fun hash(secret: String, saltHex: String): String {
        val spec = PBEKeySpec(secret.toCharArray(), saltHex.hexToBytes(), ITERATIONS, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded.toHex()
        } finally {
            spec.clearPassword()
        }
    }

    fun matches(secret: String, saltHex: String, expectedHex: String): Boolean =
        MessageDigest.isEqual(hash(secret, saltHex).toByteArray(), expectedHex.toByteArray())

    /** Kode pemulihan, misalnya "K7QM-3XTP". */
    fun newRecoveryCode(random: SecureRandom): String {
        val raw = (1..RECOVERY_LENGTH).map { RECOVERY_ALPHABET[random.nextInt(RECOVERY_ALPHABET.length)] }
            .joinToString("")
        return raw.substring(0, 4) + "-" + raw.substring(4)
    }

    /** Menyamakan ketikan kode pemulihan: huruf besar, tanpa spasi / tanda hubung. */
    fun normalizeRecovery(input: String): String =
        input.uppercase().filter { it in RECOVERY_ALPHABET }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it.toInt() and 0xff) }

    private fun String.hexToBytes(): ByteArray =
        ByteArray(length / 2) { i -> substring(i * 2, i * 2 + 2).toInt(16).toByte() }
}

/** Status percobaan PIN yang salah. */
data class PinLockState(val failures: Int = 0, val lockUntil: Long = 0L, val lockCount: Int = 0)

/**
 * Pembatasan percobaan: setelah [MAX_ATTEMPTS] kali salah, PIN dikunci 5 menit.
 * Setiap kunci berikutnya dua kali lebih lama (maksimal 24 jam), jadi PIN tidak bisa ditebak satu per satu.
 */
object PinLock {

    const val MAX_ATTEMPTS = 5
    private const val BASE_LOCK_MS = 5 * 60_000L
    private const val MAX_LOCK_MS = 24 * 60 * 60_000L

    fun remainingMs(state: PinLockState, now: Long): Long = (state.lockUntil - now).coerceAtLeast(0L)

    fun attemptsLeft(state: PinLockState): Int = (MAX_ATTEMPTS - state.failures).coerceAtLeast(0)

    fun onFailure(state: PinLockState, now: Long): PinLockState {
        val failures = state.failures + 1
        if (failures < MAX_ATTEMPTS) return state.copy(failures = failures)
        val factor = 1L shl state.lockCount.coerceAtMost(20)
        val duration = (BASE_LOCK_MS * factor).coerceAtMost(MAX_LOCK_MS)
        return PinLockState(failures = 0, lockUntil = now + duration, lockCount = state.lockCount + 1)
    }

    fun onSuccess(): PinLockState = PinLockState()
}

sealed class PinCheck {
    object Ok : PinCheck()
    object NotSet : PinCheck()
    data class Wrong(val attemptsLeft: Int) : PinCheck()
    data class Locked(val remainingMs: Long) : PinCheck()
}

/** Tempat menyimpan data PIN (di aplikasi: SharedPreferences). */
interface KeyValueStore {
    fun getString(key: String): String?
    fun getLong(key: String): Long
    fun write(strings: Map<String, String?> = emptyMap(), longs: Map<String, Long> = emptyMap())
}

class OwnerPinManager(
    private val kv: KeyValueStore,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val random: SecureRandom = SecureRandom()
) {

    val isSet: Boolean get() = kv.getString(PIN_HASH) != null && kv.getString(PIN_SALT) != null

    /** Menyimpan PIN baru dan membuat kode pemulihan baru (dikembalikan untuk ditunjukkan sekali). */
    fun setPin(pin: String): String {
        require(OwnerPin.isValidPin(pin)) { "PIN harus ${OwnerPin.MIN_LENGTH}–${OwnerPin.MAX_LENGTH} angka." }
        val salt = OwnerPin.newSalt(random)
        val code = OwnerPin.newRecoveryCode(random)
        val recoverySalt = OwnerPin.newSalt(random)
        kv.write(
            strings = mapOf(
                PIN_SALT to salt,
                PIN_HASH to OwnerPin.hash(pin, salt),
                REC_SALT to recoverySalt,
                REC_HASH to OwnerPin.hash(OwnerPin.normalizeRecovery(code), recoverySalt)
            ),
            longs = lockLongs(PinLock.onSuccess())
        )
        return code
    }

    fun checkPin(pin: String): PinCheck = check(PIN_SALT, PIN_HASH, pin)

    fun checkRecovery(code: String): PinCheck = check(REC_SALT, REC_HASH, OwnerPin.normalizeRecovery(code))

    fun lockRemainingMs(): Long = PinLock.remainingMs(lockState(), clock())

    private fun check(saltKey: String, hashKey: String, secret: String): PinCheck {
        val salt = kv.getString(saltKey)
        val hash = kv.getString(hashKey)
        if (salt == null || hash == null) return PinCheck.NotSet
        val now = clock()
        val state = lockState()
        val remaining = PinLock.remainingMs(state, now)
        if (remaining > 0L) return PinCheck.Locked(remaining)

        return if (secret.isNotEmpty() && OwnerPin.matches(secret, salt, hash)) {
            kv.write(longs = lockLongs(PinLock.onSuccess()))
            PinCheck.Ok
        } else {
            val next = PinLock.onFailure(state, now)
            kv.write(longs = lockLongs(next))
            if (next.lockUntil > now) PinCheck.Locked(next.lockUntil - now) else PinCheck.Wrong(PinLock.attemptsLeft(next))
        }
    }

    private fun lockState(): PinLockState = PinLockState(
        failures = kv.getLong(FAILURES).toInt(),
        lockUntil = kv.getLong(LOCK_UNTIL),
        lockCount = kv.getLong(LOCK_COUNT).toInt()
    )

    private fun lockLongs(s: PinLockState): Map<String, Long> = mapOf(
        FAILURES to s.failures.toLong(),
        LOCK_UNTIL to s.lockUntil,
        LOCK_COUNT to s.lockCount.toLong()
    )

    companion object {
        private const val PIN_SALT = "pin_salt"
        private const val PIN_HASH = "pin_hash"
        private const val REC_SALT = "recovery_salt"
        private const val REC_HASH = "recovery_hash"
        private const val FAILURES = "pin_failures"
        private const val LOCK_UNTIL = "pin_lock_until"
        private const val LOCK_COUNT = "pin_lock_count"
    }
}
