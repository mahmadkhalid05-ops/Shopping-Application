package com.example.testingwithfx;

import javafx.beans.binding.Bindings;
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
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.controlsfx.control.tableview2.filter.filtereditor.SouthFilter;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Queue;
import java.util.Stack;


public class AdminMainPage {
    private StartPage startPage;

    public void setStartPage(StartPage controller) {
        this.startPage = controller;
    }

    Admin admin = new Admin();
    @FXML
    private Button addtoInventory;

//    @FXML
//    private Button removefromInventory;
//
//    @FXML
//    private Button searchinInventory;
//
//    @FXML
//    private Button updateProductDetails;
//
//    @FXML
//    private Button viewInventory;

    GridPane gridPane = new GridPane();

    @FXML
    private ScrollPane scrollPane;
    @FXML
    private TextField searchbox;
    @FXML
    private Button adminDetails;

    @FXML
    private Button logOut;

//    @FXML
//    private Button restock;
//
//    @FXML
//    private Button discardStock;

    String imagePath;

    public void initialize() {
        // Adjust grid dimensions and spacing for the 1280x720 screen
        gridPane.setVgap(20); // Vertical spacing between rows

        gridPane.setMaxWidth(Double.MAX_VALUE);
        scrollPane.setFitToWidth(true);

        for (int i = 0; i < 8; i++) {

            ColumnConstraints column = new ColumnConstraints();

            column.setPercentWidth(12.5);

            column.setHgrow(Priority.ALWAYS);

            column.setFillWidth(true);

            gridPane.getColumnConstraints().add(column);
        }

        gridPane.prefWidthProperty().bind(
                scrollPane.widthProperty().subtract(20)
        );

        gridPane.hgapProperty().bind(
                Bindings.max(
                        30,
                        scrollPane.widthProperty()
                                .subtract(1000)
                                .divide(20)
                )
        );
        addtoInventoryLogic();
        adminDetails();
        setLogOut();
        productGridPane(User.getInventory());
        scrollPane.setContent(gridPane);
        setupSearch();
    }


