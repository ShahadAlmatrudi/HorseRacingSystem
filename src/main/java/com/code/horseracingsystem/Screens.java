package com.code.horseracingsystem;

import com.code.horseracingsystem.Records.ArchivedHorse;
import com.code.horseracingsystem.Records.Horse;
import com.code.horseracingsystem.Records.Option;
import com.code.horseracingsystem.Records.Totals;
import com.code.horseracingsystem.Records.TrackTotal;
import com.code.horseracingsystem.Records.TrainerTotal;
import com.code.horseracingsystem.Records.Win;

import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;

/** Builds the content of each screen. */
final class Screens {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    private final RacingRepository racing;

    Screens(RacingRepository racing) { this.racing = racing; }

    // ---------- guest ----------

    Node overview() {
        HBox totals = new HBox(48);
        VBox trainers = new VBox(14);
        VBox wins = new VBox(10);
        HBox columns = new HBox(48, titled("Prize money by trainer", trainers), titled("Latest winners", wins));
        columns.getChildren().forEach(node -> {
            HBox.setHgrow(node, Priority.ALWAYS);
            ((Region) node).setPrefWidth(1); // share the width equally
        });
        VBox page = page("Overview", totals, columns);
        load(page, racing::totals, all -> fillTotals(totals, all));
        load(page, racing::trainers, all -> fillTrainerBars(trainers, all));
        load(page, racing::wins, all -> all.stream().limit(6).forEach(win -> wins.getChildren().add(winRow(win))));
        return page;
    }

    private static void fillTotals(HBox box, Totals totals) {
        box.getChildren().setAll(figure("" + totals.horses(), "horses"), figure("" + totals.trainers(), "trainers"),
                figure("" + totals.races(), "races"), figure(money(totals.prizes()), "in prizes"));
    }

    private static VBox figure(String value, String label) {
        Label number = new Label(value);
        number.getStyleClass().add("figure");
        Label text = new Label(label);
        text.getStyleClass().add("muted");
        return new VBox(number, text);
    }

    private static void fillTrainerBars(VBox box, List<TrainerTotal> trainers) {
        double largest = trainers.stream().mapToDouble(trainer -> trainer.winnings().doubleValue()).max().orElse(0);
        for (TrainerTotal trainer : trainers) {
            Label name = new Label(trainer.name());
            name.getStyleClass().add("strong");
            Region space = new Region();
            HBox.setHgrow(space, Priority.ALWAYS);
            Label amount = new Label(money(trainer.winnings()) + ", " + trainer.wins() + (trainer.wins() == 1 ? " win" : " wins"));
            amount.getStyleClass().add("muted");
            Region bar = new Region();
            bar.getStyleClass().add("bar");
            double share = largest == 0 ? 0 : trainer.winnings().doubleValue() / largest;
            HBox track = new HBox(bar);
            track.getStyleClass().add("bar-track");
            bar.prefWidthProperty().bind(track.widthProperty().multiply(share));
            bar.setMinWidth(0);
            box.getChildren().add(new VBox(5, new HBox(name, space, amount), track));
        }
    }

    private static Node winRow(Win win) {
        Label horse = new Label(win.horse());
        horse.getStyleClass().add("strong");
        Label details = new Label(win.race() + ", " + DATE.format(win.date()));
        details.getStyleClass().add("muted");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox row = new HBox(new VBox(2, horse, details), space, new Label(money(win.prize())));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("list-row");
        return row;
    }

    Node horses() {
        TableView<Horse> table = table();
        add(table, "Horse", Horse::name, 1.4);
        add(table, "Age", Horse::age, 0.6);
        add(table, "Gender", horse -> "M".equals(horse.gender()) ? "Male" : "F".equals(horse.gender()) ? "Female" : "", 0.8);
        add(table, "Stable", Horse::stable, 1.1);
        add(table, "Owners", Horse::owners, 1.6);
        return searchable("Horses", "Search by horse, owner or stable", table, racing::horses,
                horse -> horse.name() + " " + horse.owners() + " " + horse.stable());
    }

    Node winners() {
        TableView<Win> table = table();
        add(table, "Date", Win::date, 1);
        add(table, "Race", Win::race, 1.3);
        add(table, "Track", Win::track, 1.1);
        add(table, "Horse", Win::horse, 1.1);
        add(table, "Trainer", Win::trainer, 1.1);
        add(table, "Prize (SAR)", Win::prize, 1);
        return searchable("Winners", "Search by race, track, horse or trainer", table, racing::wins,
                win -> win.race() + " " + win.track() + " " + win.horse() + " " + win.trainer());
    }

    Node trainers() {
        TableView<TrainerTotal> table = table();
        add(table, "Trainer", TrainerTotal::name, 1.4);
        add(table, "Stable", TrainerTotal::stable, 1.1);
        add(table, "Winnings (SAR)", TrainerTotal::winnings, 1);
        add(table, "Wins", TrainerTotal::wins, 0.7);
        add(table, "Starts", TrainerTotal::starts, 0.7);
        return searchable("Trainers", "Search by trainer or stable", table, racing::trainers,
                trainer -> trainer.name() + " " + trainer.stable());
    }

