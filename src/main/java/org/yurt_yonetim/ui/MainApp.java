package org.yurt_yonetim.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.yurt_yonetim.models.individuals.Kullanici;
import org.yurt_yonetim.models.individuals.Ogrenci;
import org.yurt_yonetim.models.individuals.YurtPersoneli;
import org.yurt_yonetim.services.YurtYonetimFacade;

public class MainApp extends Application {
    private YurtYonetimFacade facade;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        try {
            this.facade = new YurtYonetimFacade();
        } catch (Exception e) {
            uyariGoster(Alert.AlertType.ERROR, "Veritabanı Hatası",
                    "SQL Server bağlantısı kurulamadı:\n" + e.getMessage());
            return;
        }
        girisEkraniniGoster();
        stage.setTitle("Yurt Yönetim Sistemi");
        stage.show();
    }

    public void girisEkraniniGoster() {
        Label baslik = new Label("Yurt Yönetim Sistemi");
        baslik.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TextField txtKimlik = new TextField();
        txtKimlik.setPromptText("Kullanıcı Adı, E-posta veya Öğrenci No");
        txtKimlik.setMaxWidth(280);

        PasswordField txtSifre = new PasswordField();
        txtSifre.setPromptText("Şifre");
        txtSifre.setMaxWidth(280);

        Button btnGiris = new Button("Giriş Yap");
        btnGiris.setPrefWidth(280);
        btnGiris.setDefaultButton(true);

        Label lblBilgi = new Label("Test: personel1 / ogr1 (Şifre: 123456)");
        lblBilgi.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");

        btnGiris.setOnAction(e -> {
            try {
                Kullanici k = facade.girisYap(txtKimlik.getText(), txtSifre.getText());
                if (k == null) {
                    uyariGoster(Alert.AlertType.WARNING, "Giriş Başarısız", "Kimlik bilgisi veya şifre hatalı.");
                } else if (k instanceof Ogrenci ogr) {
                    primaryStage.setScene(new Scene(new OgrenciPaneli(facade, ogr, this::girisEkraniniGoster), 900, 600));
                } else if (k instanceof YurtPersoneli personel) {
                    primaryStage.setScene(new Scene(new PersonelPaneli(facade, personel, this::girisEkraniniGoster), 1000, 650));
                }
            } catch (Exception ex) {
                uyariGoster(Alert.AlertType.ERROR, "Hata", ex.getMessage());
            }
        });

        VBox root = new VBox(12, baslik, txtKimlik, txtSifre, btnGiris, lblBilgi);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        primaryStage.setScene(new Scene(root, 440, 320));
    }

    public static void uyariGoster(Alert.AlertType tip, String baslik, String mesaj) {
        Alert alert = new Alert(tip);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }

    public static void launchApp(String[] args) {
        launch(args);
    }
}