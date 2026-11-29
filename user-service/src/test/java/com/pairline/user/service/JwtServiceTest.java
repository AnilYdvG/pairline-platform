package com.pairline.user.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import io.jsonwebtoken.JwtException;

public class JwtServiceTest {

	// Test-only secret (at least 32 bytes). Never used by the running app.
	private static final String TEST_SECRET = "test-secret=-for-junit-only-0123456789abcdef";

	@Test
	void validTokenReturnsSubject() {
		JwtService jwt = new JwtService(TEST_SECRET, 3600L);
		String token = jwt.createToken("mohan@test.com");
		
		assertEquals("mohan@test.com", jwt.validateAndGetSubject(token));
	}

	@Test
	void tamperedTokenIsRejected() {
		JwtService jwt = new JwtService(TEST_SECRET, 3600L);
		String token = jwt.createToken("mohan@test.com");

		// change the last character of the signature.
		char last = token.charAt(token.length() - 1);
		String tampered = token.substring(0, token.length() - 1) + (last == 'A' ? 'B' : 'A');

		assertThrows(JwtException.class, () -> jwt.validateAndGetSubject(tampered));
	}
	
	@Test
	void expiredTokenIsRejected() {
		// A negative lifetime creates a token that is already expired.
		JwtService jwt = new JwtService(TEST_SECRET, -10L);
		String token = jwt.createToken("mohan@test.com");
		
		assertThrows(JwtException.class, () -> jwt.validateAndGetSubject(token));
	}
}
