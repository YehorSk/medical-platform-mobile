package com.yehorsk.medical_platform_mobile.testing

import com.yehorsk.medical_platform_mobile.core.data.datastore.Crypto
import kotlin.io.path.createTempDirectory

object TestCrypto {
    init {
        val home = System.getProperty("user.home")
        System.setProperty("user.home", createTempDirectory("crypto-test").toString())
        Crypto.encrypt(byteArrayOf(1))
        System.setProperty("user.home", home)
    }

    fun useTemporaryKey() = Unit
}
