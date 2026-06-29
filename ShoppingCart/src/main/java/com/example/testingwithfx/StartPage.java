package com.example.testingwithfx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class StartPage {

   @FXML
   private TextField usernameField;
   @FXML
   private TextField passwordField;
   @FXML
   private Button signInButton;
   @FXML
   private Label usernameErrorLabel;
   @FXML
   private Label passwordErrorLabel;
   @FXML
   private Label personErrorLabel;
   @FXML
   private ComboBox<Person> personComboBox;
   @FXML
   private Label customerSignupLabel;
   private String username;

   public String getUsername() {
      return username;
   }

   public void setUsername(String username) {
      this.username = username;
   }

   User user;
   @FXML
   void initialize(){
      personComboBox.setItems(FXCollections.observableArrayList(Person.values()));
   }
   public void SignIn(){
      signInButton.setOnAction(e->{
         usernameErrorLabel.setText("");
         passwordErrorLabel.setText("");
         personErrorLabel.setText("");
         if(usernameField.getText().isEmpty()){
            usernameErrorLabel.setText("Please Enter Username!");
         } else if (passwordField.getText().isEmpty()) {
            passwordErrorLabel.setText("Please Enter Password!");
         } else if(personComboBox.getSelectionModel().isEmpty()){
            personErrorLabel.setText("Please Select Who you are!");
         }else if(personComboBox.getSelectionModel().getSelectedItem().equals(Person.SUPER_ADMIN)){
            user=new superAdmin();
            boolean success=user.signIn(usernameField.getText(),passwordField.getText());
            if(success){
               setUsername(usernameField.getText());
                try {
                   FXMLLoader loader = new FXMLLoader(getClass().getResource("SuperAdminMainPage.fxml"));
                   Parent root = loader.load();
                   Stage stage = (Stage) signInButton.getScene().getWindow();
                   stage.setScene(new Scene(root));
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }

            }else {
               personErrorLabel.setText("Sign In Failed. Make sure your inputs are correct!");
            }
         } else if (personComboBox.getSelectionModel().getSelectedItem().equals(Person.ADMIN)) {
            user=new Admin();
            boolean success=user.signIn(usernameField.getText(),passwordField.getText());
            if(success){
               setUsername(usernameField.getText());
               try {
                  FXMLLoader loader = new FXMLLoader(getClass().getResource("AdminMainPage.fxml"));
                  Parent root = loader.load();
                  AdminMainPage controller = loader.getController();
                  controller.setStartPage(this);
                  Stage stage = (Stage) signInButton.getScene().getWindow();
                  stage.setScene(new Scene(root));
               } catch (IOException ex) {
                  throw new RuntimeException(ex);
               }

            }else {
               personErrorLabel.setText("Sign In Failed. Make sure your inputs are correct!");
            }
         }else if (personComboBox.getSelectionModel().getSelectedItem().equals(Person.CUSTOMER)) {
            user=new Customer();
            boolean success=user.signIn(usernameField.getText(),passwordField.getText());
            if(success){
               setUsername(usernameField.getText());
               try {
                  FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerMainPage.fxml"));
                  Parent root = loader.load();
                  CustomerMainPage controller = loader.getController();
                   controller.setStartPage(this);
                  Stage stage = (Stage) signInButton.getScene().getWindow();
                  stage.setScene(new Scene(root));
               } catch (IOException ex) {
                  throw new RuntimeException(ex);
               }

            }else {
               personErrorLabel.setText("Sign In Failed. Make sure your inputs are correct!");
            }
         }
      });

   }
   public void goToCustomerSignupPage(){
      customerSignupLabel.setOnMouseClicked(e->{
      try {
         FXMLLoader loader = new FXMLLoader(getClass().getResource("SignUpPage.fxml"));
         Parent root = loader.load();
         Stage stage = (Stage) signInButton.getScene().getWindow();
         stage.setScene(new Scene(root));
      } catch (IOException ex) {
         throw new RuntimeException(ex);
      }
      });
   }


//   Customer customer = new Customer();
//
//    public void goToSignUp() {
//        signUp.setOnAction(e -> {
//            try {
//                Parent root = FXMLLoader.load(getClass().getResource("SignUpPage.fxml"));
//                Stage stage = (Stage) signUp.getScene().getWindow();
//                stage.setScene(new Scene(root));
//            } catch (IOException ex) {
//                throw new RuntimeException("Failed to load SignUpPage.fxml", ex);
//            }
//        });
//    }
//
//    public void goToSuperAdminSignIn() {
//        superAdminSignIn.setOnAction(e -> {
//            try {
//                Parent root = FXMLLoader.load(getClass().getResource("SuperAdminSignInPage.fxml"));
//                Stage stage = (Stage) superAdminSignIn.getScene().getWindow();
//                stage.setScene(new Scene(root));
//            } catch (IOException ex) {
//                throw new RuntimeException("Failed to load InventoryManagerSignInPage.fxml", ex);
//            }
//        });
//    }
//
//
//    public void goToAdminSignIn() {
//        adminSignIn.setOnAction(e -> {
//            try {
//                Parent root = FXMLLoader.load(getClass().getResource("AdminSignIn.fxml"));
//                Stage stage = (Stage) adminSignIn.getScene().getWindow();
//                stage.setScene(new Scene(root));
//            } catch (IOException ex) {
//                throw new RuntimeException("Failed to load AdminSignInPage.fxml", ex);
//            }
//        });
//    }
//
//    public void goToCustomerSignIn() {
//        customerSignIn.setOnAction(e -> {
//            try {
//                Parent root = FXMLLoader.load(getClass().getResource("CustomerSignIn.fxml"));
//                Stage stage = (Stage) customerSignIn.getScene().getWindow();
//                stage.setScene(new Scene(root));
//            } catch (IOException ex) {
//                throw new RuntimeException("Failed to load CustomerSignInPage.fxml", ex);
//            }
//        });
//    }
//
//    public void setDeleteCustomerProfile() {
//        deleteCustomerProfile.setOnAction(e -> {
//            Stage stage = new Stage();
//            stage.initModality(Modality.APPLICATION_MODAL);
//            TextField usernameField = new TextField();
//            usernameField.setPromptText("Username");
//            TextField passwordField = new TextField();
//            passwordField.setPromptText("Password");
//            Button deleteButton = new Button("Delete Profile");
//            deleteButton.setOnAction(event -> {
//                String enteredUsername = usernameField.getText();
//                String enteredPassword = passwordField.getText();
//                if (enteredUsername.isEmpty() || enteredPassword.isEmpty()) {
//                    Alert alert = new Alert(Alert.AlertType.ERROR);
//                    alert.setTitle("Empty fields");
//                    alert.setContentText("Fill in all fields correctly");
//                    alert.show();
//                    System.out.println("Username or password is empty.");
//                    return;
//                }
//
//                String filePath = "customers/" + enteredUsername + ".txt";
//                try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
//                    String line1 = reader.readLine();
//                    String line2 = reader.readLine();
//                    String line3 = reader.readLine();
//                    String line4 = reader.readLine();
//                    reader.close();
//                    if (enteredUsername.equals(line3) && enteredPassword.equals(line4)) {
//                        customer.deleteCustomerProfile(enteredUsername);
//                        System.out.println("Profile deleted successfully.");
//                        stage.close();
//                    } else {
//                        System.out.println("Incorrect username or password.");
//
//                    }
//                } catch (IOException ex) {
//                    System.out.println("File not found or error reading the file.");
//                    Alert alert = new Alert(Alert.AlertType.ERROR);
//                    alert.setTitle("No profile found");
//                    alert.setContentText("No such profile found");
//                    alert.show();
//                    ex.printStackTrace();
//                }
//            });
//            VBox layout = new VBox(10);
//            layout.getChildren().addAll(usernameField, passwordField, deleteButton);
//            Scene scene = new Scene(layout, 300, 200);
//            stage.setScene(scene);
//            stage.setTitle("Delete Customer Profile");
//            stage.show();
//        });
//    }

}

