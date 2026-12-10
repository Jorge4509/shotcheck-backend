package com.shotcheck.infrastructure.adapter.out.security

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseToken
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class FirebaseAuthAdapter {

    private val log = LoggerFactory.getLogger(FirebaseAuthAdapter::class.java)

    /**
     * Validates a Firebase ID token and returns the decoded token.
     * Throws FirebaseAuthException if the token is invalid/revoked/expired.
     */
    fun verifyIdToken(idToken: String): FirebaseToken {
        val decoded = FirebaseAuth.getInstance().verifyIdToken(idToken)
        log.info("Firebase token verified uidHash={}", decoded.uid.hashCode())
        return decoded
    }
}
