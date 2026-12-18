package com.pratham.paisatrack;
import android.app.*;
import android.appwidget.AppWidgetManager;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

public class MainActivity extends Activity {
 private final int BG=0xff101714,CARD=0xff1c2923,INK=0xfff1f6f3,MUTED=0xffa2b3aa,GREEN=0xff8fe3bc,RED=0xfff1b2a8;
 private YearMonth month=YearMonth.now();
 @Override public void onCreate(Bundle b){super.onCreate(b);render();}
 @Override public void onResume(){super.onResume();render();}
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 TextView button(String s,int color,int fill,Runnable run){TextView t=text(s,14,color,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(12),dp(12),dp(12),dp(12));t.setBackground(bg(fill,14));t.setOnClickListener(v->run.run());t.setContentDescription(s);return t;}
 void gap(LinearLayout l,int n){Space s=new Space(this);l.addView(s,new LinearLayout.LayoutParams(1,dp(n)));}
 void weight(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),0,dp(3),0);l.addView(v,p);}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void pinWidget(){
  String[] options={"Compact · 4×4\nSmall numeric keypad","Classic · 4×5\nLarge calculator keypad","Quick Tap · 4×3\nTap preset rupee amounts and save","Dashboard · 4×5\nIncome, net cash flow and exact entry"};
  new AlertDialog.Builder(this).setTitle("Choose a widget layout").setItems(options,(d,i)->pinWidgetProvider(ExpenseWidget.PROVIDERS[i])).setNegativeButton("Cancel",null).show();
 }
 void pinWidgetProvider(Class<?> provider){
  AppWidgetManager manager=AppWidgetManager.getInstance(this);
  if(!manager.isRequestPinAppWidgetSupported()){
   new AlertDialog.Builder(this).setTitle("Add PaisaTrack widget").setMessage("Touch and hold a blank area of your home screen, tap Widgets, then choose one of the four PaisaTrack layouts. Use an empty page if the larger widgets don't fit.").setPositiveButton("OK",null).show();
   return;
  }
  try{
   boolean sent=manager.requestPinAppWidget(new ComponentName(this,provider),null,null);
   toast(sent?"Confirm placement on the home screen":"Please use the launcher’s Widgets menu");
  }catch(Exception e){toast("Please use the launcher’s Widgets menu");}
 }
 void render(){
  LinearLayout root=column();root.setBackgroundColor(BG);root.setPadding(dp(18),dp(12),dp(18),dp(12));root.setFitsSystemWindows(true);setContentView(root);
  LinearLayout header=row();TextView title=text("PaisaTrack",25,INK,true);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));header.addView(button("Backup",GREEN,CARD,this::backupMenu));root.addView(header);
  gap(root,6);root.addView(button("⊞  Add widget to home screen",GREEN,CARD,this::pinWidget));
  gap(root,12);
  LinearLayout monthRow=row();monthRow.addView(button("‹",INK,CARD,()->{month=month.minusMonths(1);render();}));TextView mm=button(Store.monthName(month)+"  ▾",INK,BG,this::chooseMonth);monthRow.addView(mm,new LinearLayout.LayoutParams(0,-2,1));monthRow.addView(button("›",INK,CARD,()->{if(month.isBefore(YearMonth.now()))month=month.plusMonths(1);render();}));root.addView(monthRow);
  gap(root,14);
  long expense=Store.total(this,month,"Expense"),income=Store.total(this,month,"Income");
  LinearLayout summary=column();summary.setBackground(bg(CARD,20));summary.setPadding(dp(16),dp(16),dp(16),dp(16));summary.addView(text("MONTHLY NET CASH FLOW",11,MUTED,true));gap(summary,5);summary.addView(text(Store.money(income-expense),30,income>=expense?GREEN:RED,true));gap(summary,12);
  LinearLayout stats=row();LinearLayout a=column(),b=column();a.addView(text("Income",12,MUTED,false));a.addView(text(Store.money(income),17,GREEN,true));b.addView(text("Expenses",12,MUTED,false));b.addView(text(Store.money(expense),17,INK,true));weight(stats,a);weight(stats,b);summary.addView(stats);root.addView(summary);
  gap(root,12);
  LinearLayout actions=row();weight(actions,button("+ Expense",BG,GREEN,()->editor(null,"Expense")));weight(actions,button("+ Income",GREEN,CARD,()->editor(null,"Income")));root.addView(actions);
  gap(root,12);root.addView(text("Transactions",18,INK,true));gap(root,8);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);LinearLayout list=column();scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  ArrayList<JSONObject> records=Store.records(this,month);
  if(records.isEmpty()){TextView empty=text("No transactions this month.\nAdd an expense or income to begin.",15,MUTED,false);empty.setGravity(Gravity.CENTER);empty.setPadding(dp(10),dp(30),dp(10),dp(30));list.addView(empty);}
  for(JSONObject item:records){
   boolean exp=item.optString("type").equals("Expense");LinearLayout line=row();line.setBackground(bg(CARD,12));line.setPadding(dp(14),dp(12),dp(14),dp(12));
   LinearLayout desc=column();String note=item.optString("note");desc.addView(text(item.optString("category")+(note.isEmpty()?"":" · "+note),15,INK,true));desc.addView(text(Store.date(item.optLong("time"))+" · "+item.optString("mode"),11,MUTED,false));line.addView(desc,new LinearLayout.LayoutParams(0,-2,1));line.addView(text((exp?"−":"+")+Store.money(item.optLong("paise")),15,exp?INK:GREEN,true));line.setOnClickListener(v->editor(item,item.optString("type")));list.addView(line);gap(list,6);
  }
  gap(root,8);
  LinearLayout fixed=row();fixed.setPadding(dp(14),dp(12),dp(14),dp(12));fixed.setBackground(bg(0xff20392d,16));fixed.addView(text("TOTAL EXPENSE",13,GREEN,true),new LinearLayout.LayoutParams(0,-2,1));fixed.addView(text(Store.money(expense),19,GREEN,true));root.addView(fixed);
 }
 void chooseMonth(){
  LinearLayout l=column();l.setPadding(dp(20),dp(10),dp(20),0);EditText e=new EditText(this);e.setSingleLine();e.setHint("YYYY-MM");e.setText(month.toString());l.addView(e);
  AlertDialog d=new AlertDialog.Builder(this).setTitle("Choose month").setView(l).setNeutralButton("This month",(x,w)->{month=YearMonth.now();render();}).setNegativeButton("Cancel",null).setPositiveButton("Apply",null).create();
  d.setOnShowListener(x->d.getButton(-1).setOnClickListener(v->{try{YearMonth m=YearMonth.parse(e.getText().toString().trim());if(m.isAfter(YearMonth.now()))throw new Exception();month=m;d.dismiss();render();}catch(Exception ex){e.setError("Enter a valid past/current month, e.g. 2026-12");}}));d.show();
 }
 Spinner spinner(String[] values,String selected){Spinner s=new Spinner(this);ArrayList<String> choices=new ArrayList<>(Arrays.asList(values));if(selected!=null&&!selected.isEmpty()&&!choices.contains(selected))choices.add(selected);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,choices);s.setAdapter(a);if(choices.contains(selected))s.setSelection(choices.indexOf(selected));return s;}
 void editor(JSONObject old,String type){
  LinearLayout l=column();l.setPadding(dp(20),dp(10),dp(20),dp(4));
  EditText amount=new EditText(this);amount.setHint("Amount (₹)");amount.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);if(old!=null)amount.setText(java.math.BigDecimal.valueOf(old.optLong("paise"),2).toPlainString());l.addView(amount);
  l.addView(text("Category",12,MUTED,true));Spinner cat=spinner(type.equals("Income")?Store.INCOME:Store.CATS,old==null?(type.equals("Expense")?"Other":""):old.optString("category"));l.addView(cat);gap(l,8);
  l.addView(text("Payment method",12,MUTED,true));Spinner mode=spinner(Store.MODES,old==null?"":old.optString("mode"));l.addView(mode);
  EditText note=new EditText(this);note.setHint("Note (optional)");note.setSingleLine(false);if(old!=null)note.setText(old.optString("note"));l.addView(note);
  long[] ts={old==null?System.currentTimeMillis():old.optLong("time")};
  TextView dt=button(Store.date(ts[0]),GREEN,CARD,()->{});dt.setOnClickListener(v->{ZonedDateTime z=Instant.ofEpochMilli(ts[0]).atZone(ZoneId.systemDefault());new DatePickerDialog(this,(p,y,m,d)->new TimePickerDialog(this,(q,h,min)->{ts[0]=LocalDateTime.of(y,m+1,d,h,min).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();dt.setText(Store.date(ts[0]));},z.getHour(),z.getMinute(),false).show(),z.getYear(),z.getMonthValue()-1,z.getDayOfMonth()).show();});l.addView(dt);
  AlertDialog.Builder builder=new AlertDialog.Builder(this).setTitle((old==null?"Add ":"Edit ")+type.toLowerCase()).setView(l).setNegativeButton("Cancel",null).setPositiveButton("Save",null);
  if(old!=null)builder.setNeutralButton("Delete",(d,w)->new AlertDialog.Builder(this).setTitle("Delete transaction?").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d2,w2)->{try{Store.delete(this,old.optString("id"));ExpenseWidget.refreshAll(this);render();}catch(Exception ex){toast("Delete failed");}}).show());
  AlertDialog dialog=builder.create();dialog.setOnShowListener(x->dialog.getButton(-1).setOnClickListener(v->{try{long n=Store.paise(amount.getText().toString());Store.add(this,old==null?null:old.optString("id"),n,type,cat.getSelectedItem().toString(),mode.getSelectedItem().toString(),note.getText().toString().trim(),ts[0]);month=Store.month(ts[0]);ExpenseWidget.refreshAll(this);dialog.dismiss();render();}catch(Exception ex){amount.setError("Enter a positive amount, up to 2 decimal places");}}));dialog.show();
 }
 void backupMenu(){new AlertDialog.Builder(this).setTitle("Your data").setItems(new String[]{"Export backup (JSON)","Restore backup (replaces records)","Export all transactions (CSV)"},(d,w)->{
  if(w==1){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,12);}
  else{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType(w==0?"application/json":"text/csv").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,w==0?"PaisaTrack-backup.json":"PaisaTrack-transactions.csv");startActivityForResult(i,w==0?11:13);}
 }).show();}
 String csv(String v){return "\""+v.replace("\"","\"\"")+"\"";}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;
  try{if(request==11||request==13){String resultText;if(request==11)resultText=Store.backup(this).toString(2);else{StringBuilder b=new StringBuilder("Date,Type,Category,Payment,Amount INR,Note\n");JSONArray a=Store.load(this);for(int j=0;j<a.length();j++){JSONObject o=a.getJSONObject(j);b.append(csv(Store.date(o.getLong("time")))).append(",").append(csv(o.optString("type"))).append(",").append(csv(o.optString("category"))).append(",").append(csv(o.optString("mode"))).append(",").append(java.math.BigDecimal.valueOf(o.getLong("paise"),2).toPlainString()).append(",").append(csv(o.optString("note"))).append("\n");}resultText=b.toString();}
   try(OutputStream out=getContentResolver().openOutputStream(data.getData())){out.write(resultText.getBytes(StandardCharsets.UTF_8));}toast("Export complete");
  }else if(request==12){String json;try(InputStream in=getContentResolver().openInputStream(data.getData());ByteArrayOutputStream b=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(b.size()+n>20000000)throw new IOException("File too big");b.write(buf,0,n);}json=b.toString("UTF-8");}
   new AlertDialog.Builder(this).setTitle("Replace all records?").setMessage("Restore will overwrite existing transactions. Export your current backup first if needed.").setNegativeButton("Cancel",null).setPositiveButton("Restore",(d,w)->{try{Store.restore(this,json);ExpenseWidget.refreshAll(this);render();toast("Backup restored");}catch(Exception ex){toast("Invalid backup — records unchanged");}}).show();
  }}catch(Exception ex){toast("Unable to complete file operation");}
 }
}
