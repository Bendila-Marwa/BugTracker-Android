package com.example.bugtracker
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.runner.RunWith
@RunWith(AndroidJUnit4::class) class RoomTest {
 @Test fun crudAndPendingDeletion()=runBlocking {
  val db=Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext,IssueDatabase::class.java).build()
  try{val dao=db.dao();val issue=Issue(title="Login",description="Button fails");dao.upsert(issue);Assert.assertEquals("Login",dao.find(issue.id)?.title);dao.update(issue.id,"Fixed","Updated","High","Closed");Assert.assertEquals("Closed",dao.find(issue.id)?.status);dao.delete(issue.id);Assert.assertTrue(dao.pending().single().isDeleted);dao.acknowledge(issue.id,2,"SYNCED");dao.purge(issue.id);Assert.assertNull(dao.find(issue.id))}finally{db.close()}
 }
}