    public void addtoInventoryLogic() {

        addtoInventory.setOnAction(e -> {

            Stage window = new Stage();
            window.setTitle("Add Product to Inventory");
            window.initModality(Modality.APPLICATION_MODAL);

            String defaultImagePath = "inventory/images/default.png";
            final String[] relativeImagePath = {defaultImagePath};

            TextField productNameBox = new TextField();
            productNameBox.setPromptText("Enter product name");

            TextField productPriceBox = new TextField();
            productPriceBox.setPromptText("Enter product price");

            TextField productStockBox = new TextField();
            productStockBox.setPromptText("Enter stock quantity");

            TextField productDescription = new TextField();
            productDescription.setPromptText("Enter description");

            ComboBox<String> categoryComboBox = new ComboBox<>();
            categoryComboBox.getItems().addAll(
                    String.valueOf(Category.FRUITS),
                    String.valueOf(Category.VEGETABLES),
                    String.valueOf(Category.BAKERY_ITEMS),
                    String.valueOf(Category.DAIRY),
                    String.valueOf(Category.BEVERAGES),
                    String.valueOf(Category.DESSERTS),
                    String.valueOf(Category.FAST_FOOD),
                    String.valueOf(Category.MEAT),
                    String.valueOf(Category.SNACKS),
                    String.valueOf(Category.SEAFOOD)
            );

            categoryComboBox.setMaxWidth(Double.MAX_VALUE);

            // IMAGE VIEW
            ImageView previewImage = new ImageView(
                    new Image("file:" + defaultImagePath)
            );

            previewImage.setFitHeight(180);
            previewImage.setFitWidth(180);
            previewImage.setPreserveRatio(true);

            Button addImage = new Button("Choose Image");

            final File[] selectedImage = {null};

            addImage.setOnAction(f -> {

                FileChooser fileChooser = new FileChooser();

                fileChooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter(
                                "Images",
                                "*.png",
                                "*.jpg",
                                "*.jpeg",
                                "*.gif"
                        )
                );

                File file = fileChooser.showOpenDialog(window);

                if (file != null) {

                    selectedImage[0] = file;

                    previewImage.setImage(
                            new Image(file.toURI().toString())
                    );
                }
            });

            Button addButton = new Button("Add Product");

            addButton.setOnAction(event -> {

                String name = productNameBox.getText().trim();
                String priceText = productPriceBox.getText().trim();
                String stockText = productStockBox.getText().trim();
                String categoryText = categoryComboBox.getValue();
                String description = productDescription.getText().trim();

                if (name.isEmpty() ||
                        priceText.isEmpty() ||
                        stockText.isEmpty() ||
                        categoryText == null ||
                        description.isEmpty()) {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Invalid Input",
                            "Fill all fields"
                    );

                    return;
                }

                try {

                    double price = Double.parseDouble(priceText);
                    int stock = Integer.parseInt(stockText);

                    if (price < 0 || stock < 0) {

                        showAlert(
                                Alert.AlertType.ERROR,
                                "Invalid Values",
                                "Positive values only"
                        );

                        return;
                    }

                    if (price > 100000) {

                        showAlert(
                                Alert.AlertType.ERROR,
                                "Invalid Price",
                                "Price must be below 100000"
                        );

                        return;
                    }

                    Category category =
                            Category.valueOf(categoryText.toUpperCase());

                    if (admin.searchProductInInventory(name)) {

                        showAlert(
                                Alert.AlertType.ERROR,
                                "Duplicate Product",
                                "Already exists"
                        );

                        return;
                    }

                    // COPY IMAGE TO inventory/images/

                    if (selectedImage[0] != null) {

                        File imageFolder =
                                new File("inventory/images");

                        if (!imageFolder.exists()) {
                            imageFolder.mkdirs();
                        }

                        String extension =
                                selectedImage[0]
                                        .getName()
                                        .substring(
                                                selectedImage[0]
                                                        .getName()
                                                        .lastIndexOf(".")
                                        );

                        String safeName =
                                name.replaceAll(
                                        "[^a-zA-Z0-9_-]",
                                        "_"
                                );

                        String newFileName =
                                safeName + extension;

                        Path destination =
                                Paths.get(
                                        "inventory/images/",
                                        newFileName
                                );

                        Files.copy(
                                selectedImage[0].toPath(),
                                destination,
                                StandardCopyOption.REPLACE_EXISTING
                        );

                        relativeImagePath[0] =
                                "inventory/images/" + newFileName;
                    }

                    admin.addProductToInventory(
                            name,
                            price,
                            stock,
                            category,
                            description,
                            relativeImagePath[0]
                    );

                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Success",
                            "Product Added"
                    );

                    window.close();

                }

                catch (NumberFormatException ex) {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Invalid Numbers",
                            "Stock must be integer"
                    );
                }

                catch (Exception ex) {

                    ex.printStackTrace();

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Image Error",
                            "Could not save image"
                    );
                }
            });

            VBox layout = new VBox(10);

            layout.setPadding(new Insets(20));

            layout.getChildren().addAll(

                    new Label("Product Name"),
                    productNameBox,

                    new Label("Price"),
                    productPriceBox,

                    new Label("Stock"),
                    productStockBox,

                    new Label("Category"),
                    categoryComboBox,

                    new Label("Description"),
                    productDescription,

                    previewImage,

                    addImage,

                    addButton
            );

            productNameBox.setMaxWidth(Double.MAX_VALUE);
            productPriceBox.setMaxWidth(Double.MAX_VALUE);
            productStockBox.setMaxWidth(Double.MAX_VALUE);
            productDescription.setMaxWidth(Double.MAX_VALUE);

            Scene scene = new Scene(layout, 500, 700);

            window.setMinWidth(450);
            window.setMinHeight(650);

            window.setScene(scene);

            window.showAndWait();
        });
    }

    // Remove product from inventory logic
    public void removefromInventoryLogic(int productIndex) {
            Stage window = new Stage();
            window.setTitle("Remove Product from Inventory");
            window.initModality(Modality.APPLICATION_MODAL);

            VBox layout = new VBox(10);
            layout.setPadding(new Insets(10));
            layout.setAlignment(Pos.CENTER);
            Label warnLabel = new Label("Warning! Once deleted the action can't be undone \nClick on confirm Button to delete the item");
            Label instructionLabel = new Label("Product Name:");
            TextField productNameBox = new TextField();
            productNameBox.setText(User.getInventory().get(productIndex).getProductName());
            productNameBox.setEditable(false);

            Button removeButton = new Button("confirm");

            Button cancelButton = new Button("Cancel");

            layout.getChildren().addAll(warnLabel,instructionLabel, productNameBox, removeButton, cancelButton);

            removeButton.setOnAction(ev -> {
                String name = productNameBox.getText().trim();

                if (name.isEmpty()) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Product name cannot be empty.");
                    return;
                }

                try {
                    admin.removeProductFromInventory(User.getInventory().get(productIndex).getProductName().trim());
                    window.close();
                } catch (FileNotFoundException ex) {
                    throw new RuntimeException(ex);
                }

            });

            cancelButton.setOnAction(ev -> window.close());
        StackPane stackPane = new StackPane(layout);
        Scene scene = new Scene(stackPane);
        window.setScene(scene);
        window.showAndWait();
    }

    // Search product in inventory logic
//    public void searchinInventoryLogic() {
//        searchinInventory.setOnAction(e -> {
//            Stage window = new Stage();
//            window.setTitle("Search Product in Inventory");
//            window.initModality(Modality.APPLICATION_MODAL);
//
//            VBox layout = new VBox(10);
//            layout.setPadding(new Insets(10));
//            layout.setAlignment(Pos.CENTER);
//
//            Label instructionLabel = new Label("Enter the name of the product to search:");
//            TextField productNameBox = new TextField();
//            productNameBox.setPromptText("Product Name");
//
//            Button searchButton = new Button("Search");
//
//            Button cancelButton = new Button("Cancel");
//
//            layout.getChildren().addAll(instructionLabel, productNameBox, searchButton, cancelButton);
//
//            Scene scene = new Scene(layout, 400, 200);
//            window.setScene(scene);
//            window.show();
//
//            searchButton.setOnAction(ev -> {
//                String name = productNameBox.getText().trim();
//
//                if (name.isEmpty()) {
//                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Product name cannot be empty.");
//                    return;
//                }
//
//                if (admin.searchProductInInventory(name)) {
//                    showAlert(Alert.AlertType.INFORMATION, "Product Found", "The product exists in the inventory.");
//
//                } else {
//                    showAlert(Alert.AlertType.ERROR, "Not Found", "No such product is present in the inventory.");
//
//                }
//            });
//
//            cancelButton.setOnAction(ev -> window.close());
//        });
//    }

