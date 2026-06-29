package com.example.testingwithfx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Stack;


public class SuperAdminMainPageController {


    superAdmin SuperAdmin = new superAdmin();

    @FXML
    private Button logOut;

    @FXML
    private Button hireAdmin;
    @FXML
    private Button changePassword;

    private GridPane gridPane = new GridPane();
    @FXML
    private ScrollPane scrollPane;

    @FXML
    public void initialize() {
        populateGridPane();
        gridPane.setHgap(100); // Horizontal spacing between columns
        gridPane.setVgap(30); // Vertical spacing between rows
        scrollPane.setContent(gridPane);
        hireAdmin();

    }


    public void setLogOut(){
        logOut.setOnAction(e -> {
            try {
                Parent root = FXMLLoader.load(getClass().getResource("StartPage.fxml"));
                Stage stage = (Stage) logOut.getScene().getWindow();
                stage.setScene(new Scene(root));
            } catch (IOException ex) {
                throw new RuntimeException("Failed to load StartPage.fxml", ex);
            }
        });
    }

//    @FXML
//    public void hireAdmin() {
//        hireAdmin.setOnAction(e -> {
//            Stage modalStage = new Stage();
//            modalStage.setTitle("Add Admin");
//            VBox root = new VBox(10);
//            root.setPadding(new Insets(10));
//            Label nameLabel = new Label("Name:");
//            TextField nameField = new TextField();
//
//            Label emailLabel = new Label("Email:");
//            TextField emailField = new TextField();
//
//            Label idLabel = new Label("User ID:");
//            TextField idField = new TextField();
//
//            Label passwordLabel = new Label("Password:");
//            PasswordField passwordField = new PasswordField();
//
//            Label addressLabel = new Label("Address:");
//            TextField addressField = new TextField();
//
//            Label townLabel = new Label("Town:");
//            TextField townField = new TextField();
//
//            Label cityLabel = new Label("City:");
//            TextField cityField = new TextField();
//
//            Button saveButton = new Button("Save");
//            Button cancelButton = new Button("Cancel");
//
//            // Add components to the layout
//            root.getChildren().addAll(
//                    nameLabel, nameField,
//                    emailLabel, emailField,
//                    idLabel, idField,
//                    passwordLabel, passwordField,
//                    addressLabel, addressField,
//                    townLabel, townField,
//                    cityLabel, cityField,
//                    saveButton, cancelButton
//            );
//
//            // Handle Save button click
//            saveButton.setOnAction(event -> {
//                if (validateInputs(nameField, emailField, idField, passwordField, addressField, townField, cityField)) {
//                    String username = idField.getText();
//                    if (checkFileExists(idField.getText())) {
//                        showAlert(Alert.AlertType.ERROR, "File Already Exists", "A user with this username already exists.");
//                    } else {
//                        SuperAdmin.signUp(
//                                nameField.getText(),
//                                emailField.getText(),
//                                username,
//                                passwordField.getText(),
//                                addressField.getText(),
//                                townField.getText(),
//                                cityField.getText()
//                        );
//                        showAlert(Alert.AlertType.INFORMATION, "Success", "Admin added successfully!");
//                        modalStage.close();
//                    }
//                }
//            });
//
//            cancelButton.setOnAction(event -> modalStage.close());
//
//            Scene scene = new Scene(root, 400, 500);
//            modalStage.setScene(scene);
//            modalStage.initOwner(hireAdmin.getScene().getWindow());
//            modalStage.initModality(Modality.WINDOW_MODAL);
//            modalStage.showAndWait();
//        });
//    }
    @FXML
    public void hireAdmin() {

        hireAdmin.setOnAction(e -> {

            Stage modalStage = new Stage();
            modalStage.setTitle("Add Admin");

            BorderPane mainRoot = new BorderPane();
            StackPane wrapper = new StackPane();

            GridPane form = new GridPane();
            form.setHgap(10);
            form.setVgap(10);
            form.setPadding(new Insets(20));

            ColumnConstraints col1 = new ColumnConstraints();
            col1.setPercentWidth(30);

            ColumnConstraints col2 = new ColumnConstraints();
            col2.setPercentWidth(70);
            col2.setHgrow(Priority.ALWAYS);

            form.getColumnConstraints().addAll(col1, col2);

            TextField nameField = new TextField();
            TextField emailField = new TextField();
            TextField idField = new TextField();
            PasswordField passwordField = new PasswordField();
            TextField addressField = new TextField();
            TextField townField = new TextField();
            TextField cityField = new TextField();

            nameField.setMaxWidth(Double.MAX_VALUE);
            emailField.setMaxWidth(Double.MAX_VALUE);
            idField.setMaxWidth(Double.MAX_VALUE);
            passwordField.setMaxWidth(Double.MAX_VALUE);
            addressField.setMaxWidth(Double.MAX_VALUE);
            townField.setMaxWidth(Double.MAX_VALUE);
            cityField.setMaxWidth(Double.MAX_VALUE);

            // ---------- IMAGE SECTION ----------

            ImageView imageView = new ImageView();

            File defaultImageFile = new File("admins/images/default.png");

            imageView.setImage(
                    new Image(defaultImageFile.toURI().toString())
            );

            imageView.setFitWidth(140);
            imageView.setFitHeight(140);
            imageView.setPreserveRatio(true);

            Button chooseImage = new Button("Choose Image");

            final File[] selectedImage = {null};

            chooseImage.setOnAction(ev -> {

                FileChooser chooser = new FileChooser();

                chooser.getExtensionFilters().addAll(
                        new FileChooser.ExtensionFilter(
                                "Images",
                                "*.png",
                                "*.jpg",
                                "*.jpeg"
                        )
                );

                File file = chooser.showOpenDialog(modalStage);

                if (file != null) {

                    selectedImage[0] = file;

                    imageView.setImage(
                            new Image(file.toURI().toString())
                    );
                }
            });

            VBox imageBox = new VBox(
                    10,
                    imageView,
                    chooseImage
            );

            imageBox.setAlignment(Pos.CENTER);

            // ---------- FORM ----------

            form.add(new Label("Name:"),0,0);
            form.add(nameField,1,0);

            form.add(new Label("Email:"),0,1);
            form.add(emailField,1,1);

            form.add(new Label("User ID:"),0,2);
            form.add(idField,1,2);

            form.add(new Label("Password:"),0,3);
            form.add(passwordField,1,3);

            form.add(new Label("Address:"),0,4);
            form.add(addressField,1,4);

            form.add(new Label("Town:"),0,5);
            form.add(townField,1,5);

            form.add(new Label("City:"),0,6);
            form.add(cityField,1,6);

            VBox centerContent = new VBox(
                    20,
                    imageBox,
                    form
            );

            Button saveButton = new Button("Save");
            Button cancelButton = new Button("Cancel");

            HBox buttonBox = new HBox(
                    10,
                    saveButton,
                    cancelButton
            );

            buttonBox.setAlignment(Pos.CENTER_RIGHT);

            VBox content = new VBox(
                    20,
                    centerContent,
                    buttonBox
            );

            VBox.setVgrow(centerContent, Priority.ALWAYS);

            wrapper.getChildren().add(content);

            mainRoot.setCenter(wrapper);

            // ---------- SAVE ----------

            saveButton.setOnAction(event -> {

                if (!validateInputs(
                        nameField,
                        emailField,
                        idField,
                        passwordField,
                        addressField,
                        townField,
                        cityField
                )) {
                    return;
                }

                String username = idField.getText();

                if (checkFileExists(username)) {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Exists",
                            "Username already exists"
                    );

                    return;
                }

                String relativeImagePath =
                        "admins/images/default.png";

                try {

                    if (selectedImage[0] != null) {

                        File folder =
                                new File("admins/images");

                        folder.mkdirs();

                        String extension =
                                selectedImage[0]
                                        .getName()
                                        .substring(
                                                selectedImage[0]
                                                        .getName()
                                                        .lastIndexOf(".")
                                        );

                        Path destination =
                                Paths.get(
                                        "admins/images/"
                                                + username
                                                + extension
                                );

                        Files.copy(
                                selectedImage[0].toPath(),
                                destination,
                                StandardCopyOption.REPLACE_EXISTING
                        );

                        relativeImagePath =
                                destination.toString()
                                        .replace("\\","/");
                    }

                } catch (IOException ex) {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Image Error",
                            ex.getMessage()
                    );

                    return;
                }

                SuperAdmin.signUp(
                        nameField.getText(),
                        emailField.getText(),
                        username,
                        passwordField.getText(),
                        addressField.getText(),
                        townField.getText(),
                        cityField.getText(),
                        relativeImagePath
                );

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Admin Added Successfully"
                );

                modalStage.close();
            });