    Node tracks() {
        TableView<TrackTotal> table = table();
        add(table, "Track", TrackTotal::name, 1.6);
        add(table, "Races", TrackTotal::races, 0.8);
        add(table, "Entries", TrackTotal::entries, 0.8);
        add(table, "Different horses", TrackTotal::horses, 1);
        return searchable("Tracks", "Search by track", table, racing::tracks, TrackTotal::name);
    }

    // ---------- admin ----------

    Node addRace() {
        TextField id = new TextField();
        TextField name = new TextField();
        ComboBox<Option> track = choices();
        DatePicker date = new DatePicker();
        date.setMaxWidth(Double.MAX_VALUE);
        TextField time = new TextField();
        time.setPromptText("16:30");
        Form form = new Form("Add a race", "Add race");
        form.field("Race ID", id).field("Name", name).field("Track", track).field("Date", date).field("Start time", time);
        form.fill(track, racing::trackOptions);
        form.onSubmit(() -> {
            LocalDate day = date.getValue();
            LocalTime start = parseTime(time.getText());
            String raceId = id.getText().trim(), raceName = name.getText().trim();
            if (raceId.isEmpty() || raceName.isEmpty() || track.getValue() == null || day == null) {
                form.fail("Fill in every field.");
            } else if (start == null) {
                form.fail("Write the time as hours and minutes, such as 16:30.");
            } else {
                String trackId = track.getValue().id();
                form.save(() -> racing.addRace(raceId, raceName, trackId, day, start), () -> {
                    form.succeed(raceName + " was added for " + DATE.format(day) + ".");
                    id.clear();
                    name.clear();
                });
            }
        });
        return form.page();
    }

    Node moveHorse() {
        return moveForm("Move a horse", "Move horse", "Horse", racing::horseOptions, racing::moveHorse);
    }

    Node approveTrainer() {
        return moveForm("Approve a trainer", "Approve trainer", "Trainer", racing::trainerOptions, racing::approveTrainer);
    }

    private interface Move { void apply(String id, String stable) throws Exception; }

    private Node moveForm(String title, String action, String what, Callable<List<Option>> source, Move move) {
        ComboBox<Option> who = choices();
        ComboBox<Option> stable = choices();
        Form form = new Form(title, action);
        form.field(what, who).field("Stable", stable);
        form.fill(who, source);
        form.fill(stable, racing::stableOptions);
        form.onSubmit(() -> {
            if (who.getValue() == null || stable.getValue() == null) {
                form.fail("Choose both.");
                return;
            }
            Option chosen = who.getValue();
            String target = stable.getValue().id();
            form.save(() -> move.apply(chosen.id(), target), () -> {
                form.succeed(chosen.label().replaceAll(", now in .*", "") + " is now in " + target + ".");
                form.fill(who, source);
            });
        });
        return form.page();
    }

    Node deleteOwner() {
        ComboBox<Option> owner = choices();
        Label effect = new Label();
        effect.setWrapText(true);
        effect.getStyleClass().add("muted");
        Form form = new Form("Delete an owner", "Delete owner");
        form.field("Owner", owner).add(effect);
        form.fill(owner, racing::ownerOptions);
        owner.valueProperty().addListener((property, before, chosen) -> {
            effect.setText("");
            if (chosen == null) return;
            Background.run(() -> racing.horsesOnlyOwnedBy(chosen.id()), horses -> {
                if (owner.getValue() != chosen) return; // another owner was picked in the meantime
                effect.setText(horses.isEmpty() ? "No horses will be archived, because each one has another owner."
                        : "This also archives " + String.join(", ", horses) + " and removes their race results.");
            }, form::fail);
        });
        // The second click is the confirmation
        boolean[] armed = new boolean[1];
        owner.valueProperty().addListener((property, before, after) -> {
            armed[0] = false;
            form.setAction("Delete owner");
        });
        form.onSubmit(() -> {
            Option chosen = owner.getValue();
            if (chosen == null) {
                form.fail("Choose an owner.");
            } else if (!armed[0]) {
                armed[0] = true;
                form.setAction("Yes, delete " + chosen.label());
            } else {
                form.save(() -> racing.deleteOwner(chosen.id()), () -> {
                    form.succeed(chosen.label() + " was deleted.");
                    form.fill(owner, racing::ownerOptions);
                });
            }
        });
        return form.page();
    }

    Node archive() {
        TableView<ArchivedHorse> table = table();
        table.setPlaceholder(new Label("No horses have been archived yet."));
        add(table, "Horse", ArchivedHorse::name, 1.4);
        add(table, "Age", ArchivedHorse::age, 0.6);
        add(table, "Last stable", ArchivedHorse::stable, 1.1);
        add(table, "Archived", ArchivedHorse::deletedAt, 1.3);
        return searchable("Archived horses", "Search by horse or stable", table, racing::archive,
                horse -> horse.name() + " " + horse.stable());
    }

    // ---------- building blocks ----------