//    public void updateProductDetailsLogic(int index) {
//
//            Stage window = new Stage();
//            window.setTitle("Update Product Details");
//            window.initModality(Modality.APPLICATION_MODAL);
//
//            VBox layout = new VBox(10);
//            layout.setPadding(new Insets(10));
//            layout.setAlignment(Pos.CENTER);
//
//            Label instructionLabel = new Label("product name:");
//
//            TextField productNameBox = new TextField();
//            productNameBox.setText(User.getInventory().get(index).getProductName());
//            productNameBox.setEditable(false);
//
//            Label fieldLabel = new Label("Enter field number to update (1-4):");
//            Label priceLabel = new Label("1: Price (e.g., 2.5)");
//            Label categoryLabel = new Label("2: Category (select from dropdown)");
//            Label descriptionLabel = new Label("3: Description (e.g., Fresh apples from the farm)");
//            Label imagePathLabel = new Label("4: Image Path (choose a file)");
//
//            TextField fieldBox = new TextField();
//            fieldBox.setPromptText("Field Number");
//
//            Label newValueLabel = new Label("Enter new value:");
//            TextField newValueBox = new TextField();
//            newValueBox.setPromptText("New Value");
//
//            // ComboBox for Category
//            Label categoryInstruction = new Label("Category Selection:");
//            ComboBox<Category> categoryComboBox = new ComboBox<>();
//            categoryComboBox.getItems().addAll(Category.values());
//            categoryComboBox.setPromptText("Choose a category");
//
//            // FileChooser for Image Selection
//            Button imageChooseButton = new Button("Choose Image");
//            TextField imagePathField = new TextField();
//            imagePathField.setPromptText("Selected image file path");
//            imagePathField.setEditable(false);
//            imageChooseButton.setOnAction(ev -> {
//                FileChooser fileChooser = new FileChooser();
//                fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
//                File selectedFile = fileChooser.showOpenDialog(window);
//                if (selectedFile != null) {
//                    String imagePath = "file:" + selectedFile.getAbsolutePath();
//                    imagePathField.setText(imagePath);
//                    newValueBox.setText(imagePath); // Update newValueBox with the selected image path
//                }
//            });
//
//            // Event Listener for ComboBox Selection
//            categoryComboBox.setOnAction(ev -> {
//                if (categoryComboBox.getValue() != null) {
//                    newValueBox.setText(categoryComboBox.getValue().name()); // Update newValueBox with selected category
//                }
//            });
//
//            Button updateButton = new Button("Update");
//            Button cancelButton = new Button("Cancel");
//
//            layout.getChildren().addAll(instructionLabel, productNameBox, fieldLabel, priceLabel,
//                    categoryLabel, categoryInstruction, categoryComboBox,
//                    descriptionLabel, imagePathLabel, imageChooseButton, imagePathField,
//                    fieldBox, newValueLabel, newValueBox, updateButton, cancelButton);
//
//            Scene scene = new Scene(layout, 400, 500);
//            window.setScene(scene);
//            window.show();
//
//            updateButton.setOnAction(ev -> {
//                String productName = productNameBox.getText().trim();
//                String fieldText = fieldBox.getText().trim();
//                String newValue = newValueBox.getText().trim();
//
//                if (productName.isEmpty() || fieldText.isEmpty() || newValue.isEmpty()) {
//                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please fill in all fields correctly.");
//                    return;
//                }
//
//                int field;
//                try {
//                    field = Integer.parseInt(fieldText);
//
//                    // Category validation
//                    if (field == 2 && categoryComboBox.getValue() == null) {
//                        showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please select a category.");
//                        return;
//                    }
//
//                    // Image validation
//                    if (field == 4 && !newValue.startsWith("file:")) {
//                        showAlert(Alert.AlertType.ERROR, "Invalid Image Path", "Image path must start with 'file:'.");
//                        return;
//                    }
//
//                    // Price validation
//                    if (field == 1) {
//                        double price = Double.parseDouble(newValue);
//                        if (price <= 0) {
//                            showAlert(Alert.AlertType.ERROR, "Invalid Input", "Price must be greater than 0.");
//                            return;
//                        }
//                    }
//
//                } catch (NumberFormatException ex) {
//                    showAlert(Alert.AlertType.ERROR, "Invalid Field", "Please enter a valid field number.");
//                    return;
//                }
//
//                try {
//                    boolean found = admin.searchProductInInventory(productName);
//                    if (found) {
//                        admin.updateProductInInventory(productName, field, newValue);
//                        showAlert(Alert.AlertType.INFORMATION, "Success", "Product updated successfully!");
//                    } else {
//                        showAlert(Alert.AlertType.ERROR, "Not Found", "Product not found in the inventory.");
//                    }
//                } catch (Exception ex) {
//                    showAlert(Alert.AlertType.ERROR, "Error", "An error occurred while updating the product: " + ex.getMessage());
//                }
//            });
//
//            cancelButton.setOnAction(ev -> window.close());
//    }


    public void updateProductDetailsLogic(Product product) {

        Stage window = new Stage();
        window.setTitle("Update Product");
        //window.initModality(Modality.APPLICATION_MODAL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(25);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);

        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(25);

        grid.getColumnConstraints().addAll(col1, col2,col3);
        //.................................................................
        TextField productNameBox = new TextField(product.getProductName());
        productNameBox.setEditable(false);

        TextField priceBox = new TextField();
        priceBox.setText(Double.toString(product.getProductPrice()));
        priceBox.setEditable(false);
        Button priceBoxButton = new Button("Edit");
        priceBoxButton.setOnAction(pbb->{
            priceBox.setEditable(true);
        });

        TextField stockBox = new TextField();
        stockBox.setText(Integer.toString(product.getProductStock()));
        stockBox.setEditable(false);
        Button stockBoxButton = new Button("Edit");
        stockBoxButton.setOnAction(sbb->{
            stockBox.setEditable(true);
        });

        TextField descriptionBox=new TextField();
        descriptionBox.setText(product.getProductDescription());
        descriptionBox.setEditable(false);
        Button descriptionBoxButton= new Button("Edit");
        descriptionBoxButton.setOnAction(dbb->{
            descriptionBox.setEditable(true);
        });



        TextField oldCategoryBox = new TextField();
        oldCategoryBox.setEditable(false);
        oldCategoryBox.setText(product.getCategory().toString());

        ComboBox<Category> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(Category.values());

        final String[] imagePathField = {product.getImageFilepath()};
        Button chooseImageBtn = new Button("Choose Image");


        ImageView imagePreview = new ImageView();
        imagePreview.setFitWidth(150);
        imagePreview.setFitHeight(150);
        imagePreview.setPreserveRatio(true);


        // show previous image
        if (product.getImageFilepath() != null) {
            File imageFile = new File(product.getImageFilepath());

            if (imageFile.exists()) {
                imagePreview.setImage(new Image(imageFile.toURI().toString()));

            } else {
                imagePreview.setImage(new Image(new File("inventory/images/default.png").toURI().toString()));
            }
        }



        categoryBox.setOnAction(e -> {
            if (categoryBox.getValue() != null) {
                oldCategoryBox.setText(categoryBox.getValue().name());
            }
        });

        chooseImageBtn.setOnAction(e -> {

            FileChooser chooser = new FileChooser();

            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter(
                            "Images",
                            "*.png",
                            "*.jpg",
                            "*.jpeg"
                    )
            );

            File file = chooser.showOpenDialog(window);

            if (file != null) {

                try {

                    File folder = new File("inventory/images");
                    folder.mkdirs();

                    String extension =
                            file.getName().substring(
                                    file.getName().lastIndexOf(".")
                            );

                    String newFileName =
                            product.getProductName()
                                    .replaceAll("\\s+", "_")
                                    + extension;

                    Path destination =
                            Paths.get(
                                    folder.getPath(),
                                    newFileName
                            );

                    Files.copy(
                            file.toPath(),
                            destination,
                            StandardCopyOption.REPLACE_EXISTING
                    );

                    String imagePath ="inventory/images/" + newFileName;

                    imagePathField[0] =imagePath;

                    imagePreview.setImage(new Image(new File(imagePath).toURI().toString())
                    );

                } catch (Exception ex) {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Error",
                            ex.getMessage()
                    );
                }
            }
        });

        Button updateBtn = new Button("Update");
        Button cancelBtn = new Button("Cancel");

        HBox buttons = new HBox(10, updateBtn, cancelBtn);
        buttons.setAlignment(Pos.CENTER);

        grid.add(new Label("Product Name:"), 0, 0);
        grid.add(productNameBox, 1, 0);

        grid.add(new Label("Price(RS.): "), 0, 1);
        grid.add(priceBox, 1, 1);
        grid.add(priceBoxButton,2,1);

        grid.add(new Label("Stock:"), 0, 2);
        grid.add(stockBox, 1, 2);
        grid.add(stockBoxButton, 2, 2);

        grid.add(oldCategoryBox,1,3);
        grid.add(categoryBox, 2, 3);

        grid.add(new Label("Description: "),0,4);
        grid.add(descriptionBox,1,4);
        grid.add(descriptionBoxButton,2,4);

        grid.add(imagePreview, 0, 5);
        grid.add(chooseImageBtn, 1, 5);

        grid.add(buttons, 1, 7);

        GridPane.setHgrow(productNameBox, Priority.ALWAYS);
        GridPane.setHgrow(priceBox, Priority.ALWAYS);
        GridPane.setHgrow(stockBox, Priority.ALWAYS);
        GridPane.setHgrow(categoryBox, Priority.ALWAYS);
        GridPane.setHgrow(stockBox, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        StackPane stackPane = new StackPane(scroll);

        Scene scene = new Scene(stackPane);

        window.setScene(scene);


        updateBtn.setOnAction(e -> {
             Product p = new Product(productNameBox.getText().trim(),Double.valueOf(priceBox.getText().trim()), Integer.parseInt(stockBox.getText().trim()),Category.valueOf(oldCategoryBox.getText().trim()),descriptionBox.getText().trim(), imagePathField[0].trim());
                System.out.println("image PAth"+ imagePathField[0].trim());

                if (admin.searchProductInInventory(productNameBox.getText().trim())) {
                    admin.updateProductInInventory(p);
                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Success",
                            "Updated Successfully"
                    );
                    window.close();
                }else {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Error",
                            "Product not found"
                    );
                }

        });

        cancelBtn.setOnAction(e -> window.close());
        window.showAndWait();
    }


    // Restock product logic
