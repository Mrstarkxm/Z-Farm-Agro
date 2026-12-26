package com.zfarmagro.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity:Activity() {
 private lateinit var db:Db
 private lateinit var page:LinearLayout
 private var fieldId=-1L
 private var photo:Uri?=null
 private fun dp(x:Int)= (x*resources.displayMetrics.density).toInt()
 override fun onCreate(b:Bundle?){super.onCreate(b);db=Db(this);dashboard()}
 private fun start(title:String):LinearLayout {
  page=LinearLayout(this).apply{orientation=1;setPadding(dp(14),dp(12),dp(14),dp(20));setBackgroundColor(0xFFF3F6F1.toInt())}
  val sc=ScrollView(this);sc.addView(page);setContentView(sc)
  label("Z FARM AGRO",23,true,0xFF176B45.toInt());label(title,18,true);return page
 }
 private fun label(s:String,size:Int=14,b:Boolean=false,color:Int=0xFF24352B.toInt(),into:LinearLayout=page){
  into.addView(TextView(this).apply{text=s;textSize=size.toFloat();setTextColor(color);if(b)setTypeface(null,1);setPadding(0,dp(5),0,dp(5))})
 }
 private fun btn(s:String,into:LinearLayout=page,run:()->Unit){
  into.addView(Button(this).apply{text=s;isAllCaps=false;setOnClickListener{run()}})
 }
 private fun input(title:String,hint:String="",value:String="",into:LinearLayout=page):EditText {
  label(title,13,true,into=into)
  return EditText(this).apply{this.hint=hint;setText(value);textSize=14f;setSingleLine(true);into.addView(this)}
 }
 private fun pick(title:String,items:Array<String>):Spinner {
  label(title,13,true);return Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,items);page.addView(this)}
 }
 private fun dashboard(){
  val p=start("Farm Dashboard");val fs=db.fields()
  label("Total area: ${fs.sumOf{it.acres}} acres     •     Fields: ${fs.size}",15,true,0xFF176B45.toInt())
  btn("+ Add New Acre / Field"){addField()}
  if(fs.isEmpty())label("No fields added. Register each acre separately.")
  fs.forEach { f ->
   val logs=db.logs(f.id);val last=logs.firstOrNull{it.type=="Irrigation"}?.date?:f.sow
   val next=try{val d=SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(last)!!;val c=Calendar.getInstance();c.time=d;c.add(Calendar.DAY_OF_YEAR,f.interval);SimpleDateFormat("yyyy-MM-dd",Locale.US).format(c.time)}catch(_:Exception){"Not calculated"}
   val box=LinearLayout(this).apply{orientation=1;setPadding(dp(10),dp(8),dp(10),dp(8));setBackgroundColor(-1)}
   p.addView(box,LinearLayout.LayoutParams(-1,-2).apply{setMargins(0,dp(7),0,dp(7))})
   label(f.name,18,true,0xFF176B45.toInt(),box)
   label("${f.block} • ${f.acres} acre(s) • ${f.crop} ${f.variety}",13,false,into=box)
   label("Sowing: ${f.sow} • Last irrigation: $last • Next due: $next",13,true,into=box)
   label("Activities: ${logs.size} • Latest fertilizer: ${logs.firstOrNull{it.type=="Fertilizer"}?.item?: "—"} • Latest spray: ${logs.firstOrNull{it.type=="Spray"}?.item?: "—"}",12,false,into=box)
   btn("Open Complete Acre History",box){fieldId=f.id;detail()}
  }
  btn("Yearly Crop Comparison"){compare()}
 }
 private fun addField(){
  val p=start("Register New Acre")
  val n=input("Acre / Field Name","e.g. Canal Side Acre 1")
  val block=input("Block / Location","North Block")
  val area=input("Area (acres)","1","1")
  val crop=pick("Crop",arrayOf("Wheat","Cotton","Sugarcane","Mango","Rice","Other"))
  val variety=input("Variety","Seed or crop variety")
  val sow=input("Sowing / Start date (YYYY-MM-DD)","2026-10-25")
  val interval=input("Irrigation interval (days)","18","18")
  val notes=input("Notes","Soil, seed and other information")
  btn("Save Acre"){if(n.text.isBlank()){n.error="Required";return@btn};db.addField(n.text.toString(),block.text.toString(),area.text.toString().toDoubleOrNull()?:1.0,crop.selectedItem.toString(),variety.text.toString(),sow.text.toString(),interval.text.toString().toIntOrNull()?:18,notes.text.toString());dashboard()}
  btn("Back to Dashboard"){dashboard()}
 }
 private fun detail(){
  val f=db.field(fieldId)?:return dashboard();val p=start("Complete Acre History")
  label(f.name,21,true,0xFF176B45.toInt());label("${f.block} • ${f.acres} acre(s) • ${f.crop} • ${f.variety}")
  label("Sowing: ${f.sow} • Irrigation cycle: ${f.interval} days • ${f.notes}")
  val logs=db.logs(f.id);val last=logs.firstOrNull{it.type=="Irrigation"}?.date?:f.sow
  label("Last irrigation: $last",14,true,0xFF176B45.toInt())
  btn("+ Add Activity / Water / Fertilizer / Spray"){addLog(f)}
  label("FULL ACTIVITY HISTORY",17,true,0xFF176B45.toInt())
  if(logs.isEmpty())label("No activity recorded yet.")
  logs.forEach { x ->
   val card=LinearLayout(this).apply{orientation=1;setPadding(dp(8),dp(6),dp(8),dp(6));setBackgroundColor(-1)}
   p.addView(card,LinearLayout.LayoutParams(-1,-2).apply{setMargins(0,dp(4),0,dp(4))})
   label("${x.date} • ${x.type}",15,true,0xFF176B45.toInt(),card)
   label("${x.item} ${x.brand} • ${x.qty} • ${x.purpose}",13,false,into=card)
   label("Worker: ${x.worker} • ${x.hours} hours • Machine: ${x.machine}",13,false,into=card)
   label("Diesel: ${x.diesel} L • Labour: PKR ${x.labour} • Other: PKR ${x.other} • Revenue: PKR ${x.revenue}",12,false,into=card)
   label("Time: ${x.start}-${x.end} • Crop stage: ${x.stage}",12,false,into=card)
   if(x.photo.isNotBlank())label("Photo saved: ${x.photo}",11,false,into=card)
   label(x.notes,12,false,into=card)
  }
  btn("Back to Dashboard"){dashboard()}
 }
 private fun addLog(f:Field){
  photo=null
  val p=start("New Activity — ${f.name}")
  val type=pick("Activity type",arrayOf("Irrigation","Fertilizer","Spray","Sowing","Weeding","Inspection","Crop Stage","Machinery","Harvest","Other"))
  val date=input("Date (YYYY-MM-DD)","2026-12-25",SimpleDateFormat("yyyy-MM-dd",Locale.US).format(Date()))
  val st=input("Start time","08:00");val en=input("End time","10:00")
  val item=input("Input / Product / Task","Urea, pesticide, irrigation...")
  val brand=input("Brand / Company","Manufacturer")
  val qty=input("Quantity and unit","1 bag, 2 kg...")
  val purpose=input("Purpose","Nutrient application, pest control...")
  val stage=input("Crop stage","Tillering, flowering...")
  val worker=input("Worker name","Individual worker")
  val hours=input("Worker hours","3","0")
  val machine=input("Machine / Tractor / Tube well","Equipment name")
  val diesel=input("Diesel (litres)","0","0")
  val labour=input("Labour expense (PKR)","0","0")
  val other=input("Other expense (PKR)","0","0")
  val revenue=input("Crop revenue (PKR)","0","0")
  val notes=input("Observation / Notes","Crop condition, issue...")
  btn("Attach Photo") {
    val photoIntent = Intent(Intent.ACTION_OPEN_DOCUMENT)
    photoIntent.type = "image/*"
    photoIntent.addCategory(Intent.CATEGORY_OPENABLE)
    startActivityForResult(photoIntent, 9)
}
  btn("Save Activity"){db.addLog(f.id,type.selectedItem.toString(),date.text.toString(),st.text.toString(),en.text.toString(),item.text.toString(),brand.text.toString(),qty.text.toString(),purpose.text.toString(),stage.text.toString(),worker.text.toString(),hours.text.toString().toDoubleOrNull()?:0.0,machine.text.toString(),diesel.text.toString().toDoubleOrNull()?:0.0,labour.text.toString().toDoubleOrNull()?:0.0,other.text.toString().toDoubleOrNull()?:0.0,revenue.text.toString().toDoubleOrNull()?:0.0,photo?.toString()?:"",notes.text.toString());detail()}
  btn("Cancel"){detail()}
 }
 @Deprecated("Photo picker callback")
 override fun onActivityResult(req:Int,res:Int,data:Intent?){super.onActivityResult(req,res,data);if(req==9&&res==RESULT_OK){photo=data?.data;photo?.let{try{contentResolver.takePersistableUriPermission(it,Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(_:Exception){}};Toast.makeText(this,"Photo attached to next activity",Toast.LENGTH_SHORT).show()}}
 private fun compare(){
  val p=start("Yearly Crop Comparison");val fs=db.fields()
  if(fs.isEmpty()){label("Add an acre first.");btn("Back"){dashboard()};return}
  val choose=pick("Select acre",fs.map{it.name}.toTypedArray())
  val year=input("Previous year","2024","2024");val crop=input("Crop","Wheat")
  val sow=input("Sowing date","2024-11-01");val harvest=input("Harvest date","2025-04-15")
  val yield=input("Yield / Production","180 maunds");val cost=input("Total cost (PKR)","0","0")
  val rows=LinearLayout(this).apply{orientation=1;p.addView(this)}
  fun refresh(){rows.removeAllViews();fs[choose.selectedItemPosition.coerceIn(fs.indices)].let{db.comparisons(it.id).forEach{r->label(r,12,false,into=rows)}}}
  choose.onItemSelectedListener=object:AdapterView.OnItemSelectedListener{
   override fun onNothingSelected(a:AdapterView<*>?){}
   override fun onItemSelected(a:AdapterView<*>?,v:View?,pos:Int,id:Long){refresh()}
  }
  btn("Save Previous Year"){val f=fs[choose.selectedItemPosition];db.addComparison(f.id,year.text.toString().toIntOrNull()?:2024,crop.text.toString(),sow.text.toString(),harvest.text.toString(),yield.text.toString(),cost.text.toString().toDoubleOrNull()?:0.0);refresh()}
  refresh();btn("Back to Dashboard"){dashboard()}
 }
}
