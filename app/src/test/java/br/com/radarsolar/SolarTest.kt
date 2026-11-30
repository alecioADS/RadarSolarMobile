package br.com.radarsolar
import org.junit.Assert.*
import org.junit.Test
class SolarTest {
 @Test fun passwordRejectsWrongCredentialAndUsesUniqueSalt() {
  val salt=Passwords.salt();val second=Passwords.salt();val hash=Passwords.hash("senha-segura",salt)
  assertNotEquals(salt,second)
  assertTrue(Passwords.matches("senha-segura",salt,hash))
  assertFalse(Passwords.matches("senha-errada",salt,hash))
  assertNotEquals(hash,Passwords.hash("senha-segura",second))
 }
 @Test fun scaleRequiresExplicitNoaaField() {
  assertNull(Bulletin("K04W","","NOAA Space Weather Scale descriptions: G1 to G5").scale)
  assertEquals("G2",Bulletin("K06A","","Noaa Scale: G2 - Moderate").scale)
  assertEquals("R2",Bulletin("XRA","","NOAA Scale: R2 - Moderate").scale)
 }
 @Test fun warningIsNotConfirmedOccurrence() {
  assertEquals("Aviso / previsão",Bulletin("K05W","","EXTENDED WARNING: K-index of 5 expected").type)
  assertEquals("Cancelamento",Bulletin("K05W","","CANCEL WARNING:").type)
 }
 @Test fun parserPreservesOriginalAndSortsDescending() {
  val data=BulletinParser.parse("""[{"product_id":"OLD","issue_datetime":"2026-01-01 00:00:00","message":"Original\r\ntext"},{"product_id":"NEW","issue_datetime":"2026-02-01 00:00:00","message":"WARNING: expected"}]""")
  assertEquals("NEW",data.first().product)
  assertEquals("Original\r\ntext",data.last().message)
 }
 @Test fun allTimesHaveExplicitUtcAndSearchIgnoresAccents() {
  assertEquals("30/11/2026 09:51 UTC",displayTime("2026-11-30 09:51:54.837"))
  assertEquals("ejecao",normalized("Ejeção"))
 }
}