//    public void restockLogic() {
//        restock.setOnAction(e -> {
//            Stage window = new Stage();
//            window.setTitle("Restock Product");
//            window.initModality(Modality.APPLICATION_MODAL);
//
//            VBox layout = new VBox(10);
//            layout.setPadding(new Insets(10));
//            layout.setAlignment(Pos.CENTER);
//
//            Label instructionLabel = new Label("Enter product name and new stock amount:");
//            TextField productNameBox = new TextField();
//            productNameBox.setPromptText("Product Name");
//
//            TextField productNewStockBox = new TextField();
//            productNewStockBox.setPromptText("New Stock Quantity");
//
//            Button restockButton = new Button("Restock");
//            Button cancelButton = new Button("Cancel");
//
//            layout.getChildren().addAll(instructionLabel, productNameBox, productNewStockBox, restockButton, cancelButton);
//
//            Scene scene = new Scene(layout, 400, 200);
//            window.setScene(scene);
//            window.show();
//
//            restockButton.setOnAction(ev -> {
//                String name = productNameBox.getText().trim();
//                String newStockText = productNewStockBox.getText().trim();
//
//                if (name.isEmpty() || newStockText.isEmpty() || Integer.parseInt(newStockText) < 0) {
//                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please fill in all fields correctly.");
//                    return;
//                }
//
//                try {
//                    int newStock = Integer.parseInt(newStockText);
//                    if(newStock <= 0)
//                    {
//                        showAlert(Alert.AlertType.ERROR, "Invalid Input", "Negative Value is not allowed.");
//                        return;
//                    }
//
//
//                    boolean found = admin.searchProductInInventory(name);
//                    if (found) {
//                        admin.restock(name, newStock);
//                        showAlert(Alert.AlertType.INFORMATION, "Success", "Product found successfully!");
//                        window.close();
//
//                    }
//                    else if (!found) {
//                        showAlert(Alert.AlertType.ERROR, "Not Found", "Product not found in the inventory.");
//                        return;
//                    }
//
//                    window.close();
//                } catch (NumberFormatException ex) {
//                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Stock quantity must be a valid number.");
//                    return;
//                }
//            });
//
//            cancelButton.setOnAction(ev -> window.close());
//        });
//    }

