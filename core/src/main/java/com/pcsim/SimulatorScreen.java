package com.pcsim;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import java.util.HashMap;
import java.util.Map;

/** Игровой экран: ретро-CRT интерфейс, магазин, комната и сборка. */
public class SimulatorScreen extends ScreenAdapter {
    private final PCSimulatorGame game;
    private final GameState state;
    private Stage stage;
    private Skin skin;
    private Table root;
    private World world;
    private final Array<Body> props = new Array<Body>();
    private final Map<String, CheckBox> checks = new HashMap<String, CheckBox>();
    private String screen = "main", category = "Процессор", message = "Добро пожаловать! Начните собирать свой компьютер.";
    private boolean cursor = true, paused = false;
    private float cursorTime, miningTime, touchX, touchY;
    private int roomIndex;
    private float cameraX, cameraY;

    public SimulatorScreen(PCSimulatorGame game) {
        this.game=game; this.state=game.state();
        stage = new Stage(new ScreenViewport());
        skin = makeSkin();
        world = new World(new Vector2(0, -9.8f), true);
        createRoomPhysics();
        InputMultiplexer inputs = new InputMultiplexer(stage, new GameInput());
        Gdx.input.setInputProcessor(inputs);
        showMain();
    }

    private Skin makeSkin() {
        Skin s = new Skin();
        s.add("default-font", game.font());
        s.add("white", com.badlogic.gdx.graphics.Texture.createSolid(1,1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888));
        com.badlogic.gdx.graphics.g2d.BitmapFont f = game.font();
        Label.LabelStyle label = new Label.LabelStyle(f, Color.WHITE); s.add("default", label);
        TextButton.TextButtonStyle button = new TextButton.TextButtonStyle();
        button.font=f; button.fontColor=Color.WHITE; button.overFontColor=Color.ORANGE; button.downFontColor=Color.ORANGE;
        button.up=new com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(new com.badlogic.gdx.graphics.g2d.TextureRegion(s.get(com.badlogic.gdx.graphics.Texture.class)));
        button.over=button.up; button.down=button.up; s.add("default",button);
        TextField.TextFieldStyle field = new TextField.TextFieldStyle(); field.font=f; field.fontColor=Color.WHITE; field.cursor=button.up; field.selection=button.up; field.background=button.up; s.add("default",field);
        CheckBox.CheckBoxStyle cb = new CheckBox.CheckBoxStyle(); cb.font=f; cb.fontColor=Color.WHITE; cb.checkboxOn=button.up; cb.checkboxOff=button.up; s.add("default",cb);
        Slider.SliderStyle slider = new Slider.SliderStyle(); slider.background=button.up; slider.knob=button.up; s.add("default-horizontal",slider);
        return s;
    }

    private void createRoomPhysics() {
        BodyDef groundDef=new BodyDef(); groundDef.position.set(0,0);
        Body ground=world.createBody(groundDef); PolygonShape floor=new PolygonShape(); floor.setAsBox(30,0.25f);
        ground.createFixture(floor,0); floor.dispose();
        BodyDef wallDef=new BodyDef(); wallDef.position.set(-12,5); Body wall=world.createBody(wallDef);
        PolygonShape wallShape=new PolygonShape(); wallShape.setAsBox(0.25f,5); wall.createFixture(wallShape,0); wallShape.dispose();
        for(int i=0;i<4;i++) spawnBox(-6+i*3, 5+i*0.7f);
    }
    private void spawnBox(float x,float y) {
        BodyDef def=new BodyDef(); def.type=BodyDef.BodyType.DynamicBody; def.position.set(x,y); Body b=world.createBody(def);
        PolygonShape shape=new PolygonShape(); shape.setAsBox(0.45f,0.45f); FixtureDef fixture=new FixtureDef(); fixture.shape=shape; fixture.density=1; fixture.friction=.5f; b.createFixture(fixture); shape.dispose(); props.add(b);
    }

