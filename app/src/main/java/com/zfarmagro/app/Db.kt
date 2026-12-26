package com.zfarmagro.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Field(val id:Long,val name:String,val block:String,val acres:Double,val crop:String,
 val variety:String,val sow:String,val interval:Int,val notes:String)
data class LogItem(val id:Long,val fieldId:Long,val type:String,val date:String,val start:String,
 val end:String,val item:String,val brand:String,val qty:String,val purpose:String,val stage:String,
 val worker:String,val hours:Double,val machine:String,val diesel:Double,val labour:Double,
 val other:Double,val revenue:Double,val photo:String,val notes:String)

class Db(ctx:Context):SQLiteOpenHelper(ctx,"z_farm_agro.db",null,1) {
 override fun onCreate(d:SQLiteDatabase) {
  d.execSQL("CREATE TABLE fields(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,block TEXT,acres REAL,crop TEXT,variety TEXT,sow TEXT,interval_days INTEGER,notes TEXT)")
  d.execSQL("CREATE TABLE logs(id INTEGER PRIMARY KEY AUTOINCREMENT,field_id INTEGER,type TEXT,date TEXT,start TEXT,end TEXT,item TEXT,brand TEXT,qty TEXT,purpose TEXT,stage TEXT,worker TEXT,hours REAL,machine TEXT,diesel REAL,labour REAL,other_cost REAL,revenue REAL,photo TEXT,notes TEXT)")
  d.execSQL("CREATE TABLE comparisons(id INTEGER PRIMARY KEY AUTOINCREMENT,field_id INTEGER,year INTEGER,crop TEXT,sow TEXT,harvest TEXT,yield_text TEXT,cost REAL)")
 }
 override fun onUpgrade(d:SQLiteDatabase,o:Int,n:Int) {}
 fun addField(name:String,block:String,acres:Double,crop:String,variety:String,sow:String,interval:Int,notes:String):Long {
  val v=ContentValues().apply { put("name",name);put("block",block);put("acres",acres);put("crop",crop);put("variety",variety);put("sow",sow);put("interval_days",interval);put("notes",notes) }
  return writableDatabase.insert("fields",null,v)
 }
 fun fields():List<Field> {
  val a=mutableListOf<Field>()
  readableDatabase.rawQuery("SELECT * FROM fields ORDER BY name",null).use { c ->
   while(c.moveToNext()) a.add(Field(c.getLong(0),c.getString(1)?: "",c.getString(2)?: "",c.getDouble(3),c.getString(4)?: "",c.getString(5)?: "",c.getString(6)?: "",c.getInt(7),c.getString(8)?: ""))
  }; return a
 }
 fun field(id:Long)=fields().firstOrNull{it.id==id}
 fun addLog(f:Long,t:String,d:String,s:String,e:String,item:String,brand:String,q:String,p:String,stage:String,w:String,h:Double,m:String,diesel:Double,labour:Double,other:Double,rev:Double,photo:String,n:String) {
  val v=ContentValues().apply { put("field_id",f);put("type",t);put("date",d);put("start",s);put("end",e);put("item",item);put("brand",brand);put("qty",q);put("purpose",p);put("stage",stage);put("worker",w);put("hours",h);put("machine",m);put("diesel",diesel);put("labour",labour);put("other_cost",other);put("revenue",rev);put("photo",photo);put("notes",n) }
  writableDatabase.insert("logs",null,v)
 }
 fun logs(fid:Long):List<LogItem> {
  val a=mutableListOf<LogItem>()
  readableDatabase.rawQuery("SELECT * FROM logs WHERE field_id=? ORDER BY date DESC,id DESC",arrayOf(fid.toString())).use { c ->
   while(c.moveToNext()) a.add(LogItem(c.getLong(0),c.getLong(1),c.getString(2)?: "",c.getString(3)?: "",c.getString(4)?: "",c.getString(5)?: "",c.getString(6)?: "",c.getString(7)?: "",c.getString(8)?: "",c.getString(9)?: "",c.getString(10)?: "",c.getString(11)?: "",c.getDouble(12),c.getString(13)?: "",c.getDouble(14),c.getDouble(15),c.getDouble(16),c.getDouble(17),c.getString(18)?: "",c.getString(19)?: ""))
  }; return a
 }
 fun addComparison(fid:Long,year:Int,crop:String,sow:String,harvest:String,yield:String,cost:Double) {
  val v=ContentValues().apply { put("field_id",fid);put("year",year);put("crop",crop);put("sow",sow);put("harvest",harvest);put("yield_text",yield);put("cost",cost) }
  writableDatabase.insert("comparisons",null,v)
 }
 fun comparisons(fid:Long):List<String> {
  val a=mutableListOf<String>()
  readableDatabase.rawQuery("SELECT year,crop,sow,harvest,yield_text,cost FROM comparisons WHERE field_id=? ORDER BY year DESC",arrayOf(fid.toString())).use { c ->
   while(c.moveToNext()) a.add("${c.getInt(0)} | ${c.getString(1)} | Sowing ${c.getString(2)} | Harvest ${c.getString(3)} | Yield ${c.getString(4)} | Cost ${c.getDouble(5)}")
  }; return a
 }
}
