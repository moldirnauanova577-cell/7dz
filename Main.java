import java.util.*;

// ==========================================
// 1. PATTERN: COMMAND (Ақылды үй)
// ==========================================
interface ICommand {
    void execute();
    void undo();
}

class Light {
    public void on() { System.out.println("Шам: Қосылды."); }
    public void off() { System.out.println("Шам: Өшірілді."); }
}

class AirConditioner {
    public void setTemp(int t) { System.out.println("Кондиционер: Температура " + t + "°C қойылды."); }
    public void off() { System.out.println("Кондиционер: Өшірілді."); }
}

class LightOnCommand implements ICommand {
    private Light light;
    public LightOnCommand(Light light) { this.light = light; }
    public void execute() { light.on(); }
    public void undo() { light.off(); }
}

class MacroCommand implements ICommand {
    private List<ICommand> commands;
    public MacroCommand(List<ICommand> commands) { this.commands = commands; }
    public void execute() { System.out.println("--- Макро іске қосылды ---"); commands.forEach(ICommand::execute); }
    public void undo() { System.out.println("--- Макроны болдырмау ---"); commands.forEach(ICommand::undo); }
}

class RemoteControl {
    private Map<Integer, ICommand> slots = new HashMap<>();
    private Stack<ICommand> history = new Stack<>();

    public void setCommand(int slot, ICommand command) { slots.put(slot, command); }

    public void pressButton(int slot) {
        if (!slots.containsKey(slot)) {
            System.out.println("Қате: " + slot + " батырмасына команда тағайындалмаған!");
            return;
        }
        ICommand cmd = slots.get(slot);
        cmd.execute();
        history.push(cmd);
    }

    public void pressUndo() {
        if (!history.isEmpty()) history.pop().undo();
        else System.out.println("Болдырмауға команда жоқ.");
    }
}

// ==========================================
// 2. PATTERN: TEMPLATE METHOD (Есептер генераторы)
// ==========================================
abstract class ReportGenerator {
    public final void generateReport() {
        openConnection();
        createHeader();
        formatData();
        if (customerWantsSave()) saveReport();
        System.out.println("[LOG]: Есеп сәтті аяқталды.");
    }

    abstract void createHeader();
    abstract void formatData();

    void openConnection() { System.out.println("Деректер базасына қосылуда..."); }
    void saveReport() { System.out.println("Есеп файлға сақталды."); }

    // Hook (Перехватчик)
    boolean customerWantsSave() { return true; }
}

class PdfReport extends ReportGenerator {
    void createHeader() { System.out.println("PDF: Логотип және тақырып қойылды."); }
    void formatData() { System.out.println("PDF: Мәліметтер кестеге орналасты."); }
}

class ExcelReport extends ReportGenerator {
    void createHeader() { System.out.println("Excel: Баған атаулары жазылды."); }
    void formatData() { System.out.println("Excel: Формулалар есептелді."); }
}

// ==========================================
// 3. PATTERN: MEDIATOR (Чат жүйесі)
// ==========================================
interface IMediator {
    void sendMessage(String msg, User sender, String channel);
    void registerUser(User user, String channel);
}

abstract class User {
    protected String name;
    protected IMediator mediator;
    public User(String name, IMediator m) { this.name = name; this.mediator = m; }
    public abstract void receive(String msg, String from);
}

class ChatMediator implements IMediator {
    private Map<String, List<User>> channels = new HashMap<>();

    public void registerUser(User user, String channel) {
        channels.computeIfAbsent(channel, k -> new ArrayList<>()).add(user);
        System.out.println("СИСТЕМА: " + user.name + " [" + channel + "] арнасына кірді.");
    }

    public void sendMessage(String msg, User sender, String channel) {
        if (!channels.containsKey(channel)) {
            System.out.println("Қате: Арна табылмады!"); return;
        }
        for (User u : channels.get(channel)) {
            if (u != sender) u.receive(msg, sender.name + " (" + channel + ")");
        }
    }
}

class ChatUser extends User {
    public ChatUser(String name, IMediator m) { super(name, m); }
    public void send(String msg, String channel) { mediator.sendMessage(msg, this, channel); }
    public void receive(String msg, String from) {
        System.out.println("[" + name + " алды]: " + from + " -> " + msg);
    }
}

// ==========================================
// CLIENT CODE (MAIN)
// ==========================================
public class Main {
    public static void main(String[] args) {
        // 1. Command Тестілеу
        System.out.println("--- 1. COMMAND ТЕСТ ---");
        RemoteControl remote = new RemoteControl();
        Light livingRoomLight = new Light();
        ICommand lightOn = new LightOnCommand(livingRoomLight);

        remote.setCommand(1, lightOn);
        remote.pressButton(1);  // Шамды қосу
        remote.pressUndo();     // Болдырмау (өшіру)
        remote.pressButton(5);  // Қате тексеру

        // 2. Template Method Тестілеу
        System.out.println("\n--- 2. TEMPLATE METHOD ТЕСТ ---");
        ReportGenerator pdf = new PdfReport();
        pdf.generateReport();

        // 3. Mediator Тестілеу
        System.out.println("\n--- 3. MEDIATOR ТЕСТ ---");
        ChatMediator chat = new ChatMediator();
        ChatUser u1 = new ChatUser("Бауыржан", chat);
        ChatUser u2 = new ChatUser("Әлия", chat);

        chat.registerUser(u1, "Жұмыс");
        chat.registerUser(u2, "Жұмыс");
        u1.send("Сәлем, жиналыс сағат 10-да!", "Жұмыс");
    }
}