    private void base(String title) {
        stage.clear(); root=new Table(); root.setFillParent(true); root.pad(22); root.defaults().pad(7);
        root.setBackground(new com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(new com.badlogic.gdx.graphics.g2d.TextureRegion(skin.get(com.badlogic.gdx.graphics.Texture.class))));
        root.add().growX(); root.add(new Label("● PC SIMULATOR / CRT-OS",skin)).right().row();
        Label header=new Label(title+(cursor?"_":" "),skin); header.setColor(Color.ORANGE); header.setFontScale(1.6f); root.add(header).colspan(2).pad(14).row();
        root.add().colspan(2).growY().row(); stage.addActor(root);
    }
    private void addContent(Table content) { root.add(content).colspan(2).grow().row(); root.add().colspan(2).growY().row(); }
    private TextButton button(String text,Runnable action) {
        TextButton b=new TextButton("[ "+text+" ]",skin); b.addListener(new ClickListener(){@Override public void clicked(InputEvent e,float x,float y){action.run();}}); return b;
    }
    private Label label(String text) { return new Label(text,skin); }
    private void showMain() {
        screen="main"; base("PC Simulator"); Table c=new Table(); c.defaults().pad(12);
        c.add(label("Комната за монитором • собери ПК своей мечты")).colspan(2).row();
        c.add(button("Старт",()->showStart())).width(240).row();
        c.add(button("Магазин",()->showShop())).width(240).row();
        c.add(button("Об игре",()->showAbout())).width(240).row();
        c.add(button("Настройки",()->showSettings())).width(240).row();
        c.add(button("Выход",()->{state.save();Gdx.app.exit();})).width(240).row();
        c.add(label("🌐   🛒   🎮   ⚙   ?   Discord")).colspan(2).padTop(20).row();
        addContent(c); root.add(label(String.format("$ %.0f     ₿ %.4f",state.money,state.bitcoin))).colspan(2).row();
    }
    private void showStart() {
        screen="start"; base("Новая сцена"); Table c=new Table(); c.defaults().pad(12);
        c.add(button("Обучение / Новая игра",()->showRoomSetup())).row();
        c.add(button("Загрузить игру: "+state.roomName,()->showRoom())).row();
        c.add(button("Пример",()->{message="Примерная сборка загружена.";showRoom();})).row();
        c.add(button("Вернуться",()->showMain())).row(); addContent(c);
    }
    private void showRoomSetup() {
        screen="roomSetup"; base("Настройки комнаты"); Table c=new Table(); c.defaults().pad(10);
        TextField name=new TextField(state.roomName,skin); c.add(label("Имя сцены:")).right(); c.add(name).width(260).row();
        c.add(button("< Комната: "+state.roomType+" >",()->{String[] types={"Маленькая","Средняя","Большая двухэтажная"};roomIndex=(roomIndex+1)%types.length;state.roomType=types[roomIndex];showRoomSetup();})).colspan(2).row();
        c.add(button("Расширенные опции",()->showAdvanced())).colspan(2).row();
        c.add(button("Создать",()->{state.roomName=name.getText();showRoom();}));c.add(button("Вернуться",()->showStart())).row(); addContent(c);
    }
    private void showAdvanced() {
        screen="advanced"; base("Расширенные настройки"); Table c=new Table(); c.defaults().pad(12);
        CheckBox gravity=new CheckBox(" Гравитация",skin); gravity.setChecked(state.gravity);
        CheckBox hardcore=new CheckBox(" Хардкор (без подсказок)",skin); hardcore.setChecked(state.hardcore);
        c.add(gravity).row(); c.add(hardcore).row();
        c.add(button("Сохранить",()->{state.gravity=gravity.isChecked();state.hardcore=hardcore.isChecked();world.setGravity(new Vector2(0,state.gravity?-9.8f:0));showRoomSetup();})).row();
        c.add(button("Вернуться",()->showRoomSetup())).row(); addContent(c);
    }
    private void showSettings() {
        screen="settings";base("Настройки");Table c=new Table();c.defaults().pad(10);
        c.add(label("FPS: 60    Разрешение: x1.0    Управление: ПК / тач")).row();
        CheckBox fps=new CheckBox(" Показывать FPS",skin);fps.setChecked(true);c.add(fps).row();
        c.add(button("Громкость 100%",()->message="Громкость меню: 100% (настройка готова к подключению звука)")).row();
        c.add(button("Вернуться",()->showMain())).row();addContent(c);
    }
    private void showAbout() {
        screen="about";base("Об игре");Table c=new Table();c.defaults().pad(8);
        c.add(label("PC Simulator — учебный прототип на libGDX + Box2D.")).row();
        c.add(label("WASD/стрелки: движение • E: действие • Esc: пауза")).row();
        c.add(label("В магазине купи компоненты, затем установи их в ПК.")).row();
        c.add(button("Вернуться",()->showMain())).row();addContent(c);
    }
    private void showRoom() {
        screen="room";base(state.roomName+" — "+state.roomType);Table c=new Table();c.defaults().pad(8);
        c.add(label("Комната • стол • полки • коробки • blueprint")).colspan(2).row();
        c.add(label("Камера: "+(int)cameraX+", "+(int)cameraY+"    Температура: "+(int)state.temperature+"°C")).colspan(2).row();
        c.add(label("Компоненты ПК: CPU "+value(state.installedCpu)+" | MB "+value(state.installedBoard))).colspan(2).row();
        c.add(label("RAM "+value(state.installedRam)+" | GPU "+value(state.installedGpu)+" | PSU "+value(state.installedPsu))).colspan(2).row();
        c.add(label("Коробки на полу подчиняются Box2D. Молоток: нажми E рядом с коробкой.")).colspan(2).row();
        c.add(button("🛒 Магазин",()->showShop()));c.add(button("Собрать ПК",()->showBuild())).row();
        c.add(button("Рабочий стол / ПК",()->showOs())).c.add(button("+ Заработок",()->showEarn())).row();
        c.add(button("Свет: "+(state.light?"ВКЛ":"ВЫКЛ"),()->{state.light=!state.light;showRoom();}));
        c.add(button("Кондиционер −1°C",()->{state.temperature=Math.max(-20,state.temperature-1);showRoom();})).row();
        c.add(button("Мусорка: выбросить предмет",()->{if(!state.inventory.isEmpty())state.inventory.remove(state.inventory.size()-1);message="Предмет выброшен.";showRoom();}));
        c.add(button("Blueprint",()->{message=state.hardcore?"Подсказки отключены в хардкоре.":"CPU→сокет, RAM→слоты DIMM, GPU→PCIe, PSU→питание, Storage→SATA/NVMe.";showRoom();})).row();
        c.add(button("Пауза",()->showPause()));c.add(button("Главное меню",()->{state.save();showMain();})).row(); addContent(c);
        root.add(label(message)).colspan(2).row();
    }
    private String value(String v){return v.isEmpty()?"—":v;}

