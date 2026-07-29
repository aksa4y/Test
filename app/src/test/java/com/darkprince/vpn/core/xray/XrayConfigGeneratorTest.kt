package com.darkprince.vpn.core.xray

import com.google.common.truth.Truth.assertThat
import kotlinx.serialization.json.Json
import org.junit.Test

class XrayConfigGeneratorTest {

    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    @Test
    fun `generate valid Xray config for vless reality server`() {
        val server = ProxyProfile(
            protocol = "vless",
            name = "TestServer",
            host = "server.com",
            port = 443,
            uuid = "test-uuid",
            security = "reality",
            transport = "tcp",
            publicKey = "pubKey",
            shortId = "shortId",
            fingerprint = "chrome",
            sni = "server.com"
        )
        
        val config = XrayConfigGenerator.generate(server, socksPort = 10808)
        
        // Проверяем, что конфиг валидный JSON
        val parsed = json.parseToJsonElement(config)
        assertThat(parsed).isNotNull()
        
        // Проверяем наличие inbound на порту 10808
        assertThat(config).contains("10808")
        assertThat(config).contains("vless")
        assertThat(config).contains("server.com")
    }

    @Test
    fun `generate config with correct outbound for trojan`() {
        val server = ProxyProfile(
            protocol = "trojan",
            name = "TrojanServer",
            host = "trojan.example.com",
            port = 443,
            password = "trojan-pass",
            security = "tls",
            transport = "tcp",
            sni = "trojan.example.com"
        )
        
        val config = XrayConfigGenerator.generate(server, socksPort = 10808)
        
        assertThat(config).contains("trojan")
        assertThat(config).contains("trojan-pass")
        assertThat(config).contains("trojan.example.com")
    }

    @Test
    fun `generate config with ws transport`() {
        val server = ProxyProfile(
            protocol = "vless",
            name = "WSServer",
            host = "ws.example.com",
            port = 443,
            uuid = "uuid",
            security = "tls",
            transport = "ws",
            path = "/websocket",
            hostHeader = "ws.example.com",
            sni = "ws.example.com"
        )
        
        val config = XrayConfigGenerator.generate(server, socksPort = 10808)
        
        assertThat(config).contains("websocket")
        assertThat(config).contains("/websocket")
    }

    @Test
    fun `exclude own app from vpn to prevent loop`() {
        val server = ProxyProfile(
            protocol = "vless",
            name = "Test",
            host = "server.com",
            port = 443,
            uuid = "uuid"
        )
        
        val config = XrayConfigGenerator.generate(server, socksPort = 10808)
        
        // Приложение должно исключать само себя из VPN
        assertThat(config).contains("com.darkprince.vpn")
    }
}