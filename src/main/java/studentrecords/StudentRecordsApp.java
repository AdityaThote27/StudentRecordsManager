package studentrecords;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.FileChooser;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class StudentRecordsApp extends Application {

    private final List<Student> studentList = new ArrayList<>();

    @Override
    public void start(Stage primaryStage) {
        showLoginScreen(primaryStage);
    }

    private void showLoginScreen(Stage stage) {
        Label userLabel = new Label("Username:");
        TextField userField = new TextField();

        Label passLabel = new Label("Password:");
        PasswordField passField = new PasswordField();

        Button loginBtn = new Button("Login");
        Label status = new Label();

        loginBtn.setOnAction(e -> {
            String user = userField.getText();
            String pass = passField.getText();
            if ("admin".equals(user) && "admin123".equals(pass)) {
                showMainScreen(stage);
            } else {
                status.setText("Invalid credentials.");
            }
        });

        VBox layout = new VBox(10, userLabel, userField, passLabel, passField, loginBtn, status);
        layout.setStyle("-fx-padding: 20px; -fx-alignment: center;");
        stage.setScene(new Scene(layout, 300, 250));
        stage.setTitle("Login");
        stage.show();
    }

    private void showMainScreen(Stage primaryStage) {
        Label label = new Label("Student Records Manager");

        Button viewBtn = new Button("View Records");
        Button addBtn = new Button("Add Record");

        viewBtn.setOnAction(e -> openViewRecordsWindow());
        addBtn.setOnAction(e -> openAddRecordWindow());

        VBox layout = new VBox(10, label, viewBtn, addBtn);
        layout.setStyle("-fx-padding: 20px; -fx-alignment: center;");
        Scene scene = new Scene(layout, 400, 200);
        primaryStage.setScene(scene);
    }

    private void openAddRecordWindow() {
        Stage addStage = new Stage();
        addStage.setTitle("Add New Student");

        TextField nameField = new TextField();
        nameField.setPromptText("Name");

        TextField rollField = new TextField();
        rollField.setPromptText("Roll Number");

        TextField deptField = new TextField();
        deptField.setPromptText("Department");

        Button submitBtn = new Button("Submit");
        submitBtn.setOnAction(e -> {
            String name = nameField.getText();
            String roll = rollField.getText();
            String dept = deptField.getText();

            if (name.isEmpty() || roll.isEmpty() || dept.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Please fill all fields.").showAndWait();
                return;
            }

            studentList.add(new Student(name, roll, dept));
            new Alert(Alert.AlertType.INFORMATION, "Record added!").showAndWait();
            addStage.close();
        });

        VBox formLayout = new VBox(10, nameField, rollField, deptField, submitBtn);
        formLayout.setStyle("-fx-padding: 20px; -fx-alignment: center;");
        addStage.setScene(new Scene(formLayout, 300, 250));
        addStage.show();
    }

    private void openViewRecordsWindow() {
        Stage viewStage = new Stage();
        viewStage.setTitle("Student Records");

        ListView<String> listView = new ListView<>();
        updateListView(listView, studentList);

        TextField searchField = new TextField();
        searchField.setPromptText("Search by Name or Department");

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            List<Student> filtered = studentList.stream()
                    .filter(s -> s.name.toLowerCase().contains(newVal.toLowerCase()) ||
                                 s.department.toLowerCase().contains(newVal.toLowerCase()))
                    .collect(Collectors.toList());
            updateListView(listView, filtered);
        });

        Button sortBtn = new Button("Sort by Name");
        sortBtn.setOnAction(e -> {
            studentList.sort(Comparator.comparing(s -> s.name));
            updateListView(listView, studentList);
        });

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setOnAction(e -> {
            int idx = listView.getSelectionModel().getSelectedIndex();
            if (idx != -1) {
                studentList.remove(idx);
                updateListView(listView, studentList);
            }
        });

        Button exportBtn = new Button("Export to CSV");
        exportBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setInitialFileName("students.csv");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            var file = fileChooser.showSaveDialog(viewStage);
            if (file != null) {
                try (FileWriter writer = new FileWriter(file)) {
                    writer.write("Name,Roll,Department\n");
                    for (Student s : studentList) {
                        writer.write(s.name + "," + s.roll + "," + s.department + "\n");
                    }
                    new Alert(Alert.AlertType.INFORMATION, "Exported Successfully!").showAndWait();
                } catch (IOException ex) {
                    new Alert(Alert.AlertType.ERROR, "Error exporting file!").showAndWait();
                }
            }
        });

        VBox layout = new VBox(10,
                new Label("Student Records:"),
                searchField,
                listView,
                new HBox(10, sortBtn, deleteBtn, exportBtn));
        layout.setStyle("-fx-padding: 20px; -fx-alignment: center;");

        viewStage.setScene(new Scene(layout, 500, 400));
        viewStage.show();
    }

    private void updateListView(ListView<String> listView, List<Student> students) {
        listView.getItems().clear();
        for (Student student : students) {
            listView.getItems().add(student.toString());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

    static class Student {
        String name, roll, department;

        public Student(String name, String roll, String department) {
            this.name = name;
            this.roll = roll;
            this.department = department;
        }

        @Override
        public String toString() {
            return name + " | " + roll + " | " + department;
        }
    }
}