            cancelButton.setOnAction(
                    event -> modalStage.close()
            );

            Scene scene =
                    new Scene(
                            mainRoot,
                            650,
                            700
                    );

            modalStage.setScene(scene);

            modalStage.setMinWidth(500);
            modalStage.setMinHeight(600);

            modalStage.initOwner(
                    hireAdmin.getScene().getWindow()
            );

            modalStage.initModality(
                    Modality.WINDOW_MODAL
            );

            modalStage.showAndWait();
        });
    }
    @FXML
    public void fireAdmin(int index) {
            // Create a new Stage for the modal
            Stage modalStage = new Stage();
            modalStage.setTitle("Fire Admin");

            // Define modal elements
            TextField usernameField = new TextField();
            usernameField.setText(SuperAdmin.getAdminsList().get(index).getUserID());
            usernameField.setEditable(false);

            Button deleteButton = new Button("Confirm Fire");
            Button cancelButton = new Button("Cancel");

            // Layout for modal (use VBox, HBox, or other as needed)
            VBox layout = new VBox(10);
            layout.getChildren().addAll(
                    new Label("Warning The action cannot be undone \n Click Confirm to delete the user with id given below"),
                    usernameField,
                    deleteButton,
                    cancelButton
            );
            layout.setPadding(new Insets(20));

            // Scene for modal
            Scene modalScene = new Scene(layout);
            modalStage.setScene(modalScene);
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.show();

            // Define button actions
            deleteButton.setOnAction(event -> {
                String username = usernameField.getText().trim();

                if (username.isEmpty()) {
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Username cannot be empty!");
                    return;
                }

                File file = new File("admins/" + username + ".txt");
                if (file.exists()) {
                    boolean success = SuperAdmin.fireAdmin(username);
                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Admin fired successfully!");
                        populateGridPane();
                        scrollPane.setContent(gridPane);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to fire Admin!");
                    }
                } else {
                    showAlert(Alert.AlertType.ERROR, "Not Found", "No Admin with this username exists.");
                }

                modalStage.close();
            });

            cancelButton.setOnAction(event -> modalStage.close());


    }

    public void updateAdminRank(int index) {
            Stage modal = new Stage();
            modal.setTitle("Update Admin Rank");

            VBox layout = new VBox(10);
            layout.setPadding(new Insets(10));
            layout.setAlignment(Pos.CENTER);

            TextField usernameInput = new TextField();
            usernameInput.setText(SuperAdmin.getAdminsList().get(index).getUserID());
            usernameInput.setEditable(false);
            usernameInput.setPrefWidth(250);

            // Create and populate ComboBox with enum names
            ComboBox<String> rankComboBox = new ComboBox<>();
            for (AdminRank rank : AdminRank.values()) {
                rankComboBox.getItems().add(rank.name());  // Use the name of the enum constant
            }
            rankComboBox.setPromptText("Select a rank");

            // Buttons
            Button saveButton = new Button("Update Rank");
            Button cancelButton = new Button("Cancel");

            // Horizontal box for buttons
            HBox buttonBox = new HBox(10, saveButton, cancelButton);
            buttonBox.setAlignment(Pos.CENTER);

            // Add elements to layout
            layout.getChildren().addAll(
                    new Label("Update Admin Rank"),
                    usernameInput,
                    rankComboBox,
                    buttonBox
            );

            // Set scene and display modal
            Scene modalScene = new Scene(layout, 300, 200);
            modal.setScene(modalScene);
            modal.show();

            // Event handling for 'Save' button
            saveButton.setOnAction(event -> {
                String username = usernameInput.getText();
                String selectedRankString = rankComboBox.getValue();

                if (selectedRankString != null && !username.isEmpty()) {
                    try {
                        AdminRank selectedRank = AdminRank.valueOf(selectedRankString);

                        // Process selected rank if it is valid
                        File file = new File("admins/" + username + ".txt");
                        if (file.exists()) {
                            boolean success=SuperAdmin.updateAdminRank(username, selectedRank);
                            modal.close();
                            if(success) {
                                showAlert(Alert.AlertType.INFORMATION, "Update Success", "Rank updated successfully!");
                            }
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Error", "Admin with this username does not exist!");
                        }
                    } catch (IllegalArgumentException ex) {
                        showAlert(Alert.AlertType.ERROR, "Invalid Rank", "Selected rank is invalid.");
                    }
                } else {
                    showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill all fields.");
                }
            });

            // Close modal on 'Cancel'
            cancelButton.setOnAction(event -> modal.close());

    }


    // Method to show alerts
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(gmail|yahoo)\\.com$";
        return email.matches(emailRegex);
    }

    public boolean checkFileExists(String username) {
        String filePath = "admins/" + username + ".txt";

        File file = new File(filePath);
        return file.exists();
    }

    private boolean validateInputs(TextField name, TextField email, TextField id, TextField password, TextField address, TextField town, TextField city) {
        if (name.getText().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Name cannot be empty.");
            return false;
        }

        if (email.getText().isEmpty() || !isValidEmail(email.getText())) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Invalid email format.");
            return false;
        }

        if (id.getText().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "User ID cannot be empty.");
            return false;
        }

        if (password.getText().isEmpty() || password.getText().length() < 6) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Password must be at least 6 characters.");
            return false;
        }

        if (address.getText().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Address cannot be empty.");
            return false;
        }

        if (town.getText().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Town cannot be empty.");
            return false;
        }

        if (city.getText().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "City cannot be empty.");
            return false;
        }

        return true;
    }
    public void setChangePassword() {
        changePassword.setOnAction(e -> {
            try {
                superAdmin admin = new superAdmin();
                String username = "Azzam1618";


                if (!admin.checkIfPrivateQuestionExists(username)) {
                    showAlert(Alert.AlertType.INFORMATION, "Security", "For security set private question & its answer first. But Be Careful you will not be able to change it later.");

                    Stage setPrivateQuestionWindow = new Stage();
                    setPrivateQuestionWindow.setTitle("Set Private Question");
                    setPrivateQuestionWindow.initModality(Modality.APPLICATION_MODAL);

                    // Set Private Question Window  layout
                    VBox setPrivateQuestionWindowLayout = new VBox(10);
                    setPrivateQuestionWindowLayout.setPadding(new Insets(10));

                    Label titleLabel = new Label("Enter your private Qustion and its Answer");
                    titleLabel.setFont(Font.font("Times New Roman Bold", 14));

                    TextField questionField = new TextField();
                    questionField.setPromptText("Question");
                    TextField answerField = new TextField();
                    answerField.setPromptText("Answer");

                    Button save = new Button("Save");
                    save.setOnAction(q -> {
                        if (questionField.getText().isEmpty() || answerField.getText().isEmpty()) {
                            showAlert(Alert.AlertType.ERROR, "Error", "All Fields must be filled");
                        } else {
                            showAlert(Alert.AlertType.CONFIRMATION, "Setting Private Question", "You will not be able to change it later! Do you want to proceed?");
                            boolean success = admin.savePrivateQusetion(username, questionField.getText(), answerField.getText());
                            if (success) {
                                showAlert(Alert.AlertType.INFORMATION, "Setting Private Question", "Your Question and Answer has been saved suucessfully");
                                setPrivateQuestionWindow.close();
                            } else
                                showAlert(Alert.AlertType.ERROR, "Setting Private Question", "Save Failed");
                        }
                    });

                    setPrivateQuestionWindowLayout.getChildren().addAll(titleLabel, questionField, answerField, save);
                    Scene privateQuestionWindowScene = new Scene(setPrivateQuestionWindowLayout, 300, 200);
                    setPrivateQuestionWindow.setScene(privateQuestionWindowScene);
                    setPrivateQuestionWindow.showAndWait();
                }

                //Change Password
                Stage primaryStage = new Stage();
                // Create a Pane and VBox for layout
                VBox vbox = new VBox(10); // 10px spacing between elements
                vbox.setPrefSize(400, 250);
                vbox.setAlignment(Pos.CENTER);

                // Label: Update Password
                Label titleLabel = new Label("Update Password");
                titleLabel.setFont(Font.font("Times New Roman", 22));
                //Getting private Question
                String line;
                ArrayList<String> userData = new ArrayList<>();
                File file = new File("superadmin/" + username + ".txt");
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    while ((line = reader.readLine()) != null) {
                        userData.add(line);
                    }
                    reader.close();
                } catch (IOException ioException) {
                    ioException.getMessage();
                }
                // Label: Private Question
                Label privateQestionLabel = new Label(userData.get(2));
                privateQestionLabel.setFont(Font.font("System", 12));

                // Label: Enter new Password
                Label passwordLabel = new Label("Enter new Password:");
                passwordLabel.setFont(Font.font("System", 12));

                // TextField: Private Answer
                TextField privateAnswerField = new TextField();
                privateAnswerField.setPromptText("Answer");

                // TextField: New Password
                TextField newpasswordField = new TextField();
                newpasswordField.setPromptText("New Password");

                // Button: Update
                Button updateButton = new Button("Update");
                updateButton.setOnAction(event -> {
                    if (privateAnswerField.getText().isEmpty() || newpasswordField.getText().isEmpty()) {
                        showAlert(Alert.AlertType.ERROR, "Error", "All Fields must be Filled Correctly");
                    } else if (newpasswordField.getText().length() < 6) {
                        showAlert(Alert.AlertType.ERROR, "Error", "Password must be at least 6 characters");
                    } else {
                        boolean success = admin.updatePassword(username,privateAnswerField.getText(), newpasswordField.getText());
                        if (success) {
                            showAlert(Alert.AlertType.INFORMATION, "Password Updated", "Password Updated Successfully");
                        }
                    }
                });

                // Button: Cancel
                Button cancelButton = new Button("Cancel");
                cancelButton.setOnAction(event -> primaryStage.close());

                // Add all components to VBox
                vbox.getChildren().addAll(titleLabel, privateQestionLabel, privateAnswerField, passwordLabel, newpasswordField, updateButton, cancelButton);

                // Setting the Scene and Stage
                Scene scene = new Scene(vbox);
                primaryStage.setScene(scene);
                primaryStage.setTitle("Super Admin Change Password");
                primaryStage.initModality(Modality.APPLICATION_MODAL);
                primaryStage.show();

                }catch (Exception exception) {
                exception.printStackTrace();
            }
        });
    }

    private Label createBoldLabel(String text) {
    Label label = new Label(text);
    label.setFont(Font.font("System Bold", 18));
    return label;
    }

    public void populateGridPane() {
        gridPane.getChildren().clear();
        SuperAdmin.LoadAllAdminsFromFiles();


        gridPane.add(createBoldLabel("Name"), 0, 0);
        gridPane.add(createBoldLabel("Username"), 1, 0);
        gridPane.add(createBoldLabel("Email"), 2, 0);
        gridPane.add(createBoldLabel("Address"), 3, 0);
        gridPane.add(createBoldLabel("Rank"), 4, 0);
        gridPane.add(createBoldLabel("Salary"), 5, 0);
        gridPane.add(createBoldLabel("Update"), 6, 0);
        gridPane.add(createBoldLabel("Fire"), 7, 0);


        for (int i = 0; i < SuperAdmin.getAdminsList().size(); i++) {
            // Fetch admin details
            String imagePath = SuperAdmin.getAdminsList().get(i).getImagePath();
            String Name = SuperAdmin.getAdminsList().get(i).getName();
            String username = SuperAdmin.getAdminsList().get(i).getUserID();
            String email = SuperAdmin.getAdminsList().get(i).getEmail();
            String Address = SuperAdmin.getAdminsList().get(i).getAddress().getAddress() + ", "+SuperAdmin.getAdminsList().get(i).getAddress().getTown() +", "+ SuperAdmin.getAdminsList().get(i).getAddress().getCity() ;
            String Rank = SuperAdmin.getAdminsList().get(i).getAdminRank().name();
            Double Salary = SuperAdmin.getAdminsList().get(i).getAdminRank().getAdminSalary();

            Button updateRankButton = new Button("Update");
            Button fireButton =new Button("Fire");

            // Attach actions to buttons
            int finalI = i;
            updateRankButton.setOnAction(event -> updateAdminRank(finalI));
            fireButton.setOnAction(event -> fireAdmin(finalI));
            updateRankButton.setPadding(new Insets(8,16,8,16));
            fireButton.setPadding(new Insets(8,16,8,16));

            // Add UI elements to the grid
            if(imagePath==null){
                imagePath ="admins/images/defailt.png";
            }
            Image img = new Image(
                    new File(imagePath).toURI().toString()
            );
            ImageView imageview= new ImageView(img);
            imageview.setFitWidth(100);
            imageview.setPreserveRatio(true);

            int row = finalI+1;
            gridPane.add(imageview,0,row);
            gridPane.add(new Text(Name), 1, row);
            gridPane.add(new Text(username), 2, row);
            gridPane.add(new Text(email), 3, row);
            gridPane.add(new Text(Address), 4, row);
            gridPane.add(new Text(Rank), 5, row);
            gridPane.add(new Text(Salary.toString()), 6, row);
            gridPane.add(updateRankButton, 7, row);
            gridPane.add(fireButton, 8, row);


        }
    }



}

