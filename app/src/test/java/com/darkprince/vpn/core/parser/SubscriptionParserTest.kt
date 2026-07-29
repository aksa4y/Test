package com.darkprince.vpn.core.parser

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SubscriptionParserTest {

    // ===== VLESS ссылки =====
    @Test
    fun `parse vless reality link`() {
        val link = "vless://uuid@server.com:443?type=tcp&security=reality&" +
                "pbk=publicKey&fp=chrome&sid=shortId&sni=server.com#MyVLESS"
        
        val result = SubscriptionParser.parse(link)
        
        assertThat(result).isNotNull()
        assertThat(result!!.protocol).isEqualTo("vless")
        assertThat(result.name).isEqualTo("MyVLESS")
        assertThat(result.host).isEqualTo("server.com")
        assertThat(result.port).isEqualTo(443)
        assertThat(result.security).isEqualTo("reality")
    }

    @Test
    fun `parse vless tls ws link`() {
        val link = "vless://uuid@server.com:443?type=ws&security=tls&" +
                "sni=server.com&path=/ws&host=server.com#VLESS-WS"
        
        val result = SubscriptionParser.parse(link)
        
        assertThat(result!!.protocol).isEqualTo("vless")
        assertThat(result.transport).isEqualTo("ws")
        assertThat(result.path).isEqualTo("/ws")
    }

    // ===== VMess ссылки =====
    @Test
    fun `parse vmess base64 link`() {
        // VMess ссылки кодируются в base64
        val json = """{"v":"2","ps":"MyVMess","add":"server.com","port":"8080",
            "id":"uuid","aid":"0","net":"tcp","type":"none","host":"","path":"",
            "tls":""}"""
        val base64 = java.util.Base64.getEncoder().encodeToString(json.toByteArray())
        val link = "vmess://$base64"
        
        val result = SubscriptionParser.parse(link)
        
        assertThat(result).isNotNull()
        assertThat(result!!.protocol).isEqualTo("vmess")
        assertThat(result.name).isEqualTo("MyVMess")
        assertThat(result.host).isEqualTo("server.com")
        assertThat(result.port).isEqualTo(8080)
    }

    // ===== Trojan ссылки =====
    @Test
    fun `parse trojan link`() {
        val link = "trojan://password@server.com:443?sni=server.com#MyTrojan"
        
        val result = SubscriptionParser.parse(link)
        
        assertThat(result!!.protocol).isEqualTo("trojan")
        assertThat(result.password).isEqualTo("password")
        assertThat(result.name).isEqualTo("MyTrojan")
    }

    // ===== Shadowsocks ссылки =====
    @Test
    fun `parse shadowsocks link`() {
        // Формат: ss://base64(method:password)@host:port#name
        val credentials = java.util.Base64.getEncoder()
            .encodeToString("chacha20-ietf-poly1305:password".toByteArray())
        val link = "ss://$credentials@server.com:8388#MySS"
        
        val result = SubscriptionParser.parse(link)
        
        assertThat(result!!.protocol).isEqualTo("ss")
        assertThat(result.method).isEqualTo("chacha20-ietf-poly1305")
        assertThat(result.password).isEqualTo("password")
    }

    // ===== Ошибки парсинга =====
    @Test
    fun `return null for invalid link`() {
        assertThat(SubscriptionParser.parse("invalid-link")).isNull()
        assertThat(SubscriptionParser.parse("")).isNull()
        assertThat(SubscriptionParser.parse("ftp://not-supported")).isNull()
    }

    @Test
    fun `parse subscription list with multiple servers`() {
        val subscription = """
            vless://uuid1@server1.com:443?type=tcp#Server1
            trojan://pass@server2.com:443#Server2
            ss://${java.util.Base64.getEncoder().encodeToString("aes-256-gcm:pass".toByteArray())}@server3.com:8388#Server3
        """.trimIndent()
        
        val servers = SubscriptionParser.parseSubscription(subscription)
        
        assertThat(servers).hasSize(3)
        assertThat(servers[0].name).isEqualTo("Server1")
        assertThat(servers[1].name).isEqualTo("Server2")
        assertThat(servers[2].name).isEqualTo("Server3")
    }
}