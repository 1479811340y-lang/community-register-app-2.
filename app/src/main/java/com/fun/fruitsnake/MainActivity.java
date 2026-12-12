package com.fun.fruitsnake;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.*;
import android.view.*;
import java.util.*;

public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Color.rgb(15,35,27));getWindow().setNavigationBarColor(Color.rgb(15,35,27));setContentView(new Game());}
 class Game extends View {
  Paint p=new Paint(3); Handler h=new Handler(); ArrayList<Point> snake=new ArrayList<>(); Point food=new Point(); Random r=new Random();
  int dir=1,next=1,score=0,best=0; boolean started=false,over=false,paused=false; long last=0; float cell,ox,oy,board;
  String[] fruits={"🍎","🍐","🍓","🍊","🍇","🍒","🍉","🍍","🥝"}; String fruit="🍎";
  Runnable tick=new Runnable(){public void run(){if(started&&!paused&&!over){step();invalidate();h.postDelayed(this,Math.max(65,155-score*2));}}};
  Game(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);reset();}
  void reset(){snake.clear();snake.add(new Point(9,10));snake.add(new Point(8,10));snake.add(new Point(7,10));dir=next=1;score=0;over=false;paused=false;placeFood();invalidate();}
  void placeFood(){boolean ok;do{food.set(r.nextInt(20),r.nextInt(20));ok=true;for(Point q:snake)if(q.equals(food))ok=false;}while(!ok);fruit=fruits[r.nextInt(fruits.length)];}
  void step(){dir=next;Point head=snake.get(0),n=new Point(head.x,head.y);if(dir==0)n.y--;if(dir==1)n.x++;if(dir==2)n.y++;if(dir==3)n.x--;if(n.x<0||n.y<0||n.x>=20||n.y>=20){over=true;return;}boolean eat=n.equals(food);for(int i=0;i<snake.size()-(eat?0:1);i++)if(snake.get(i).equals(n)){over=true;return;}snake.add(0,n);if(eat){score+=10;best=Math.max(best,score);placeFood();}else snake.remove(snake.size()-1);}
  void start(){if(over)reset();started=true;paused=false;h.removeCallbacks(tick);h.postDelayed(tick,155);invalidate();}
  protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),hh=getHeight();c.drawColor(Color.rgb(15,35,27));p.setColor(Color.WHITE);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextSize(w*.075f);c.drawText("🍎 水果贪吃蛇 🐍",w/2,hh*.075f,p);
   p.setTextSize(w*.042f);p.setColor(Color.rgb(195,230,204));c.drawText("得分  "+score+"          最高  "+best,w/2,hh*.13f,p);
   board=Math.min(w-32,hh*.59f);cell=board/20;ox=(w-board)/2;oy=hh*.18f;
   p.setColor(Color.rgb(27,54,43));c.drawRoundRect(ox-4,oy-4,ox+board+4,oy+board+4,18,18,p);
   p.setColor(Color.rgb(37,68,53));for(int i=0;i<=20;i++){float a=ox+i*cell;c.drawLine(a,oy,a,oy+board,p);float b=oy+i*cell;c.drawLine(ox,b,ox+board,b,p);}
   p.setTextSize(cell*.85f);p.setTextAlign(Paint.Align.CENTER);c.drawText(fruit,ox+(food.x+.5f)*cell,oy+(food.y+.78f)*cell,p);
   for(int i=snake.size()-1;i>=0;i--){Point q=snake.get(i);p.setColor(i==0?Color.rgb(153,239,102):Color.rgb(70,178,91));float x=ox+q.x*cell,y=oy+q.y*cell;c.drawRoundRect(x+1,y+1,x+cell-1,y+cell-1,cell*.25f,cell*.25f,p);if(i==0){p.setColor(Color.rgb(18,54,28));c.drawCircle(x+cell*.35f,y+cell*.35f,cell*.07f,p);c.drawCircle(x+cell*.68f,y+cell*.35f,cell*.07f,p);}}
   float cy=oy+board+hh*.105f;String[] labels={"⬅","⬆","⬇","➡"};float[] xx={w*.2f,w*.4f,w*.6f,w*.8f};for(int i=0;i<4;i++){p.setColor(Color.rgb(43,91,65));c.drawRoundRect(xx[i]-w*.085f,cy-w*.07f,xx[i]+w*.085f,cy+w*.07f,18,18,p);p.setColor(Color.WHITE);p.setTextSize(w*.075f);c.drawText(labels[i],xx[i],cy+w*.025f,p);}
   float by=cy+hh*.13f;p.setColor(Color.rgb(42,132,79));c.drawRoundRect(w*.18f,by-w*.04f,w*.48f,by+w*.04f,18,18,p);c.drawRoundRect(w*.53f,by-w*.04f,w*.82f,by+w*.04f,18,18,p);p.setColor(Color.WHITE);p.setTextSize(w*.043f);c.drawText(started&&!over?(paused?"继续":"暂停"):"开始游戏",w*.33f,by+w*.014f,p);c.drawText("重新开始",w*.675f,by+w*.014f,p);
   if(!started||over||paused){p.setColor(0xCC07150E);c.drawRoundRect(ox+cell,oy+board*.34f,ox+board-cell,oy+board*.66f,20,20,p);p.setColor(Color.WHITE);p.setTextSize(w*.065f);String title=over?"游戏结束":paused?"已暂停":"准备好了吗？";c.drawText(title,w/2,oy+board*.47f,p);p.setTextSize(w*.038f);c.drawText(over?"点击开始再来一局":paused?"点击继续游戏":"点击下方开始游戏",w/2,oy+board*.55f,p);}
  }
  public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_DOWN)return true;float x=e.getX(),y=e.getY(),w=getWidth(),hh=getHeight(),cy=oy+board+hh*.105f,by=cy+hh*.13f;if(y>by-hh*.05f&&y<by+hh*.05f){if(x<w*.5f){if(!started||over)start();else{paused=!paused;if(!paused)h.postDelayed(tick,150);}}else{h.removeCallbacks(tick);started=false;reset();}return true;}if(y>cy-hh*.08f&&y<cy+hh*.08f){int d=x<w*.3f?3:x<w*.5f?0:x<w*.7f?2:1;turn(d);return true;}return true;}
  void turn(int d){if((d+2)%4!=dir)next=d;if(!started)start();}
 }
}
