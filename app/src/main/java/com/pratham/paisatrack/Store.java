package com.pratham.paisatrack;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.*;
import java.math.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

final class Store {
 static final String[] CATS={"Other","Food","Travel","Shopping","Bills","Health","Education","Family","Entertainment","Rent","Gifts"};
 static final String[] MODES={"UPI","Cash","Debit card","Credit card","Bank"};
 static final String[] INCOME={"Salary","Freelance","Interest","Other income"};
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("paisa_data_v1",0);}
 static JSONArray load(Context c){try{return new JSONArray(prefs(c).getString("transactions","[]"));}catch(Exception e){throw new IllegalStateException("Unable to read records",e);}}
 static synchronized void write(Context c,JSONArray a){if(!prefs(c).edit().putString("transactions",a.toString()).commit())throw new IllegalStateException("Could not save records");}
 static long paise(String s){return new BigDecimal(s.trim()).setScale(2,RoundingMode.UNNECESSARY).movePointRight(2).longValueExact();}
 static String money(long n){return "₹"+String.format(Locale.forLanguageTag("en-IN"),"%,.2f",BigDecimal.valueOf(n,2));}
 static YearMonth month(long ts){return YearMonth.from(Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()));}
 static String monthName(YearMonth m){return m.format(DateTimeFormatter.ofPattern("MMM yyyy",Locale.ENGLISH));}
 static String date(long t){return Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd MMM yyyy · hh:mm a",Locale.ENGLISH));}
 static synchronized void add(Context c,String id,long amount,String type,String cat,String mode,String note,long time)throws JSONException{
  if(amount<=0 || amount>99999999999L)throw new IllegalArgumentException("Enter a valid positive amount");
  JSONObject o=new JSONObject().put("id",id==null?UUID.randomUUID().toString():id).put("paise",amount).put("type",type).put("category",cat).put("mode",mode).put("note",note).put("time",time);
  JSONArray a=load(c),b=new JSONArray();for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);if(!x.optString("id").equals(id))b.put(x);}b.put(o);write(c,b);
 }
 static synchronized void delete(Context c,String id)throws JSONException{JSONArray a=load(c),b=new JSONArray();for(int i=0;i<a.length();i++)if(!a.getJSONObject(i).getString("id").equals(id))b.put(a.getJSONObject(i));write(c,b);}
 static ArrayList<JSONObject> records(Context c,YearMonth m){ArrayList<JSONObject> r=new ArrayList<>();JSONArray a=load(c);for(int i=0;i<a.length();i++){JSONObject x=a.optJSONObject(i);if(x!=null&&month(x.optLong("time")).equals(m))r.add(x);}r.sort((x,y)->Long.compare(y.optLong("time"),x.optLong("time")));return r;}
 static long total(Context c,YearMonth m,String type){long t=0;for(JSONObject x:records(c,m))if(type.equals(x.optString("type")))t+=x.optLong("paise");return t;}
 static JSONObject backup(Context c)throws JSONException{return new JSONObject().put("format","paisatrack-v1").put("transactions",load(c));}
 static synchronized void restore(Context c,String json)throws JSONException{
  JSONObject obj=new JSONObject(json);if(!"paisatrack-v1".equals(obj.optString("format")))throw new JSONException("Incorrect backup format");
  JSONArray arr=obj.getJSONArray("transactions");HashSet<String> ids=new HashSet<>();for(int i=0;i<arr.length();i++){JSONObject x=arr.getJSONObject(i);String id=x.getString("id"),type=x.getString("type");long am=x.getLong("paise");if(id.isEmpty()||!ids.add(id)||am<=0||am>99999999999L||(!type.equals("Expense")&&!type.equals("Income"))||x.getLong("time")<=0)throw new JSONException("Invalid transaction");x.getString("category");x.getString("mode");x.getString("note");}write(c,arr);
 }
}
