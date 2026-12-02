package com.example.bugtracker
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID
@Entity(tableName="issues")
data class Issue(@PrimaryKey val id:String=UUID.randomUUID().toString(), val title:String, val description:String, val priority:String="Medium", val status:String="Open", val creationDate:Long=System.currentTimeMillis(), val syncState:String="PENDING", val isDeleted:Boolean=false, val revision:Long=0)
@Dao interface IssueDao {
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun upsert(issue:Issue)
 @Query("SELECT * FROM issues WHERE isDeleted=0 ORDER BY creationDate DESC") fun observe():Flow<List<Issue>>
 @Query("SELECT * FROM issues") suspend fun snapshot():List<Issue>
 @Query("SELECT * FROM issues WHERE id=:id") suspend fun find(id:String):Issue?
 @Query("SELECT * FROM issues WHERE syncState='PENDING'") suspend fun pending():List<Issue>
 @Query("UPDATE issues SET title=:title, description=:description, priority=:priority, status=:status, revision=revision+1, syncState='PENDING' WHERE id=:id AND isDeleted=0") suspend fun update(id:String,title:String,description:String,priority:String,status:String)
 @Query("UPDATE issues SET isDeleted=1, revision=revision+1, syncState='PENDING' WHERE id=:id") suspend fun delete(id:String)
 @Query("UPDATE issues SET syncState=:state WHERE id=:id AND revision=:revision") suspend fun acknowledge(id:String,revision:Long,state:String)
 @Query("DELETE FROM issues WHERE id=:id AND syncState='SYNCED'") suspend fun purge(id:String)
 @Query("UPDATE issues SET syncState='PENDING' WHERE syncState='FAILED'") suspend fun retry()
}
@Database(entities=[Issue::class],version=1,exportSchema=false) abstract class IssueDatabase:RoomDatabase(){abstract fun dao():IssueDao}
class Repository(private val dao:IssueDao,private val schedule:()->Unit){
 val issues=dao.observe()
 suspend fun create(issue:Issue){dao.upsert(issue);schedule()}
 suspend fun update(issue:Issue){dao.update(issue.id,issue.title,issue.description,issue.priority,issue.status);schedule()}
 suspend fun delete(id:String){dao.delete(id);schedule()}
 suspend fun retry(){dao.retry();schedule()}
}
