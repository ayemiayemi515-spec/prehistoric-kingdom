package com.example.prehistorickingdom.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class PrehistoricKingdom extends ApplicationAdapter {
    private ShapeRenderer shapes;
    private OrthographicCamera camera;
    private final ArrayList<Unit> villagers = new ArrayList<>();
    private final ArrayList<Resource> resources = new ArrayList<>();
    private final ArrayList<Dino> dinos = new ArrayList<>();
    private Unit selected;
    private int food = 30, wood = 20, stone = 10, day = 1;
    private float dayTimer = 0, messageTimer = 4;
    private String message = "Tap a villager, then tap a resource to gather!";
    private float worldW = 1200, worldH = 760;
    private final Random random = new Random(7);

    @Override public void create() {
        shapes = new ShapeRenderer();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 1200, 760);
        villagers.add(new Unit(560, 350));
        villagers.add(new Unit(600, 370));
        for (int i=0;i<18;i++) {
            float x=90+random.nextFloat()*1020, y=100+random.nextFloat()*560;
            int type=i%3;
            resources.add(new Resource(x,y,type));
        }
        dinos.add(new Dino(900, 520));
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                Vector2 p = camera.unproject(new Vector2(sx, sy));
                handleTap(p.x, p.y);
                return true;
            }
            @Override public boolean keyDown(int keycode) {
                if (keycode==Input.Keys.ESCAPE || keycode==Input.Keys.BACK) Gdx.app.exit();
                return false;
            }
        });
    }

    private void handleTap(float x, float y) {
        // Bottom command strip
        if (y < 66) {
            if (x < 210) {
                if (food >= 10) { food-=10; villagers.add(new Unit(560+random.nextInt(50),350+random.nextInt(50))); say("A new villager joined the tribe!"); }
                else say("Need 10 food to recruit a villager.");
            } else if (x < 420) {
                if (wood >= 15 && stone >= 5) { wood-=15; stone-=5; say("Hut built! Your tribe is growing."); }
                else say("A hut needs 15 wood and 5 stone.");
            } else if (x < 630) {
                say("Objective: gather food, wood and stone to grow your tribe.");
            }
            return;
        }
        for (Unit u : villagers) {
            if (Vector2.dst(x,y,u.x,u.y)<25) { selected=u; say("Villager selected. Tap a resource or ground."); return; }
        }
        if (selected != null) {
            for (Resource r : resources) {
                if (Vector2.dst(x,y,r.x,r.y)<30) { selected.targetX=r.x; selected.targetY=r.y; selected.target=r; say("Gathering resource..."); return; }
            }
            selected.targetX=x; selected.targetY=y; selected.target=null;
            say("Moving villager.");
        }
    }

    private void say(String s) { message=s; messageTimer=3.2f; }

    @Override public void render() {
        float dt=Math.min(Gdx.graphics.getDeltaTime(),0.05f);
        dayTimer+=dt; messageTimer-=dt;
        if(dayTimer>75){day++;dayTimer=0;say("Day "+day+" begins. Keep your tribe supplied!");}
        for(Unit u:villagers) {
            if(u.targetX>=0) {
                float dx=u.targetX-u.x, dy=u.targetY-u.y, d=(float)Math.sqrt(dx*dx+dy*dy);
                if(d>3){u.x+=dx/d*75*dt;u.y+=dy/d*75*dt;}
                else if(u.target!=null) {
                    u.gather+=dt;
                    if(u.gather>2.5f) {
                        u.gather=0;
                        if(u.target.amount>0) {
                            u.target.amount--;
                            if(u.target.type==0) food+=3;
                            else if(u.target.type==1) wood+=3;
                            else stone+=2;
                        } else {u.target=null;u.targetX=-1;}
                    }
                } else {u.targetX=-1;}
            }
        }
        for(Dino d:dinos){d.t+=dt; d.x+=Math.sin(d.t*0.45f)*dt*9;}
        ScreenUtils.clear(0.22f,0.34f,0.20f,1);
        camera.update();
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        // grassy tile pattern
        for(int x=0;x<1200;x+=48) for(int y=70;y<760;y+=48) {
            shapes.setColor(((x/48+y/48)%2==0)?new Color(0.25f,0.39f,0.22f,1):new Color(0.23f,0.36f,0.20f,1));
            shapes.rect(x,y,46,46);
        }
        // river
        shapes.setColor(0.20f,0.43f,0.55f,1); shapes.rect(0,650,1200,35);
        // resources
        for(Resource r:resources) if(r.amount>0) {
            if(r.type==0){shapes.setColor(0.72f,0.25f,0.18f,1);shapes.circle(r.x,r.y,13);}
            else if(r.type==1){shapes.setColor(0.25f,0.16f,0.08f,1);shapes.rect(r.x-7,r.y-15,14,30);shapes.setColor(0.12f,0.35f,0.15f,1);shapes.circle(r.x,r.y+12,22);}
            else {shapes.setColor(0.48f,0.49f,0.50f,1);shapes.circle(r.x,r.y,15);}
        }
        // villagers
        for(Unit u:villagers) {
            shapes.setColor(u==selected?Color.YELLOW:new Color(0.92f,0.72f,0.48f,1));
            shapes.circle(u.x,u.y,11);
            shapes.setColor(0.20f,0.12f,0.08f,1); shapes.rect(u.x-5,u.y-15,10,8);
        }
        // dinosaur
        for(Dino d:dinos) {
            shapes.setColor(0.34f,0.52f,0.24f,1); shapes.ellipse(d.x-35,d.y-16,70,34);
            shapes.circle(d.x+29,d.y+12,14);
            shapes.setColor(0.18f,0.25f,0.13f,1); shapes.rect(d.x-22,d.y-30,9,18);shapes.rect(d.x+12,d.y-30,9,18);
        }
        // command bar
        shapes.setColor(0.10f,0.10f,0.10f,0.94f); shapes.rect(0,0,1200,66);
        shapes.setColor(0.28f,0.40f,0.24f,1); shapes.rect(10,10,190,46); shapes.rect(220,10,190,46); shapes.rect(430,10,190,46);
        shapes.setColor(0.85f,0.85f,0.78f,1);
        shapes.end();

        // Text via simple built-in bitmap font
        batchBegin();
        font.draw(batch, "PREHISTORIC KINGDOM", 18, 742);
        font.draw(batch, "Food: "+food+"   Wood: "+wood+"   Stone: "+stone+"   Day: "+day, 18, 710);
        font.draw(batch, "RECRUIT (10 FOOD)", 22, 39);
        font.draw(batch, "BUILD HUT", 265, 39);
        font.draw(batch, "HELP", 500, 39);
        if(messageTimer>0) font.draw(batch,message,360,710);
        font.draw(batch,"Tap villager = select | Tap resource = gather | Tap ground = move", 650,39);
        batch.end();
    }

    private com.badlogic.gdx.graphics.g2d.SpriteBatch batch;
    private com.badlogic.gdx.graphics.g2d.BitmapFont font;
    private void batchBegin() {
        if(batch==null){batch=new com.badlogic.gdx.graphics.g2d.SpriteBatch();font=new com.badlogic.gdx.graphics.g2d.BitmapFont();font.getData().setScale(1.15f);}
        batch.setProjectionMatrix(camera.combined);batch.begin();
    }

    @Override public void dispose(){shapes.dispose();if(batch!=null)batch.dispose();if(font!=null)font.dispose();}

    private static class Unit {
        float x,y,targetX=-1,targetY=-1,gather=0; Resource target;
        Unit(float x,float y){this.x=x;this.y=y;}
    }
    private static class Resource {
        float x,y; int type,amount=5;
        Resource(float x,float y,int type){this.x=x;this.y=y;this.type=type;}
    }
    private static class Dino {float x,y,t; Dino(float x,float y){this.x=x;this.y=y;}}
}