    private void showShop() {
        screen="shop";base("Магазин комплектующих");Table c=new Table();Table cats=new Table();cats.defaults().pad(3);
        ScrollPane categoryPane=new ScrollPane(cats,skin);categoryPane.setFadeScrollBars(false);
        for(final String cat:Catalog.categories())cats.add(button(cat,()->{category=cat;showShop();})).width(200).row();
        Table items=new Table();items.defaults().pad(5);int col=0;
        for(final Catalog.Part part:Catalog.PARTS)if(part.category.equals(category)){
            Table card=new Table();card.pad(8);card.add(label("▣  "+part.name)).width(245).row();
            card.add(label(part.price==0?"₿ Премиум / разблокировать":"$"+part.price)).row();
            card.add(button(part.price==0?"Разблокировать":"Купить",()->buy(part))).row();
            items.add(card).width(270);if(++col%2==0)items.row();
        }
        ScrollPane itemPane=new ScrollPane(items,skin);itemPane.setFadeScrollBars(false);
        c.add(categoryPane).width(220).growY();c.add(itemPane).grow();c.row();c.add(button("Вернуться",()->showRoom())).colspan(2).row();
        addContent(c);root.add(label(String.format("Баланс: $%.0f    ₿ %.4f",state.money,state.bitcoin))).colspan(2).row();
    }
    private void buy(Catalog.Part p) {
        if(p.price<=0){message="Для премиум-предмета нужны BTC. Заработай их в меню EZ Mining.";showShop();return;}
        if(state.money<p.price){message="Недостаточно денег для покупки "+p.name;showShop();return;}
        state.money-=p.price;state.inventory.add(p.name);message="Куплено: "+p.name+". Открой сборку ПК, чтобы установить.";state.save();showShop();
    }
    private void showBuild() {
        screen="build";base("Сборка компьютера");Table c=new Table();c.defaults().pad(6);
        c.add(label("Выбери купленный компонент. Совместимость сокета, памяти и питания проверяется.")).colspan(2).row();
        buildSlot(c,"Процессор",state.installedCpu);buildSlot(c,"Материнская плата",state.installedBoard);buildSlot(c,"Оперативная память",state.installedRam);
        buildSlot(c,"Видеокарта",state.installedGpu);buildSlot(c,"Блок питания",state.installedPsu);buildSlot(c,"Память",state.installedStorage);
        c.add(button("Проверить и включить ПК",()->powerOn())).row();c.add(button("Вернуться",()->showRoom())).row();addContent(c);root.add(label(message)).colspan(2).row();
    }
    private void buildSlot(final Table c,final String cat,final String current) {
        c.add(label(cat+": "+value(current))).width(360);
        SelectBox<String> select=new SelectBox<String>(skin);Array<String> choices=new Array<String>();choices.add("— выбрать —");
        for(String item:state.inventory){Catalog.Part p=Catalog.find(item);if(p!=null&&p.category.equals(cat))choices.add(item);}
        select.setItems(choices);c.add(select).width(280);
        c.add(button("Установить",()->{String selected=select.getSelected();if(!selected.equals("— выбрать —"))install(cat,selected);})).row();
    }
    private void install(String cat,String name) {
        Catalog.Part part=Catalog.find(name);Catalog.Part board=Catalog.find(state.installedBoard);
        if(cat.equals("Материнская плата")&&!state.installedCpu.isEmpty()){
            Catalog.Part cpu=Catalog.find(state.installedCpu);if(cpu!=null&&!cpu.socket.equals(part.socket)){message="Ошибка: сокет CPU "+cpu.socket+" не подходит плате "+part.socket;showBuild();return;}}
        if(cat.equals("Процессор")&&!state.installedBoard.isEmpty()&&board!=null&&!part.socket.equals(board.socket)){message="Ошибка: сокет CPU не совпадает с материнской платой.";showBuild();return;}
        if(cat.equals("Оперативная память")&&board!=null&&!part.memory.equals(board.memory)){message="Ошибка: тип RAM не поддерживается платой (нужен "+board.memory+").";showBuild();return;}
        if(cat.equals("Блок питания")){int need=100;Catalog.Part cpu=Catalog.find(state.installedCpu),gpu=Catalog.find(state.installedGpu);if(cpu!=null)need+=cpu.watts;if(gpu!=null)need+=gpu.watts;if(part.watts<need){message="Недостаточная мощность БП: требуется около "+need+"W.";showBuild();return;}}
        if(cat.equals("Процессор"))state.installedCpu=name;else if(cat.equals("Материнская плата"))state.installedBoard=name;
        else if(cat.equals("Оперативная память"))state.installedRam=name;else if(cat.equals("Видеокарта"))state.installedGpu=name;
        else if(cat.equals("Блок питания"))state.installedPsu=name;else if(cat.equals("Память"))state.installedStorage=name;
        state.inventory.remove(name);message=name+" установлен.";state.save();showBuild();
    }
    private void powerOn() {
        if(!state.isPcComplete()){message="Не хватает обязательных компонентов: CPU, материнская плата, RAM, PSU и накопитель.";showBuild();return;}
        if(state.temperature>30){message="Перегрев комнаты! Охлади помещение кондиционером.";showBuild();return;}
        state.pcPowered=true;message="BIOS загружен. Система готова.";state.save();showOs();
    }
    private void showOs() {
        screen="os";if(!state.pcPowered){base("ПК выключен");Table c=new Table();c.add(label("Собери компьютер и включи его, чтобы запустить ОС.")).row();c.add(button("Попробовать включить",()->{if(state.isPcComplete())powerOn();else{message="Сначала собери совместимую конфигурацию.";showOs();}})).row();c.add(button("Назад",()->showRoom())).row();addContent(c);return;}
        if(state.temperature>90){state.pcPowered=false;message="Аварийное отключение: температура CPU выше 90°C.";showOs();return;}
        base("BIOS → Admin → Рабочий стол");Table c=new Table();c.defaults().pad(6);
        c.add(label("Admin  |  CPU: "+state.installedCpu+"  | RAM: "+state.installedRam+"  | GPU: "+value(state.installedGpu))).colspan(2).row();
        String[] apps={"Frequency Settings","EZ Mining","RGB Controller","Daily Market","System Info","Disk Management","File Manager","Personalization","Paint","Text Editor","Terminal","Video Player","App Downloader","Калькулятор","Браузер"};
        for(final String app:apps)c.add(button(app,()->openApp(app))).width(245);c.row();
        c.add(button("⏻ Выключить ПК",()->{state.pcPowered=false;showRoom();})).row();c.add(button("Назад",()->showRoom())).row();addContent(c);
    }
    private void openApp(String app) {
        screen="app";base(app);Table c=new Table();c.defaults().pad(8);
        String info;
        if(app.equals("EZ Mining")){info="Майнинг работает, пока ПК включён. Скорость зависит от видеокарты.";}
        else if(app.equals("System Info")){info="CPU: "+state.installedCpu+" / RAM: "+state.installedRam+" / GPU: "+value(state.installedGpu)+" / "+state.temperature+"°C";}
        else if(app.equals("Frequency Settings")){info="Температура: "+state.temperature+"°C. Разгон повышает риск перегрева.";}
        else if(app.equals("Terminal")){info="Команды: help, exit, clear, dir";}
        else info="Приложение "+app+" запущено в демонстрационном режиме.";
        c.add(label(info)).row();
        if(app.equals("EZ Mining"))c.add(button("Майнить ₿ / собрать награду",()->{state.bitcoin+=Math.max(.0001f,hashRate())*.001f;state.money+=Math.max(1,hashRate());state.save();message="Майнинг завершён: начислены деньги и BTC.";showOs();})).row();
        if(app.equals("Frequency Settings")){c.add(button("Разгон +10%",()->{state.temperature+=8;message=state.temperature>150?"CPU перегорел! ПК выключен.":state.temperature>90?"Предупреждение: температура выше 90°C!":"Частота увеличена.";if(state.temperature>150)state.pcPowered=false;showOs();})).row();}
        if(app.equals("Personalization"))c.add(button("Сменить обои / пароль",()->message="Персонализация обновлена.")).row();
        if(app.equals("Terminal"))c.add(new TextField("help",skin)).row();
        c.add(button("Назад к рабочему столу",()->showOs())).row();addContent(c);
    }
    private float hashRate(){String gpu=state.installedGpu.toLowerCase();if(gpu.contains("4090"))return 20;if(gpu.contains("4080")||gpu.contains("7900"))return 12;if(gpu.contains("3080")||gpu.contains("4070"))return 8;if(gpu.contains("3060")||gpu.contains("2060"))return 4;return 1;}
    private void showEarn() {
        screen="earn";base("Заработок");Table c=new Table();c.defaults().pad(9);
        c.add(label("Курс дня: 1 BTC = $"+(25000+(int)(Math.random()*18000)))).row();
        c.add(button("Выполнить заказ: офисный ПК (+$250)",()->{state.money+=250;message="Заказ выполнен! Получено $250.";state.save();showEarn();})).row();
        c.add(button("Ежедневное вознаграждение (+$50)",()->{state.money+=50;state.save();showEarn();})).row();
        c.add(button("Обменять 0.01 BTC на $",()->{if(state.bitcoin>=.01f){state.bitcoin-=.01f;state.money+=350;state.save();}else message="Недостаточно BTC.";showEarn();})).row();
        c.add(button("Вернуться",()->showRoom())).row();addContent(c);
    }
    private void showPause() {
        paused=true;screen="pause";base("Пауза");Table c=new Table();c.defaults().pad(10);
        c.add(label("Звук: 100%       Чувствительность: x2")).row();
        c.add(button("Выйти без сохранения",()->{state.pcPowered=false;showMain();})).row();
        c.add(button("Домой / сохранить",()->{state.save();showMain();})).row();
        c.add(button("Вернуться в игру",()->{paused=false;showRoom();})).row();addContent(c);
    }
    @Override public void render(float delta) {
        float dt=Math.min(delta,.05f);world.step(dt,6,2);
        cursorTime+=dt;if(cursorTime>0.5f){cursor=!cursor;cursorTime=0;}
        if(state.pcPowered&&screen.equals("room")){miningTime+=dt;if(miningTime>20){state.bitcoin+=.0001f*hashRate();miningTime=0;state.save();}}
        ScreenUtils.clear(0,0,0,1);stage.act(dt);stage.draw();
        game.font().setColor(Color.GREEN);game.font().draw(stage.getBatch(),"FPS "+Gdx.graphics.getFramesPerSecond(),Gdx.graphics.getWidth()-110,Gdx.graphics.getHeight()-14);game.font().setColor(Color.WHITE);
        // Состояния дин��мических тел Box2D сохраняются даже при переходах между меню.
    }
    @Override public void resize(int width,int height){stage.getViewport().update(width,height,true);}
    @Override public void hide(){state.save();}
    @Override public void dispose(){stage.dispose();skin.dispose();world.dispose();}

    private class GameInput extends InputAdapter {
        @Override public boolean keyDown(int keycode){
            if(keycode==Input.Keys.ESCAPE){if(screen.equals("room"))showPause();else showMain();return true;}
            if(keycode==Input.Keys.E){message="Использовано: коробка / предмет рядом с игроком.";if(screen.equals("room"))showRoom();return true;}
            if(keycode==Input.Keys.W||keycode==Input.Keys.UP)cameraY+=1;
            if(keycode==Input.Keys.S||keycode==Input.Keys.DOWN)cameraY-=1;
            if(keycode==Input.Keys.A||keycode==Input.Keys.LEFT)cameraX-=1;
            if(keycode==Input.Keys.D||keycode==Input.Keys.RIGHT)cameraX+=1;
            return false;
        }
        @Override public boolean touchDown(int x,int y,int pointer,int button){touchX=x;touchY=y;return false;}
        @Override public boolean touchDragged(int x,int y,int pointer){float dx=x-touchX,dy=y-touchY;cameraX+=dx*.02f;cameraY-=dy*.02f;touchX=x;touchY=y;return false;}
        @Override public boolean scrolled(float amountX,float amountY){return false;}
    }
}
