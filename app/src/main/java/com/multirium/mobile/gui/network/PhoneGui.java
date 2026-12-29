package com.multirium.mobile.gui.network;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import com.multirium.mobile.core.Samp;
import org.json.JSONObject;
import java.util.*;
import java.text.SimpleDateFormat;

/** In-game phone, entirely on the Android UI thread. All numbers and messages are server-owned. */
public final class PhoneGui implements ServerGuiManager.Screen {
 private final Samp a; private final FrameLayout root; private final ServerGuiManager manager;
 private FrameLayout overlay,panel,tray; private Dialog keyboard;
 private float scale=1; private int page,number,money,lc,level,minutes,yesterday,week,xp,maxXp,state,peer; private boolean air,friends;
 private String digits="", notice=""; private TextView dialLabel,clock; private LinearLayout list;
 private final ArrayList<JSONObject> contacts=new ArrayList<>(),sms=new ArrayList<>();
 private final Handler h=new Handler(Looper.getMainLooper()); private long lastRequest;
 PhoneGui(Samp a,FrameLayout root,ServerGuiManager m){this.a=a;this.root=root;manager=m;}
 private final Runnable tick=new Runnable(){public void run(){if(overlay==null)return;if(clock!=null)clock.setText(time());send(1,0,"");h.postDelayed(this,15000);}};
 private void send(int action,int n,String text){try{JSONObject j=new JSONObject();j.put("action",action);if(n>0)j.put("number",n);if(!text.isEmpty())j.put("text",text);manager.send(ServerGuiManager.PHONE,j);}catch(Exception ignored){}}
 void request(){if(overlay!=null){back();return;}long now=SystemClock.uptimeMillis();if(now-lastRequest<400)return;lastRequest=now;send(0,0,"");}
 private String time(){return new SimpleDateFormat("HH:mm",Locale.ROOT).format(new Date());}
 private String fmt(int n){if(n==0)return "Нет SIM";String s=String.format(Locale.ROOT,"%06d",n);return s.substring(0,2)+"-"+s.substring(2,4)+"-"+s.substring(4);}
 private int dialNum(){try{return Integer.parseInt(digits);}catch(Exception e){return 0;}}
 private int px(float x){return Math.max(1,Math.round(scale*x));}
 private GradientDrawable bg(int c,int radius){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(px(radius));return d;}
 private TextView t(String s,int size,int c){TextView v=new TextView(a);v.setText(s);v.setTextSize(TypedValue.COMPLEX_UNIT_PX,px(size));v.setTextColor(c);v.setGravity(Gravity.CENTER);v.setIncludeFontPadding(false);return v;}
 private TextView t(String s,int size){return t(s,size,Color.WHITE);}
 private void pos(FrameLayout parent,View v,int x,int y,int w,int ht){FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(px(w),px(ht));lp.leftMargin=x==0?0:Math.round(x*scale);lp.topMargin=y==0?0:Math.round(y*scale);parent.addView(v,lp);}
 private ImageView image(String key){ImageView v=new ImageView(a);int id=a.getResources().getIdentifier("lr_phone_"+key,"drawable",a.getPackageName());if(id==0)id=a.getResources().getIdentifier("lr_phone_"+key,"drawable","com.multirium.mobile");if(id!=0)v.setImageResource(id);v.setScaleType(ImageView.ScaleType.FIT_CENTER);return v;}
 private void icon(FrameLayout p,String key,String desc,int x,int y,int w,int ht,Runnable run){ImageView v=image(key);v.setContentDescription(desc);pos(p,v,x,y,w,ht);if(run!=null)v.setOnClickListener(vv->run.run());}
 private void button(FrameLayout p,String s,int x,int y,int w,int ht,int color,Runnable r){TextView v=t(s,17);v.setBackground(bg(color,13));pos(p,v,x,y,w,ht);v.setOnClickListener(q->r.run());}
 private void toast(String s){if(s!=null&&!s.isEmpty())manager.notifyLocal(s,6);}
 private static PhoneGui last;
 public static int startPage=2;
 /** Действия приложений телефона, вызываемые с планшета. */
 public static void launch(com.nvidia.devtech.NvEventQueueActivity act,String code){
  if(code.equals("#music")){if(act instanceof Samp)((Samp)act).toggleMusicPlayer();return;}
  int n=Integer.parseInt(code.substring(2));
  if(code.charAt(1)=='a'&&last!=null){last.send(n,0,"");return;}
  if(code.charAt(1)=='p')startPage=n;
  act.sendCommand("/phone".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
 }
 public void show(JSONObject d){last=this;read(d);if(root.getWidth()<=0||root.getHeight()<=0){root.post(()->{if(root.getWidth()>0&&root.getHeight()>0)open();});return;}open();}
 private void read(JSONObject d){number=d.optInt("number");air=d.optInt("air")==1;money=d.optInt("money");lc=d.optInt("lc");level=d.optInt("level");minutes=d.optInt("minutes");yesterday=d.optInt("yesterday");week=d.optInt("week");xp=d.optInt("xp");maxXp=d.optInt("maxXp",100);state=d.optInt("state");peer=d.optInt("peer");}
 public void update(JSONObject d){String kind=d.optString("type");switch(kind){
  case "status":read(d);if(overlay!=null&&(page==2||page==3))render();updateTray();break;
  case "contacts_clear":contacts.clear();break;
  case "contact":contacts.add(d);break;
  case "contacts_end":if(overlay!=null&&((page==1&&friends)||page==0))render();break;
  case "sms_clear":sms.clear();break;
  case "sms":sms.add(d);break;
  case "sms_end":if(overlay!=null&&page==4)render();break;
  case "incoming":state=2;peer=d.optInt("number");updateTray();if(overlay!=null)render();break;
  case "dialing":state=1;peer=d.optInt("number");updateTray();if(overlay!=null)render();break;
  case "connected":state=3;peer=d.optInt("number");toast("Вызов принят. Разговор через игровой чат.");updateTray();if(overlay!=null)render();break;
  case "end":state=0;peer=0;updateTray();if(overlay!=null)render();break;
  case "new_sms":toast("SMS от "+fmt(d.optInt("number")));if(overlay!=null&&page==4)send(9,0,"");break;
  case "notice":manager.notifyLocal(d.optString("text"),3);break;case "error":manager.notifyLocal(d.optString("text"),2);break;
 }}
 private void open(){if(overlay!=null){render();return;}scale=Math.min(root.getWidth()/1330f,root.getHeight()/640f);if(startPage==2&&state==0){com.multirium.mobile.gui.TabletDialog.show(a);return;}page=startPage;startPage=2;overlay=new FrameLayout(a);overlay.setBackgroundColor(0x70000000);overlay.setClickable(true);overlay.setFocusableInTouchMode(true);root.addView(overlay,new FrameLayout.LayoutParams(-1,-1));panel=new FrameLayout(a);panel.setClickable(true);root.getWidth();overlay.addView(panel,new FrameLayout.LayoutParams(px(1212),px(547),Gravity.CENTER));ImageView x=image("button_exit");FrameLayout.LayoutParams xp=new FrameLayout.LayoutParams(px(78),px(78),Gravity.TOP|Gravity.RIGHT);xp.topMargin=px(8);xp.rightMargin=px(8);overlay.addView(x,xp);x.setContentDescription("Закрыть телефон");x.setOnClickListener(v->hide());addToggleButton();overlay.bringToFront();overlay.requestFocus();manager.setModalHud(true);render();updateTray();h.removeCallbacks(tick);h.postDelayed(tick,15000);}
 // Копия кнопки телефона на том же месте: повторное нажатие закрывает телефон.
 private void addToggleButton(){if(a.mHudManager==null)return;android.view.View b=a.mHudManager.phoneButtonView();if(b==null||!b.isShown()||b.getWidth()<=0||b.getHeight()<=0)return;android.graphics.Bitmap bm=android.graphics.Bitmap.createBitmap(b.getWidth(),b.getHeight(),android.graphics.Bitmap.Config.ARGB_8888);b.draw(new android.graphics.Canvas(bm));ImageView copy=new ImageView(a);copy.setImageBitmap(bm);copy.setContentDescription("Закрыть телефон");copy.setOnClickListener(v->hide());int[] from=new int[2],base=new int[2];b.getLocationOnScreen(from);root.getLocationOnScreen(base);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(b.getWidth(),b.getHeight(),Gravity.TOP|Gravity.LEFT);lp.leftMargin=from[0]-base[0];lp.topMargin=from[1]-base[1];overlay.addView(copy,lp);}
 private void select(int p){page=p;render();if(p==0||(p==1&&friends))send(2,0,"");if(p==4)send(9,0,"");}
 private void render(){if(panel==null)return;panel.removeAllViews();GradientDrawable shell=bg(0xff1c1c1e,34);shell.setStroke(px(8),0xff000000);panel.setBackground(shell);
 if(page==2){ImageView w=new ImageView(a);w.setImageResource(com.multirium.mobile.R.drawable.cr_tab_wall);w.setScaleType(ImageView.ScaleType.FIT_XY);pos(panel,w,0,0,1212,547);}
 else{View side=new View(a);side.setBackground(bg(0xff2a2a2c,26));pos(panel,side,8,8,598,531);}
 clock=t(time(),18);pos(panel,clock,30,16,70,28);icon(panel,air?"air_mode":"cellular_signal","Сеть",1130,22,22,14,null);icon(panel,"battery","Батарея",1160,20,25,18,null);
 if(page!=2){String[] headers={"Телефон","Контакты","","Настройки","Сообщения"};pos(panel,t(headers[page],22),200,16,220,32);button(panel,"‹ Планшет",110,14,100,34,0xff3a3a3c,()->{hide();com.multirium.mobile.gui.TabletDialog.show(a);});}
 if(page==0)dial();else if(page==1)contactPage();else if(page==2)apps();else if(page==3)settings();else messages();
 if(state!=0){String st=state==1?"Вызов…":state==2?"Входящий":"На связи";TextView v=t(st+"  "+fmt(peer),17);v.setBackground(bg(0xf0303032,12));pos(panel,v,300,490,340,42);if(state==2)button(panel,"Принять",650,490,130,42,0xff28ac59,()->send(12,0,""));else if(state==3)button(panel,"Писать",650,490,130,42,0xff28ac59,()->input("Приватный разговор",140,false,msg->{if(!msg.trim().isEmpty()&&java.nio.charset.Charset.forName("windows-1251").newEncoder().canEncode(msg))send(15,0,msg.trim());}));button(panel,"Сброс",790,490,130,42,0xffce443d,()->send(8,0,""));}}
 private void app(String key,String label,int x,int y,Runnable r){if(key.startsWith("cr_")){ImageView v=new ImageView(a);v.setImageResource(a.getResources().getIdentifier(key,"drawable",a.getPackageName()));v.setContentDescription(label);pos(panel,v,x+25,y,72,72);v.setOnClickListener(q->r.run());}else icon(panel,key,label,x+25,y,72,72,r);TextView t2=t(label,15);pos(panel,t2,x,y+78,122,22);t2.setOnClickListener(q->r.run());}
 private void openApp(int action){hide();send(action,0,"");}
 private void unavailable(){toast("Приложение пока не подключено к серверу");}
 private String duration(int m,boolean days){m=Math.max(0,m);return (days?(m/1440)+" д ":"")+(days?(m%1440)/60:m/60)+" ч "+m%60+" мин";}
 private void statLine(String title,String value,int x,int y){TextView label=t(title,14);label.setTypeface(null,android.graphics.Typeface.BOLD);pos(panel,label,x,y,116,17);pos(panel,t(value,13),x,y+18,116,20);}
 private void apps(){String[] k={"cr_tab_phone","cr_tab_sms","button_contacts","cr_tab_settings","apps_button_shop","apps_button_gps","apps_button_transport","apps_button_house","cr_tab_vacancy","apps_button_business","cr_tab_family","apps_button_work_record","apps_button_garage","apps_button_music","button_auction"};String[] n={"Телефон","Сообщения","Контакты","Настройки","Магазин","Навигатор","Транспорт","Дом","Вакансии","Бизнес","Семья","Трудовая","Гараж","Музыка","Аукцион"};
 for(int i=0;i<k.length;i++){final int j=i;app(k[i],n[i],24+(i%8)*146,90+(i/8)*140,()->{if(j==0)select(0);else if(j==1)select(4);else if(j==2)select(1);else if(j==3)select(3);else if(j==4)openApp(5);else if(j==5)openApp(4);else if(j==6)openApp(16);else if(j==12)openApp(6);else if(j==13){hide();a.toggleMusicPlayer();}else if(j==8||j==11)toast("Работа: нефтезавод. Команда /oil");else unavailable();});}
 pos(panel,t("Уровень "+level+" · "+xp+"/"+maxXp+" exp · в игре "+duration(minutes,false)+" · за вчера "+duration(yesterday,false)+" · за неделю "+duration(week,true),16),30,420,1150,30);}
 private void dial(){scroll(70,440);for(JSONObject c:contacts){int n=c.optInt("number");row("contact_item_user",c.optString("text")+"\n"+fmt(n),()->{digits=""+n;updateDial();},null);}
 TextView field=t(digits.isEmpty()?"Введите номер":digits,26,digits.isEmpty()?0xffb7b7b7:Color.WHITE);field.setBackground(bg(0xff2a2a2c,30));pos(panel,field,720,60,380,58);dialLabel=field;
 for(int i=0;i<12;i++){String key=i<9?""+(i+1):i==9?"✆":i==10?"0":"⌫";TextView v=t(key,28);v.setBackground(bg(i==9?0xff28ac59:0xff48484a,50));pos(panel,v,765+(i%3)*108,132+(i/3)*89,76,76);final int j=i;v.setOnClickListener(q->{if(j==9)call(dialNum());else if(j==11){if(!digits.isEmpty())digits=digits.substring(0,digits.length()-1);updateDial();}else if(digits.length()<6){digits+=key;updateDial();}});}
 button(panel,"+ В контакты",1080,480,110,40,0xff3a3a3c,()->addContact(dialNum()));}
 private void updateDial(){if(dialLabel!=null){dialLabel.setText(digits.isEmpty()?"Введите номер":digits);dialLabel.setTextColor(digits.isEmpty()?0xffb7b7b7:Color.WHITE);}}
 private void call(int n){if(n<100000||n>999999){toast("Введите шестизначный номер");return;}send(13,n,"");}
 private void addContact(int n){if(n<100000||n>999999){toast("Введите шестизначный номер");return;}input("Имя контакта",48,false,s->{if(!s.trim().isEmpty()&&java.nio.charset.Charset.forName("windows-1251").newEncoder().canEncode(s))send(10,n,s.trim());});}
 private void scroll(int y,int height){ScrollView sc=new ScrollView(a);list=new LinearLayout(a);list.setOrientation(LinearLayout.VERTICAL);sc.addView(list,new ScrollView.LayoutParams(-1,-2));pos(panel,sc,24,y,566,height);}
 private void row(String icon,String label,Runnable click,Runnable longClick){if(list==null)return;FrameLayout r=new FrameLayout(a);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,px(76));rp.bottomMargin=px(7);list.addView(r,rp);r.setBackground(bg(0xff38383a,17));icon(r,icon,label,10,7,62,62,null);TextView v=t(label,17);v.setGravity(Gravity.CENTER_VERTICAL|Gravity.LEFT);v.setMaxLines(3);pos(r,v,84,2,470,72);if(click!=null)r.setOnClickListener(q->click.run());if(longClick!=null)r.setOnLongClickListener(q->{longClick.run();return true;});}
 private void contactPage(){button(panel,"Службы",24,60,278,44,friends?0xff38383a:0xff636366,()->{friends=false;render();});button(panel,"Друзья",310,60,280,44,friends?0xff636366:0xff38383a,()->{friends=true;render();send(2,0,"");});scroll(114,410);if(!friends){row("contact_item_my_balance","Мой баланс: "+money+" ₽ / "+lc+" LC",()->send(1,0,""),null);row("contact_item_my_number","Мой номер: "+fmt(number),()->send(1,0,""),null);row("contact_item_mechanic","Автомеханик",this::unavailable,null);row("contact_item_taxi","Такси",this::unavailable,null);row("contact_item_police","Полиция",this::unavailable,null);row("contact_item_emergency","Скорая помощь",this::unavailable,null);}else{row("contact_item_user","Добавить контакт",()->input("Номер (6 цифр)",6,true,s->{try{addContact(Integer.parseInt(s));}catch(Exception e){toast("Неверный номер");}}),null);for(JSONObject c:contacts){int n=c.optInt("number");row("contact_item_user",c.optString("text")+"\n"+fmt(n),()->{digits=""+n;select(0);},()->send(11,n,""));}}}
 private void settings(){scroll(70,450);row("indicator_sim","SIM: "+fmt(number),()->openApp(7),null);row("button_power_on","Авиарежим: "+(air?"Вкл":"Выкл"),()->send(3,0,""),null);row("contact_item_my_balance","Баланс: "+money+" ₽",()->send(1,0,""),null);row("contact_item_my_number","Управление SIM через инвентарь",()->openApp(7),null);}
 private void messages(){scroll(70,450);for(JSONObject m:sms){int src=m.optInt("src"),dst=m.optInt("dst"),other=src==number?dst:src;row("sms_avatar_user",(src==number?"Вы → ":"От ")+fmt(other)+"\n"+m.optString("text"),()->compose(other),null);}if(sms.isEmpty())row("sms_avatar_user","Нет сообщений",null,null);button(panel,"Написать SMS",760,240,300,60,0xff3a3a3c,()->input("Номер получателя",6,true,s->{try{compose(Integer.parseInt(s));}catch(Exception e){toast("Неверный номер");}}));}
 private void compose(int n){if(n<100000||n>999999){toast("Неверный номер");return;}input("SMS для "+fmt(n),140,false,s->{if(!s.trim().isEmpty()){if(!java.nio.charset.Charset.forName("windows-1251").newEncoder().canEncode(s)){toast("Используйте русский или латинский текст без эмодзи");return;}send(14,n,s.trim());}});}
 private interface Result{void done(String s);}
 private void input(String title,int max,boolean numeric,Result result){if(overlay==null||keyboard!=null)return;Dialog d=new Dialog(a);d.requestWindowFeature(Window.FEATURE_NO_TITLE);LinearLayout body=new LinearLayout(a);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(px(16),px(12),px(16),px(12));body.setBackground(bg(0xf0262c30,15));TextView label=t(title,19);body.addView(label,new LinearLayout.LayoutParams(-1,px(36)));EditText e=new EditText(a);e.setSingleLine(true);e.setTextColor(Color.WHITE);e.setInputType(numeric?InputType.TYPE_CLASS_NUMBER:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});e.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE|android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);body.addView(e,new LinearLayout.LayoutParams(-1,-2));TextView ok=t("Готово",18);ok.setBackground(bg(0xff32a663,10));body.addView(ok,new LinearLayout.LayoutParams(-1,px(42)));Runnable submit=()->{String value=e.getText().toString();d.dismiss();result.done(value);};ok.setOnClickListener(v->submit.run());e.setOnEditorActionListener((v,act,event)->{if(act==android.view.inputmethod.EditorInfo.IME_ACTION_DONE){submit.run();return true;}return false;});d.setContentView(body);keyboard=d;d.setOnDismissListener(v->{if(keyboard==d)keyboard=null;if(overlay!=null)overlay.requestFocus();});Window w=d.getWindow();if(w==null){keyboard=null;return;}w.setBackgroundDrawableResource(android.R.color.transparent);w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);d.show();w.setLayout(Math.max(px(440),250),-2);e.requestFocus();e.post(()->{if(keyboard==d){InputMethodManager im=(InputMethodManager)a.getSystemService(Context.INPUT_METHOD_SERVICE);if(im!=null)im.showSoftInput(e,InputMethodManager.SHOW_IMPLICIT);}});}
 private void updateTray(){if(tray!=null){root.removeView(tray);tray=null;}if(state==0||overlay!=null||root.getWidth()<=0||root.getHeight()<=0)return;scale=Math.min(root.getWidth()/1536f,root.getHeight()/674f);tray=new FrameLayout(a);tray.setBackground(bg(0xc03c4544,24));FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(px(258),px(64),Gravity.LEFT|Gravity.CENTER_VERTICAL);lp.leftMargin=px(25);root.addView(tray,lp);pos(tray,t((state==2?"Входящий":state==1?"Вызов…":"На связи")+"\n"+fmt(peer),16),8,0,122,64);if(state==2)icon(tray,"tray_button_start_call","Принять",132,7,50,50,()->send(12,0,""));icon(tray,"tray_button_stop_call","Сбросить",195,7,50,50,()->send(8,0,""));}
 void hide(){if(keyboard!=null){keyboard.dismiss();keyboard=null;}h.removeCallbacks(tick);if(overlay!=null){root.removeView(overlay);manager.setModalHud(false);}overlay=panel=null;clock=dialLabel=null;list=null;updateTray();}
 boolean handleKey(KeyEvent event){if(overlay==null)return false;int c=event.getKeyCode();if(c==KeyEvent.KEYCODE_VOLUME_UP||c==KeyEvent.KEYCODE_VOLUME_DOWN||c==KeyEvent.KEYCODE_VOLUME_MUTE)return false;if(event.getAction()==KeyEvent.ACTION_DOWN&&c==KeyEvent.KEYCODE_BACK)back();return true;}
 boolean back(){if(overlay==null)return false;if(keyboard!=null){keyboard.dismiss();return true;}hide();return true;}
 public void close(JSONObject d){hide();}
 public void reset(){state=peer=number=0;air=false;digits="";contacts.clear();sms.clear();hide();}
}
