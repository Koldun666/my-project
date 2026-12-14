package presentation;

import domain.*;
import infrastructure.InMemoryActuatorRepository;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

public class Main extends Application {

    private final InMemoryActuatorRepository repo = new InMemoryActuatorRepository();
    private final ActuatorRegistry registry = new ActuatorRegistry(repo);
    private final ObservableList<Actuator> items = FXCollections.observableArrayList();

    private final TableView<Actuator> table = new TableView<>();
    private final TextArea logArea = new TextArea();

    @Override
    public void start(Stage stage) {
        // начальные данные
        registry.add(new LightActuator("L1", "Кухня", 50, 4000));
        registry.add(new CurtainActuator("C1", "Гостиная", 30));
        registry.add(new ThermostatActuator("T1", "Кухня", 22, 20));
        registry.add(new LockActuator("K1", "Прихожая", true, 80));
        refresh();

        // колонки таблицы
        TableColumn<Actuator, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));

        TableColumn<Actuator, String> typeCol = new TableColumn<>("Тип");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType()));

        TableColumn<Actuator, String> roomCol = new TableColumn<>("Комната");
        roomCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRoom()));

        TableColumn<Actuator, String> descCol = new TableColumn<>("Описание");
        descCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().describe()));
        descCol.setPrefWidth(420);

        table.getColumns().addAll(idCol, typeCol, roomCol, descCol);
        table.setItems(items);

        // верхняя панель действий
        Button addLight = new Button("+ Свет");
        Button addCurtain = new Button("+ Шторы");
        Button addThermo = new Button("+ Термостат");
        Button addLock = new Button("+ Замок");
        Button syncAll = new Button("Синхронизировать всё");
        Button removeKitchen = new Button("Удалить комнату 'Кухня'");

        addLight.setOnAction(e -> {
            registry.add(new LightActuator("L" + (items.size() + 1), "Кухня", 50, 4000));
            refresh();
        });
        addCurtain.setOnAction(e -> {
            registry.add(new CurtainActuator("C" + (items.size() + 1), "Гостиная", 30));
            refresh();
        });
        addThermo.setOnAction(e -> {
            registry.add(new ThermostatActuator("T" + (items.size() + 1), "Кухня", 22, 20));
            refresh();
        });
        addLock.setOnAction(e -> {
            registry.add(new LockActuator("K" + (items.size() + 1), "Прихожая", true, 80));
            refresh();
        });
        syncAll.setOnAction(e -> {
            for (Actuator a : registry.snapshot()) {
                for (Map.Entry<String, String> en : a.getDesired().entrySet())
                    a.setReportedState(en.getKey(), en.getValue());
            }
            refresh();
            log("Все устройства синхронизированы");
        });
        removeKitchen.setOnAction(e -> {
            int removed = registry.removeByRoom("Кухня");
            refresh();
            log("Удалено из 'Кухня': " + removed);
        });

        HBox topBar = new HBox(8, addLight, addCurtain, addThermo, addLock, syncAll, removeKitchen);
        topBar.setPadding(new Insets(10));

        // правая панель: действия с выбранным устройством
        VBox right = buildActionsPane();

        logArea.setEditable(false);
        logArea.setPrefHeight(120);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(table);
        root.setRight(right);
        root.setBottom(logArea);

        Scene scene = new Scene(root, 1100, 600);
        stage.setTitle("IoT Smart Home — актуаторы");
        stage.setScene(scene);
        stage.show();
    }

    private VBox buildActionsPane() {
        Label lbl = new Label("Действия с выбранным");
        Button setBrightness = new Button("Яркость...");
        Button setPosition = new Button("Позиция...");
        Button setTemp = new Button("Целевая темп...");
        Button toggleOn = new Button("Вкл/Выкл");
        Button lockToggle = new Button("Закрыть/Открыть");
        Button battery = new Button("Заряд...");

        setBrightness.setOnAction(e -> onSelected(a -> {
            int v = askInt("Яркость 0–100", 50);
            if (v >= 0 && a.isCapabilitySupported("brightness"))
                a.setDesiredState("brightness", String.valueOf(v));
        }));

        setPosition.setOnAction(e -> onSelected(a -> {
            int v = askInt("Позиция 0–100", 50);
            if (v >= 0 && a.isCapabilitySupported("position"))
                a.setDesiredState("position", String.valueOf(v));
        }));

        setTemp.setOnAction(e -> onSelected(a -> {
            int v = askInt("Целевая температура 5–35", 22);
            if (v >= 0 && a.isCapabilitySupported("temperature"))
                a.setDesiredState("temperature", String.valueOf(v));
        }));

        toggleOn.setOnAction(e -> onSelected(a -> {
            if (a.isCapabilitySupported("on_off")) {
                boolean cur = Boolean.parseBoolean(a.getDesired().get("on_off"));
                a.setDesiredState("on_off", String.valueOf(!cur));
            } else if (a.isCapabilitySupported("open_close")) {
                String cur = a.getDesired().get("open_close");
                String next = "OPEN".equals(cur) ? "CLOSE" : "OPEN";
                a.setDesiredState("open_close", next);
            }
        }));

        lockToggle.setOnAction(e -> onSelected(a -> {
            if (a.isCapabilitySupported("lock")) {
                boolean cur = Boolean.parseBoolean(a.getDesired().get("lock"));
                a.setDesiredState("lock", String.valueOf(!cur));
            }
        }));

        battery.setOnAction(e -> onSelected(a -> {
            if (a instanceof BatteryReporter br) {
                int v = askInt("Заряд 0–100", 100);
                if (v >= 0) br.reportBattery(v);
            }
        }));

        VBox box = new VBox(8, lbl, setBrightness, setPosition, setTemp, toggleOn, lockToggle, battery);
        box.setPadding(new Insets(10));
        box.setPrefWidth(180);
        return box;
    }

    private void onSelected(java.util.function.Consumer<Actuator> action) {
        Actuator a = table.getSelectionModel().getSelectedItem();
        if (a == null) { log("Выберите устройство в таблице"); return; }
        try {
            action.accept(a);
            refresh();
            log("OK: " + a.getId() + " — " + a.describe());
        } catch (Exception ex) {
            log("Ошибка: " + ex.getMessage());
        }
    }

    private int askInt(String prompt, int def) {
        TextInputDialog d = new TextInputDialog(String.valueOf(def));
        d.setHeaderText(prompt);
        d.setTitle("Ввод значения");
        var r = d.showAndWait();
        if (r.isEmpty()) return -1;
        try { return Integer.parseInt(r.get().trim()); }
        catch (NumberFormatException ex) { log("Не число: " + r.get()); return -1; }
    }

    private void refresh() {
        items.setAll(registry.snapshot());
        table.refresh();
    }

    private void log(String s) {
        logArea.appendText(s + "\n");
    }

    public static void main(String[] args) {
        launch(args);
    }
}