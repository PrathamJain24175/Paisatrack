package com.pratham.paisatrack;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.widget.RemoteViews;
import java.time.YearMonth;

public class ExpenseWidget extends AppWidgetProvider {
 private static final String CMD="com.pratham.paisatrack.WIDGET_COMMAND";
 static final int[] KEYS={R.id.key_0,R.id.key_1,R.id.key_2,R.id.key_3,R.id.key_4,R.id.key_5,R.id.key_6,R.id.key_7,R.id.key_8,R.id.key_9,R.id.key_dot,R.id.key_back};
 static String k(int id,String field){return "widget."+id+"."+field;}
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)render(c,id);}
 @Override public void onDeleted(Context c,int[] ids){for(int i:ids){SharedPreferences.Editor e=Store.prefs(c).edit();for(String s:new String[]{"amount","cat","cat_name","mode","month","status"})e.remove(k(i,s));e.apply();}}
 static void refreshAll(Context c){int[] ids=AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,ExpenseWidget.class));for(int i:ids)render(c,i);}
 private static PendingIntent button(Context c,int id,String op){Intent in=new Intent(c,ExpenseWidget.class).setAction(CMD).setData(Uri.parse("paisatrack://widget/"+id+"/"+op)).putExtra("id",id).putExtra("op",op);return PendingIntent.getBroadcast(c,0,in,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 private static YearMonth selected(SharedPreferences p,int id){try{return YearMonth.parse(p.getString(k(id,"month"),""));}catch(Exception e){return YearMonth.now();}}
 // Read names, rather than unstable ordinals. Migrate legacy widget selections safely.
 static int categoryIndex(SharedPreferences p,int id){
  String saved=p.getString(k(id,"cat_name"),null);
  if(saved==null){
   int old=p.getInt(k(id,"cat"),0);
   String[] oldNames={"Other","Food","Travel","Shopping","Bills","Health","Education","Family","Entertainment","Rent","Gifts"};
   saved=(old>=0&&old<oldNames.length)?oldNames[old]:"Other";
  }
  for(int i=0;i<Store.CATS.length;i++)if(Store.CATS[i].equals(saved))return i;
  return Store.CATS.length-1;
 }
 static void render(Context c,int id){
  SharedPreferences p=Store.prefs(c);RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.expense_widget);
  String a=p.getString(k(id,"amount"),"");int cat=categoryIndex(p,id),mode=p.getInt(k(id,"mode"),0);
  v.setTextViewText(R.id.amount,"₹ "+(a.isEmpty()?"0":a));v.setTextViewText(R.id.category,Store.CATS[cat]+"  ›");v.setTextViewText(R.id.mode,Store.MODES[mode]+"  ›");v.setTextViewText(R.id.status,p.getString(k(id,"status"),"Quick expense"));
  YearMonth m=selected(p,id);v.setTextViewText(R.id.month,Store.monthName(m));v.setTextViewText(R.id.total,"TOTAL EXPENSE  ·  "+Store.money(Store.total(c,m,"Expense")));
  for(int i=0;i<KEYS.length;i++)v.setOnClickPendingIntent(KEYS[i],button(c,id,i<10?""+i:i==10?"dot":"back"));
  int[] views={R.id.category,R.id.mode,R.id.clear,R.id.save,R.id.prev,R.id.next,R.id.month};String[] ops={"cat","mode","clear","save","prev","next","today"};for(int i=0;i<views.length;i++)v.setOnClickPendingIntent(views[i],button(c,id,ops[i]));
  Intent open=new Intent(c,MainActivity.class);v.setOnClickPendingIntent(R.id.open,PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
  AppWidgetManager.getInstance(c).updateAppWidget(id,v);
 }
 @Override public void onReceive(Context c,Intent in){
  super.onReceive(c,in);if(!CMD.equals(in.getAction()))return;int id=in.getIntExtra("id",-1);String op=in.getStringExtra("op");if(id<0||op==null)return;
  SharedPreferences p=Store.prefs(c);SharedPreferences.Editor e=p.edit();String a=p.getString(k(id,"amount"),"");String status="Quick expense";
  try {
   switch(op){
    case "cat":e.putString(k(id,"cat_name"),Store.CATS[(categoryIndex(p,id)+1)%Store.CATS.length]);break;
    case "mode":e.putInt(k(id,"mode"),(p.getInt(k(id,"mode"),0)+1)%Store.MODES.length);break;
    case "clear":a="";break;
    case "back":if(!a.isEmpty())a=a.substring(0,a.length()-1);break;
    case "dot":if(!a.contains("."))a+=(a.isEmpty()?"0.":".");break;
    case "prev":e.putString(k(id,"month"),selected(p,id).minusMonths(1).toString());break;
    case "next":YearMonth next=selected(p,id).plusMonths(1);if(next.isAfter(YearMonth.now()))next=YearMonth.now();if(next.equals(YearMonth.now()))e.remove(k(id,"month"));else e.putString(k(id,"month"),next.toString());break;
    case "today":e.remove(k(id,"month"));break;
    case "save":long n=Store.paise(a);Store.add(c,null,n,"Expense",Store.CATS[categoryIndex(p,id)],Store.MODES[p.getInt(k(id,"mode"),0)],"",System.currentTimeMillis());a="";e.remove(k(id,"month"));status="Saved ✓";break;
    default:if(op.matches("[0-9]")&&a.length()<11&&(!a.contains(".")||a.length()-a.indexOf('.')<=2))a+=op;
   }
  }catch(Exception ex){status="Enter valid amount";}
  e.putString(k(id,"amount"),a).putString(k(id,"status"),status).commit();refreshAll(c);
 }
}
