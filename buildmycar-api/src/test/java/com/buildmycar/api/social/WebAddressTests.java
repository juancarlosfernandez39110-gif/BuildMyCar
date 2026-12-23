package com.buildmycar.api.social;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class WebAddressTests {

	@Test
	void buildsTheAddressOfAQr() {
		assertThat(new WebAddress(" https://www.ejemplo.com/ ").ofQr("abc")).isEqualTo("https://www.ejemplo.com/qr/abc");
	}

	@ParameterizedTest
	@ValueSource(strings = { "http://localhost:5173", "http://127.0.0.1", "http://192.168.1.20:5173", "http://10.0.2.2",
			"http://172.20.0.1", "http://mi-pc:5173", "http://mi-pc.local", "http://[::1]:5173" })
	void knowsWhichAddressesNobodyElseCanOpen(String url) {
		assertThat(new WebAddress(url).isLocal()).isTrue();
	}

	@ParameterizedTest
	@ValueSource(strings = { "https://buildmycar.example", "https://10.ejemplo.com", "http://172.40.0.1" })
	void anyOtherAddressIsPublic(String url) {
		assertThat(new WebAddress(url).isLocal()).isFalse();
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "www.ejemplo.com", "ftp://ejemplo.com", "https://ejemplo.com/web", "https://a b.com" })
	void rejectsWhatIsNotAnAddress(String url) {
		assertThatThrownBy(() -> new WebAddress(url)).hasMessageContaining("WEB_URL");
	}
}
