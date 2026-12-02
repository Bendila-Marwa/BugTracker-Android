package com.example.bugtracker
import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.*
import kotlinx.coroutines.launch

class EditorModel(private val state:SavedStateHandle):ViewModel(){
 fun get(key:String,default:String="")=state.get<String>(key)?:default
 fun set(key:String,value:String){state[key]=value}
 fun clear(){for(k in listOf("id","title","description","priority","status"))state.remove<String>(k)}
}
class MainActivity:ComponentActivity(){
 private val model:EditorModel by viewModels()
 private val repo get()=(application as BugApp).repo
 override fun onResume(){super.onResume();schedule(this)}
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(24,32,24,24)}
  val scroll=ScrollView(this);scroll.addView(root);setContentView(scroll)
  root.addView(TextView(this).apply{text="Bug Tracker";textSize=26f})
  fun field(key:String,hintText:String,default:String=""):EditText=EditText(this).apply{
   hint=hintText;setText(model.get(key,default));root.addView(this)
   addTextChangedListener(object:android.text.TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){model.set(key,s.toString())};override fun afterTextChanged(s:android.text.Editable?){}})
  }
  val title=field("title","Title");val description=field("description","Description");val priority=field("priority","Priority","Medium");val status=field("status","Status","Open")
  fun button(label:String,action:()->Unit)=Button(this).apply{text=label;setOnClickListener{action()};root.addView(this)}
  fun reset(){model.clear();title.setText("");description.setText("");priority.setText("Medium");status.setText("Open")}
  val save=Button(this).apply{text="Save issue"};root.addView(save)
  save.setOnClickListener{
   if(title.text.isBlank()||description.text.isBlank()){title.error="Required";description.error="Required";return@setOnClickListener}
   save.isEnabled=false
   lifecycleScope.launch{try{
    val id=model.get("id");val issue=Issue(title=title.text.toString(),description=description.text.toString(),priority=priority.text.toString(),status=status.text.toString())
    if(id.isBlank())repo.create(issue) else repo.update(issue.copy(id=id));reset()
   }catch(e:android.database.sqlite.SQLiteException){Toast.makeText(this@MainActivity,"Save failed; draft retained",Toast.LENGTH_LONG).show()}finally{save.isEnabled=true}}
  }
  button("Clear draft"){reset()};button("Retry failed sync"){lifecycleScope.launch{repo.retry()}};button("Refresh"){schedule(this)}
  val list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};root.addView(list)
  lifecycleScope.launch{repeatOnLifecycle(Lifecycle.State.STARTED){repo.issues.collect{items->
   list.removeAllViews();for(issue in items){
    list.addView(TextView(this@MainActivity).apply{text="${issue.title}\n${issue.description}\n${issue.priority} · ${issue.status} · ${issue.syncState}";textSize=16f})
    list.addView(Button(this@MainActivity).apply{text="Edit";setOnClickListener{model.set("id",issue.id);title.setText(issue.title);description.setText(issue.description);priority.setText(issue.priority);status.setText(issue.status)}})
    list.addView(Button(this@MainActivity).apply{text="Delete";setOnClickListener{lifecycleScope.launch{repo.delete(issue.id)}}})
   }
  }}}
 }
}