//    public void discardStockLogic() {
//        discardStock.setOnAction(e -> {
//            Stage window = new Stage();
//            window.setTitle("Discard Product");
//            window.initModality(Modality.APPLICATION_MODAL);
//
//            VBox layout = new VBox(10);
//            layout.setPadding(new Insets(10));
//            layout.setAlignment(Pos.CENTER);
//
//            Label instructionLabel = new Label("Enter product name and amount you want to discard amount:");
//            TextField productNameBox = new TextField();
//            productNameBox.setPromptText("Product Name");
//
//            TextField productNewStockBox = new TextField();
//            productNewStockBox.setPromptText("Amount to discard:");
//
//            Button discardButton = new Button("Discard");
//            Button cancelButton = new Button("Cancel");
//
//            layout.getChildren().addAll(instructionLabel, productNameBox, productNewStockBox, discardButton, cancelButton);
//
//            Scene scene = new Scene(layout, 400, 200);
//            window.setScene(scene);
//            window.show();
//
//            discardButton.setOnAction(ev -> {
//                String productName = productNameBox.getText().trim();
//                String newStockText = productNewStockBox.getText().trim();
//
//                // Input validation for product name and new stock
//                if (productName.isEmpty() || newStockText.isEmpty() || Integer.parseInt(newStockText) < 0) {
//                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please fill in all fields correctly.");
//                    return;
//                }
//
//                try {
//                    int discardValue = Integer.parseInt(newStockText);
//
//                    // Ensure discard value is valid
//                    if (discardValue <= 0) {
//                        showAlert(Alert.AlertType.ERROR, "Invalid Input", "Discard value must be greater than 0.");
//                        return;
//                    }
//
//                    boolean productFound = false;
//                    for (int i = 0; i < User.getInventory().size(); i++) {
//                        // Check if the product name matches the one in the inventory
//                        if (User.getInventory().get(i).getProductName().equalsIgnoreCase(productName)) {
//                            int currentStock = User.getInventory().get(i).getProductStock();
//
//                            // Check if the discard value is greater than the current stock
//                            if (discardValue > currentStock) {
//                                showAlert(Alert.AlertType.ERROR, "Invalid Input",
//                                        "Discard value is greater than the current stock of " + currentStock + ".");
//                                return;
//                            }
//
//                            // If the stock is valid, restock
//                            int newStock = currentStock - discardValue;
//                            productFound = true;
//
//                            // Proceed to update stock for the product
//                            admin.restock(productName, -discardValue);  // Restock logic (discarding products)
//                            showAlert(Alert.AlertType.INFORMATION, "Success", "Product discarded successfully!");
//                            window.close();
//                            break;
//                        }
//                    }
//
//                    if (!productFound) {
//                        showAlert(Alert.AlertType.ERROR, "Not Found", "Product not found in the inventory.");
//                        return;
//                    }
//                } catch (NumberFormatException ex) {
//                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Stock quantity must be a valid number.");
//                    return;
//                }
//            });
//
//            cancelButton.setOnAction(ev -> window.close());
//        });
//    }


