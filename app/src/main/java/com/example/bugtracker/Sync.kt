package com.example.bugtracker
import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import androidx.work.*
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.io.IOException
import java.util.concurrent.TimeUnit

data class IssueDto(val id:String,val title:String,val description:String,val priority:String,val status:String,val creationDate:Long,val isDeleted:Boolean=false)
fun Issue.dto()=IssueDto(id,title,description,priority,status,creationDate,isDeleted)
fun IssueDto.entity()=Issue(id,title,description,priority,status,creationDate,"SYNCED",isDeleted)
interface IssueApi {
 @GET("issues") suspend fun list():List<IssueDto>
 @PUT("issues/{id}") suspend fun put(@Path("id") id:String,@Body issue:IssueDto):Response<Unit>
 @DELETE("issues/{id}") suspend fun delete(@Path("id") id:String):Response<Unit>
}
class BugApp:Application(){
 val db by lazy { Room.databaseBuilder(this,IssueDatabase::class.java,"issues.db").build() }
 val api by lazy { Retrofit.Builder().baseUrl("http://10.0.2.2:8000/").addConverterFactory(GsonConverterFactory.create()).build().create(IssueApi::class.java) }
 val repo by lazy { Repository(db.dao()){schedule(this)} }
}
fun schedule(context:Context){
 val request=OneTimeWorkRequestBuilder<SyncWorker>().setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).setBackoffCriteria(BackoffPolicy.EXPONENTIAL,30,TimeUnit.SECONDS).build()
 WorkManager.getInstance(context).enqueueUniqueWork("issue_sync",ExistingWorkPolicy.APPEND_OR_REPLACE,request)
}
fun temporary(code:Int)=code==408||code==429||code in 500..599
class SyncWorker(context:Context,params:WorkerParameters):CoroutineWorker(context,params){
 override suspend fun doWork():Result {
  val app=applicationContext as BugApp; val dao=app.db.dao(); val api=app.api
  return try {
   for(issue in dao.pending()){
    val response=if(issue.isDeleted) api.delete(issue.id) else api.put(issue.id,issue.dto())
    when {
     response.isSuccessful || (issue.isDeleted && response.code()==404) -> dao.acknowledge(issue.id,issue.revision,"SYNCED")
     temporary(response.code())->return Result.retry()
     else->dao.acknowledge(issue.id,issue.revision,"FAILED")
    }
   }
   val remote=api.list(); val ids=remote.map{it.id}.toSet()
   app.db.withTransaction {
    for(item in remote){val local=dao.find(item.id);if(local==null||local.syncState=="SYNCED"){if(item.isDeleted)dao.purge(item.id) else dao.upsert(item.entity())}}
    for(local in dao.snapshot())if(local.id !in ids && local.syncState=="SYNCED")dao.purge(local.id)
   }
   Result.success()
  }catch(e:IOException){Result.retry()}catch(e:HttpException){if(temporary(e.code()))Result.retry() else Result.failure()}
 }
}
