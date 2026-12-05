package com.example

import com.example.data.DzittonRepository
import com.example.data.XoJeChallengeSolver
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun xoJeChallengeSolver_decryptsSlowAesCookie() {
    val keyHex = "f655ba9d09a112d4968c63579db590b4"
    val ivHex = "98344c2eee86c3994890592585b49f80"
    val plainHex = "0123456789abcdef0123456789abcdef"

    val key = keyHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    val iv = ivHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    val plain = plainHex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    val cipher = Cipher.getInstance("AES/CBC/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(iv))
    val encryptedHex = cipher.doFinal(plain).joinToString("") { "%02x".format(it) }

    val sampleChallengeHtml = """
      <html><body><script type="text/javascript" src="/aes.js"></script><script>
      var a=toNumbers("$keyHex"),b=toNumbers("$ivHex"),c=toNumbers("$encryptedHex");
      document.cookie="__test="+toHex(slowAES.decrypt(c,2,a,b))+"; expires=Thu, 31-Dec-37 23:55:55 GMT; path=/";
      location.href="https://dzitton.xo.je/shop/?i=1";
      </script></body></html>
    """.trimIndent()

    val solution = XoJeChallengeSolver.solve(sampleChallengeHtml)
    assertNotNull(solution)
    assertEquals("__test", solution!!.cookieName)
    assertEquals(plainHex, solution.cookieValue)
    assertEquals("https://dzitton.xo.je/shop/?i=1", solution.redirectUrl)
  }

  @Test
  fun normalizeDzUrl_upgradesHttpToHttps() {
    assertEquals(
      "https://dzitton.xo.je/wp-content/uploads/test.jpg",
      DzittonRepository.normalizeDzUrl("http://dzitton.xo.je/wp-content/uploads/test.jpg"),
    )
  }

  @Test
  fun extractDzJson_handlesMinifiedAndTrailingScript() {
    val html = """
      <script>
      window.DZ={"nonce":"abc123","ajax":"https:\/\/dzitton.xo.je\/wp-admin\/admin-ajax.php","products":{"1":{"t":"زيت زيتون {بكر}","p":1800}}};
      console.log('done');
      </script>
    """.trimIndent()
    val extracted = DzittonRepository.extractDzJson(html)
    assertEquals(
      """{"nonce":"abc123","ajax":"https:\/\/dzitton.xo.je\/wp-admin\/admin-ajax.php","products":{"1":{"t":"زيت زيتون {بكر}","p":1800}}}""",
      extracted,
    )
  }
}
