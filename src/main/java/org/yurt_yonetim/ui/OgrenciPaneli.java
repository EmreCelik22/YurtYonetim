package org.yurt_yonetim.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.yurt_yonetim.models.IzinTalebi;
import org.yurt_yonetim.models.individuals.Ogrenci;
import org.yurt_yonetim.services.YurtYonetimFacade;

public class OgrenciPaneli extends BorderPane {
    private final YurtYonetimFacade facade;
    private final Ogrenci ogrenci;

    public OgrenciPaneli(YurtYonetimFacade facade, Ogrenci ogrenci, Runnable cikisCallback) {
        this.facade = facade;
        this.ogrenci = ogrenci;

        Label lblUst = new Label("Hoş geldiniz, " + ogrenci.getTamAd() + " (" + ogrenci.getOgrenciNo() + ")");
        lblUst.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Button btnCikis = new Button("Çıkış Yap");
        btnCikis.setOnAction(e -> { facade.cikisYap(); cikisCallback.run(); });

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        HBox ustBar = new HBox(10, lblUst, bosluk, btnCikis);
        ustBar.setPadding(new Insets(12));
        ustBar.setStyle("-fx-background-color: #f0f2f5;");
        setTop(ustBar);

        TabPane sekmeler = new TabPane();
        sekmeler.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        sekmeler.getTabs().addAll(
                profilSekmesi(),
                odaSekmesi(),
                izinSekmesi(),
                bildirimSekmesi()
        );
        setCenter(sekmeler);
    }

    private Tab profilSekmesi() {
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));

        TextField txtEmail = new TextField(ogrenci.getEmail());
        TextField txtTel = new TextField(ogrenci.getTelefon());
        TextField txtAdres = new TextField(ogrenci.getAdres());
        Button btnKaydet = new Button("Bilgilerimi Güncelle");

        btnKaydet.setOnAction(e -> {
            try {
                facade.ogrenciProfilGuncelle(ogrenci.getId(), txtTel.getText(), txtEmail.getText(), txtAdres.getText());
                MainApp.uyariGoster(Alert.AlertType.INFORMATION, "Başarılı", "Profil bilgileriniz güncellendi.");
            } catch (Exception ex) {
                MainApp.uyariGoster(Alert.AlertType.ERROR, "Hata", ex.getMessage());
            }
        });

        grid.addRow(0, new Label("Ad Soyad:"), new Label(ogrenci.getTamAd()));
        grid.addRow(1, new Label("Kullanıcı Adı:"), new Label(ogrenci.getKullaniciAdi()));
        grid.addRow(2, new Label("Öğrenci No:"), new Label(ogrenci.getOgrenciNo()));
        grid.addRow(3, new Label("Bölüm:"), new Label(ogrenci.getBolum()));
        grid.addRow(4, new Label("E-posta:"), txtEmail);
        grid.addRow(5, new Label("Telefon:"), txtTel);
        grid.addRow(6, new Label("Adres:"), txtAdres);
        grid.add(btnKaydet, 1, 7);
        return new Tab("Profilim", grid);
    }

    private Tab odaSekmesi() {
        Label lblOda = new Label();
        lblOda.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        ListView<String> lstArkadaslar = new ListView<>();
        try {
            lblOda.setText(facade.ogrenciOdaBilgisiGetir(ogrenci.getId()));
            lstArkadaslar.setItems(FXCollections.observableArrayList(facade.odaArkadaslariGetir(ogrenci.getId())));
        } catch (Exception ex) {
            lblOda.setText("Oda bilgisi alınamadı: " + ex.getMessage());
        }
        VBox box = new VBox(10, lblOda, new Label("Oda Arkadaşlarım:"), lstArkadaslar);
        box.setPadding(new Insets(20));
        return new Tab("Odam ve Oda Arkadaşlarım", box);
    }

    private Tab izinSekmesi() {
        DatePicker dpBaslangic = new DatePicker();
        DatePicker dpBitis = new DatePicker();
        TextField txtNeden = new TextField();
        txtNeden.setPromptText("İzin nedeni...");
        Button btnOlustur = new Button("İzin Talebi Oluştur");

        TableView<IzinTalebi> tablo = new TableView<>();
        TableColumn<IzinTalebi, String> cBas = new TableColumn<>("Başlangıç");
        cBas.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBaslangicTarihi().toString()));
        TableColumn<IzinTalebi, String> cBit = new TableColumn<>("Bitiş");
        cBit.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBitisTarihi().toString()));
        TableColumn<IzinTalebi, String> cNeden = new TableColumn<>("Neden");
        cNeden.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNeden()));
        TableColumn<IzinTalebi, String> cDurum = new TableColumn<>("Durum");
        cDurum.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDurumAdi()));
        TableColumn<IzinTalebi, String> cAciklama = new TableColumn<>("Personel Açıklaması");
        cAciklama.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getPersonelAciklamasi() == null ? "-" : d.getValue().getPersonelAciklamasi()));
        tablo.getColumns().addAll(cBas, cBit, cNeden, cDurum, cAciklama);
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        Runnable yenile = () -> {
            try {
                tablo.setItems(FXCollections.observableArrayList(facade.ogrenciIzinTalepleriGetir(ogrenci.getId())));
            } catch (Exception ex) {
                MainApp.uyariGoster(Alert.AlertType.ERROR, "Hata", ex.getMessage());
            }
        };
        yenile.run();

        btnOlustur.setOnAction(e -> {
            try {
                facade.izinTalebiOlustur(ogrenci.getId(), dpBaslangic.getValue(), dpBitis.getValue(), txtNeden.getText());
                txtNeden.clear();
                yenile.run();
                MainApp.uyariGoster(Alert.AlertType.INFORMATION, "Başarılı", "İzin talebiniz oluşturuldu.");
            } catch (Exception ex) {
                MainApp.uyariGoster(Alert.AlertType.ERROR, "Doğrulama Hatası", ex.getMessage());
            }
        });

        HBox form = new HBox(8, new Label("Başlangıç:"), dpBaslangic, new Label("Bitiş:"), dpBitis, txtNeden, btnOlustur);
        VBox box = new VBox(12, form, tablo);
        box.setPadding(new Insets(15));
        return new Tab("İzin Taleplerim", box);
    }

    private Tab bildirimSekmesi() {
        ListView<String> lst = new ListView<>();
        try {
            lst.setItems(FXCollections.observableArrayList(facade.kullaniciBildirimleriGetir(ogrenci.getId())));
        } catch (Exception ignored) {}
        VBox box = new VBox(10, new Label("Sistem Bildirimleriniz:"), lst);
        box.setPadding(new Insets(15));
        return new Tab("Bildirimlerim", box);
    }
}