//    public void viewInventory() {
//        viewInventory.setOnAction(e -> {
//            Stage window = new Stage();
//            window.setTitle("Inventory");
//            window.initModality(Modality.APPLICATION_MODAL);
//
//            TextArea textArea = new TextArea();
//            textArea.setEditable(false);
//
//            StringBuilder inventoryDetails = new StringBuilder();
//                inventoryDetails.append("Name -  Price  - Stock - Category \n");
//            for (int i = 0; i < User.getInventory().size(); i++) {
//                inventoryDetails.append(User.getInventory().get(i).getProductName())
//                        .append(" - ")
//                        .append(User.getInventory().get(i).getProductPrice())
//                        .append(" - ")
//                        .append(User.getInventory().get(i).getProductStock())
//                        .append(" - ")
//                        .append(User.getInventory().get(i).getCategory())
//                        .append("\n");
//            }
//
//            textArea.setText(inventoryDetails.toString());
//            Scene scene = new Scene(textArea, 400, 300);
//            window.setScene(scene);
//            window.showAndWait();
//        });
//    }

public void adminDetails() {
    adminDetails.setOnAction(e -> {
        Stage window = new Stage();
        window.setTitle("Admin Details");
        //window.initModality(Modality.APPLICATION_MODAL);
        String adminID = startPage.getUsername();

        // TextArea to display admin details
        TextArea adminDetailsArea = new TextArea();
        adminDetailsArea.setEditable(false);
        String filePath = "admins/" + adminID + ".txt";
        File file = new File(filePath);

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                ArrayList<String> userData =new ArrayList<>();
                int i=0;
                while((line=reader.readLine())!=null){
                    userData.add(line);
                }
                userData.remove(3);
                String fileContent="Name: "+ userData.get(0)+"\n"+
                                   "Email: "+ userData.get(1)+"\n"+
                                   "Username: "+ userData.get(2)+"\n"+
                                   "Address: "+ userData.get(3)+"\n"+
                                   "Town: "+ userData.get(4)+"\n"+
                                   "City: "+ userData.get(5)+"\n"+
                                   "Rank: "+ userData.get(6)+"\n"+
                                   "Salary: "+ userData.get(7);


                adminDetailsArea.setText(fileContent);
            } catch (IOException ex) {
                showAlert(Alert.AlertType.ERROR, "Error", "Error reading the admin file.");
                return;
            }
        } else {
            adminDetailsArea.setText("Admin file not found: " + filePath);
        }

        // Create the "Update Password" button
        Button updatePasswordButton = new Button("Update Password");
        updatePasswordButton.setOnAction(event -> {
            try {
                Stage passwordWindow = new Stage();
                passwordWindow.setTitle("Update Admin Password");
                passwordWindow.initModality(Modality.APPLICATION_MODAL);

                // Password update layout
                VBox passwordLayout = new VBox(10);
                passwordLayout.setPadding(new Insets(10));

                Label titleLabel = new Label("Update Password");
                titleLabel.setFont(Font.font("Times New Roman Bold", 16));

                File file1 = new File("admins/"+adminID+".txt");
                String line;
                ArrayList<String> userData=new ArrayList<>();
                try(BufferedReader reader=new BufferedReader(new FileReader(file1))){
                    while((line=reader.readLine())!=null){
                        userData.add(line);
                    }
                    reader.close();
                    if(userData.size()<11){
                        showAlert(Alert.AlertType.ERROR,"Error","Set Private Question and its Answer First");
                    }
                }
                //Private Question
                Label question=new Label(userData.get(10));
                //Textfield to get Answer of private question
                TextField privateAnswer = new TextField();
                privateAnswer.setPromptText("Answer");

                // Password TextField
                Label enterPassword=new Label("Enter new Password:");
                TextField passwordField = new TextField();
                passwordField.setPromptText("New Password");

                // Update Password Button
                Button updatePasswordBtn = new Button("Update Password");
                updatePasswordBtn.setOnAction(e2 -> {
                    if (passwordField.getText().isEmpty()||privateAnswer.getText().isEmpty()) {
                        showAlert(Alert.AlertType.ERROR, "Error", "All Fields must be filled Correctly");
                    } else if (passwordField.getText().length() < 6) {
                        showAlert(Alert.AlertType.ERROR, "Error", "Password must be at least 6 characters.");
                    } else {

                        User admin = new Admin();
                        boolean success = admin.updatePassword(adminID,privateAnswer.getText(), passwordField.getText());
                        if (success) {
                            showAlert(Alert.AlertType.INFORMATION, "Success", "Password updated successfully.");
                            passwordWindow.close();
                        }
                    }
                });

                passwordLayout.getChildren().addAll(titleLabel,question,privateAnswer,enterPassword, passwordField, updatePasswordBtn);
                Scene passwordScene = new Scene(passwordLayout, 300, 200);
                passwordWindow.setScene(passwordScene);
                passwordWindow.showAndWait();

            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });

        //setting private question and Answer window
        Label label =new Label("Set a private question that should be asked to update password");
        Button setPrivateQusetion= new Button("Set private Question");
        setPrivateQusetion.setOnAction(a->{
            showAlert(Alert.AlertType.INFORMATION,"Warning","Enter the question and answer carefully because you will not be able to change it later\nIt will be used to update your password");
            Stage setPrivateQuestionWindow = new Stage();
            setPrivateQuestionWindow.setTitle("Set Private Question");
            setPrivateQuestionWindow.initModality(Modality.APPLICATION_MODAL);

            // Set Private Question Window  layout
            VBox setPrivateQuestionWindowLayout = new VBox(10);
            setPrivateQuestionWindowLayout.setPadding(new Insets(10));

            Label titleLabel = new Label("Enter your private Question and its Answer");
            titleLabel.setFont(Font.font("Times New Roman Bold", 14));

            TextField questionField = new TextField();
            questionField.setPromptText("Question");
            TextField answerField = new TextField();
            answerField.setPromptText("Answer");

            Button save = new Button("Save");
            save.setOnAction(q->{
                if(questionField.getText().isEmpty()||answerField.getText().isEmpty()){
                    showAlert(Alert.AlertType.ERROR,"Error","All Fields must be filled");
                }else {
                    showAlert(Alert.AlertType.CONFIRMATION,"Setting Private Question","Your will not be able to change it later! Do you want to proceed?");
                    boolean success = admin.savePrivateQusetion(adminID, questionField.getText().trim(), answerField.getText().trim());
                    if(success){
                        showAlert(Alert.AlertType.INFORMATION,"Setting Private Question","Your Question and Answer has been saved suucessfully");
                        setPrivateQuestionWindow.close();
                        setPrivateQusetion.setDisable(true);
                    }else
                        showAlert(Alert.AlertType.ERROR,"Setting Private Question","Save Failed");
                }
            });

            setPrivateQuestionWindowLayout.getChildren().addAll(titleLabel, questionField, answerField,save);
            Scene privateQuestionWindowScene = new Scene(setPrivateQuestionWindowLayout, 300, 200);
            setPrivateQuestionWindow.setScene(privateQuestionWindowScene);
            setPrivateQuestionWindow.showAndWait();
        });


        // Layout to hold the TextArea and Update Password Button
        VBox layout = new VBox(10);
        if(!admin.checkIfPrivateQuestionExists(adminID)){
        layout.getChildren().addAll(adminDetailsArea, updatePasswordButton,setPrivateQusetion);
        }else{
            setPrivateQusetion.setDisable(true);
            layout.getChildren().addAll(adminDetailsArea, updatePasswordButton,setPrivateQusetion);
        }
        layout.setPadding(new Insets(10));

        // Scene setup
        Scene scene = new Scene(layout, 400, 300);
        window.setScene(scene);
        window.showAndWait();
    });
}


    public void setLogOut()
    {
        logOut.setOnAction(e -> {
            try {
                this.startPage.setUsername(null);
                Parent root = FXMLLoader.load(getClass().getResource("StartPage.fxml"));
                Stage stage = (Stage) logOut.getScene().getWindow();
                stage.setScene(new Scene(root));
            } catch (IOException ex) {
                throw new RuntimeException("Failed to load AdminSignInPage.fxml", ex);
            }
        });

    }

    private Label createBoldLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System Bold", 18));
        return label;
    }