    private static VBox page(String title, Node... content) {
        Label heading = new Label(title);
        heading.getStyleClass().add("heading");
        VBox page = new VBox(24, heading);
        page.getChildren().addAll(content);
        page.getStyleClass().add("page");
        return page;
    }

    private static VBox titled(String title, Node content) {
        Label label = new Label(title);
        label.getStyleClass().add("section");
        return new VBox(16, label, content);
    }

    private static <T> void load(VBox page, Callable<T> work, Consumer<T> onSuccess) {
        Background.run(work, onSuccess, error -> {
            Label message = new Label(error);
            message.getStyleClass().add("error");
            message.setWrapText(true);
            page.getChildren().add(1, message);
        });
    }

    private <T> Node searchable(String title, String prompt, TableView<T> table, Callable<List<T>> source,
                                Function<T, String> searchText) {
        TextField search = new TextField();
        search.setPromptText(prompt);
        search.setPrefWidth(340);
        Label count = new Label();
        count.getStyleClass().add("muted");
        HBox tools = new HBox(16, search, count);
        tools.setAlignment(Pos.CENTER_LEFT);
        VBox page = page(title, tools, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        load(page, source, rows -> {
            FilteredList<T> filtered = new FilteredList<>(FXCollections.observableArrayList(rows));
            SortedList<T> sorted = new SortedList<>(filtered);
            sorted.comparatorProperty().bind(table.comparatorProperty());
            table.setItems(sorted);
            Runnable filter = () -> {
                String text = search.getText().trim().toLowerCase(Locale.ROOT);
                filtered.setPredicate(row -> searchText.apply(row).toLowerCase(Locale.ROOT).contains(text));
                count.setText(filtered.size() + " of " + rows.size());
            };
            search.textProperty().addListener((property, before, after) -> filter.run());
            filter.run();
        });
        return page;
    }

    private static <T> TableView<T> table() {
        TableView<T> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Nothing matches."));
        table.setFixedCellSize(44);
        return table;
    }

    /** Numbers and dates keep their own type, so sorting a column puts 9 before 10. */
    private static <T, V> void add(TableView<T> table, String title, Function<T, V> value, double weight) {
        TableColumn<T, V> column = new TableColumn<>(title);
        column.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(value.apply(row.getValue())));
        column.setCellFactory(view -> new TableCell<>() {
            @Override
            protected void updateItem(V item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else if (item instanceof BigDecimal amount) setText(String.format(Locale.ENGLISH, "%,.0f", amount));
                else if (item instanceof LocalDate date) setText(DATE.format(date));
                else setText(item.toString());
            }
        });
        column.setPrefWidth(weight * 140);
        table.getColumns().add(column);
    }

    private static ComboBox<Option> choices() {
        ComboBox<Option> box = new ComboBox<>();
        box.setPromptText("Choose");
        box.setMaxWidth(Double.MAX_VALUE);
        // Without this, the prompt does not come back after the choice is cleared
        box.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Option item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? box.getPromptText() : item.label());
            }
        });
        return box;
    }

    private static LocalTime parseTime(String text) {
        try {
            return LocalTime.parse(text.trim(), DateTimeFormatter.ofPattern("H:mm"));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    static String money(BigDecimal amount) { return amount == null ? "" : String.format(Locale.ENGLISH, "%,.0f SAR", amount); }

    private interface Change { void apply() throws Exception; }

    /** A titled column of fields with one button and one line for the result. */
    private static final class Form {
        private final VBox fields = new VBox(18);
        private final Button submit;
        private final Label result = new Label();
        private final VBox page;

        Form(String title, String action) {
            submit = new Button(action);
            submit.getStyleClass().add("primary");
            submit.setDefaultButton(true);
            result.setWrapText(true);
            fields.setMaxWidth(420);
            page = Screens.page(title, fields, submit, result);
        }

        Form field(String name, Node input) {
            Label label = new Label(name);
            label.getStyleClass().add("strong");
            label.setLabelFor(input);
            fields.getChildren().add(new VBox(6, label, input));
            return this;
        }

        Form add(Node node) {
            fields.getChildren().add(node);
            return this;
        }

        void fill(ComboBox<Option> box, Callable<List<Option>> source) {
            Background.run(source, options -> {
                box.setValue(null);
                box.getItems().setAll(options);
            }, this::fail);
        }

        void onSubmit(Runnable action) {
            submit.setOnAction(event -> {
                result.setText("");
                action.run();
            });
        }

        void save(Change change, Runnable onSaved) {
            submit.setDisable(true);
            Background.run(() -> {
                change.apply();
                return true;
            }, saved -> {
                submit.setDisable(false);
                onSaved.run();
            }, error -> {
                submit.setDisable(false);
                fail(error);
            });
        }

        void setAction(String text) { submit.setText(text); }
        void succeed(String text) { show(text, "success"); }
        void fail(String text) { show(text, "error"); }

        private void show(String text, String style) {
            result.getStyleClass().removeAll("success", "error");
            result.getStyleClass().add(style);
            result.setText(text);
        }

        Node page() { return page; }
    }
}
