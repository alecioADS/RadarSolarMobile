package br.com.radarsolar
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
@RunWith(AndroidJUnit4::class)
class DatabaseTest {
 @Test fun eventsAreIsolatedAndDoubleSaveIsIgnored() = runBlocking {
  val db=Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(),SolarDb::class.java).build()
  try {
   val dao=db.dao()
   val first=dao.insert(Account(name="Ana",email="ana@example.com",salt="test",hash="test"))
   val second=dao.insert(Account(name="Bia",email="bia@example.com",salt="test",hash="test"))
   val event=SavedEvent(accountId=first,title="Registro de teste",note="Anotação offline",product="TEST",issued="2026-01-01 00:00:00",message="Dados de teste, não operacionais")
   assertTrue(dao.save(event)>0)
   assertEquals(-1L,dao.save(event))
   assertEquals(1,dao.events(first).first().size)
   assertTrue(dao.events(second).first().isEmpty())
   assertEquals(event.message,dao.events(first).first().single().message)
  } finally { db.close() }
 }
}