//    public void productGridPane() {
//        // Clear existing content in GridPane
//        gridPane.getChildren().clear();
//
//        // Adjust grid dimensions and spacing for the 1280x720 screen
//        gridPane.setPrefWidth(1235);
//        gridPane.setPrefHeight(399);
//        gridPane.setHgap(20); // Horizontal spacing between columns
//        gridPane.setVgap(20); // Vertical spacing between rows
//
//
//        gridPane.add(createBoldLabel("Name"), 1, 0);
//        gridPane.add(createBoldLabel("Price"), 2, 0);
//        gridPane.add(createBoldLabel("Description"), 3, 0);
//        gridPane.add(createBoldLabel("Category"), 4, 0);
//        gridPane.add(createBoldLabel("Update"), 5, 0);
//        gridPane.add(createBoldLabel("Delete"), 6, 0);
//
//
//        for (int i = 0; i < User.getInventory().size(); i++) {
//            // Fetch product details
//            String productName = User.getInventory().get(i).getProductName();
//            double productPrice = User.getInventory().get(i).getProductPrice();
//            String productDescription = User.getInventory().get(i).getProductDescription();
//            String category = String.valueOf(User.getInventory().get(i).getCategory());
//            String imagePath = User.getInventory().get(i).getImageFilepath();
//
//            // Create UI elements for the product
//            Label nameLabel = new Label(productName);
//            Label priceLabel = new Label("Rs. "+productPrice);
//            Label descriptionLabel = new Label(productDescription);
//            Label categoryLabel = new Label(category);
//            Button updateButton = new Button("Update");
//            Button deleteButton = new Button("Delete");
//            if(imagePath==null){
//                imagePath ="inventory/images/defailt.png";
//            }
//            Image img = new Image(
//                    new File(imagePath).toURI().toString()
//            );
//            ImageView imageView = new ImageView(img);
//
//
//
//            // Attach actions to buttons
//            int finalI = i;
//            updateButton.setOnAction(event -> updateProductDetailsLogic(finalI));
//            deleteButton.setOnAction(event -> removefromInventoryLogic(finalI));
//            updateButton.setPadding(new Insets(8,16,8,16));
//            deleteButton.setPadding(new Insets(8,16,8,16));
//
//
//            // Add UI elements to the grid
//            int row = i+1;
//            gridPane.add(imageView, 0, row);
//            gridPane.add(nameLabel, 1, row);
//            gridPane.add(priceLabel, 2, row);
//            gridPane.add(descriptionLabel, 3, row);
//            gridPane.add(categoryLabel, 4, row);
//            gridPane.add(updateButton, 5, row);
//            gridPane.add(deleteButton, 6, row);
//
//        }
//    }

    private void setupSearch() {

        searchbox.textProperty().addListener((obs, oldValue, newValue) -> {

            ArrayList<Product> filteredProducts =
                    new ArrayList<>();

            String search =
                    newValue.toLowerCase().trim();

            for(Product p : User.getInventory()) {

                if(
                        p.getProductName()
                                .toLowerCase()
                                .contains(search)

                                ||

                                p.getProductDescription()
                                        .toLowerCase()
                                        .contains(search)

                                ||

                                p.getCategory()
                                        .toString()
                                        .toLowerCase()
                                        .contains(search)
                ) {

                    filteredProducts.add(p);
                }
            }

            productGridPane(filteredProducts);

        });
    }

    private void productGridPane(ArrayList<Product> products) {
        // Clear existing content in GridPane
        gridPane.getChildren().clear();


        gridPane.add(createBoldLabel("Name"), 1, 0);
        gridPane.add(createBoldLabel("Price"), 2, 0);
        gridPane.add(createBoldLabel("Available Stock"), 3, 0);
        gridPane.add(createBoldLabel("Description"), 4, 0);
        gridPane.add(createBoldLabel("Category"), 5, 0);
        gridPane.add(createBoldLabel("Update"), 6, 0);
        gridPane.add(createBoldLabel("Delete"), 7, 0);


        for (int i = 0; i < products.size(); i++) {
            // Fetch product details
            String productName = products.get(i).getProductName();
            double productPrice = products.get(i).getProductPrice();
            int productStock = products.get(i).getProductStock();
            String productDescription = products.get(i).getProductDescription();
            String category = String.valueOf(products.get(i).getCategory());
            String imagePath = products.get(i).getImageFilepath();

            // Create UI elements for the product
            Label nameLabel = new Label(productName);
            Label priceLabel = new Label("Rs. "+productPrice);
            Label stockLabel = new Label(String.valueOf(productStock).trim());
            Label descriptionLabel = new Label(productDescription);
            Label categoryLabel = new Label(category);
            Button updateButton = new Button("Update");
            Button deleteButton = new Button("Delete");
            if(imagePath==null){
                imagePath ="inventory/images/defailt.png";
            }
            Image img = new Image(
                    new File(imagePath).toURI().toString()
            );
            ImageView imageView = new ImageView(img);
            imageView.setFitWidth(100);
            imageView.setPreserveRatio(true);


            // Attach actions to buttons
            int finalI = i;
            Product p1 = products.get(finalI);
            updateButton.setOnAction(event -> updateProductDetailsLogic(p1));
            deleteButton.setOnAction(event -> removefromInventoryLogic(finalI));
            updateButton.setPadding(new Insets(8,16,8,16));
            deleteButton.setPadding(new Insets(8,16,8,16));


            // Add UI elements to the grid
            int row = i+1;
            gridPane.add(imageView, 0, row);
            gridPane.add(nameLabel, 1, row);
            gridPane.add(priceLabel, 2, row);
            gridPane.add(stockLabel,3,row);
            gridPane.add(descriptionLabel, 4, row);
            gridPane.add(categoryLabel, 5, row);
            gridPane.add(updateButton, 6, row);
            gridPane.add(deleteButton, 7, row);

        }
    }




    // Method to show alerts
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}

