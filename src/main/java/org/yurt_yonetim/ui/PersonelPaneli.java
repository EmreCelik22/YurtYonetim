package org.yurt_yonetim.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.yurt_yonetim.models.*;
import org.yurt_yonetim.models.individuals.Ogrenci;
import org.yurt_yonetim.models.individuals.YurtPersoneli;
import org.yurt_yonetim.models.observer.EkranYenilemeObserver;
import org.yurt_yonetim.models.search.*;
import org.yurt_yonetim.services.YurtYonetimFacade;

import java.util.List;

public class PersonelPaneli extends BorderPane {
    private final org.yurt_yonetim.services.YurtYonetimFacade facade;
    private final TableView<Ogrenci> tblOgrenciler = new TableView<>();
    private final TableView<Oda> tblOdalar = new TableView<>();
    private final TableView<IzinTalebi> tblIzinler = new TableView<>();
    private final ComboBox<Ogrenci> cbOgrenci = new ComboBox<>();
    private final ComboBox<Oda> cbOda = new ComboBox<>();

    public PersonelPaneli(YurtYonetimFacade facade, YurtPersoneli personel, Runnable cikisCallback) {
        this.facade = facade;

        // Observer desenine abone ol: herhangi bir olayda tum tablolar otomatik yenilenir
        facade.getOlayYoneticisi().aboneEkle(new EkranYenilemeObserver(this::tumTablolariYenile));

        Label lblUst = new Label("Personel Paneli | " + personel.getTamAd() + " (" + personel.getUnvan() + ")");
        lblUst.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        Button btnCikis = new Button("Çıkış Yap");
        btnCikis.setOnAction(e -> { facade.cikisYap(); cikisCallback.run(); });

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        HBox ustBar = new HBox(10, lblUst, bosluk, btnCikis);
        ustBar.setPadding(new Insets(12));
        ustBar.setStyle("-fx-background-color: #eef2f7;");
        setTop(ustBar);

        TabPane sekmeler = new TabPane();
        sekmeler.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        sekmeler.getTabs().addAll(
                ogrenciSekmesi(),
                odaVeYerlestirmeSekmesi(),
                izinYonetimSekmesi()
        );
        setCenter(sekmeler);
        tumTablolariYenile();
    }

    private Tab ogrenciSekmesi() {
        TextField txtAra = new TextField();
        txtAra.setPromptText("Ad, ogr no veya Oda no");
        Button btnAra = new Button("Ara");
        Button btnTumu = new Button("Tümünü Göster");

        ComboBox<String> cmbAramaKriteri = new ComboBox<>();
        cmbAramaKriteri.getItems().addAll("Ad / Soyad", "Öğrenci No", "Oda No");
        cmbAramaKriteri.setValue("Ad / Soyad");


        btnAra.setOnAction(e -> {
            try {
                List<Ogrenci> tumu = facade.tumOgrencileriGetir();
                AramaStratejisi<Ogrenci> strateji = switch (cmbAramaKriteri.getValue()) {
                    case "Öğrenci No" -> new OgrenciNoAramaStratejisi();
                    case "Oda No" -> new OgrenciOdaNoAramaStratejisi();
                    default -> new OgrenciAdSoyadAramaStratejisi();
                };
                List<Ogrenci> sonuc = facade.ara(tumu, txtAra.getText(), strateji);//arama kutusuna (txtAra) yazılan metni ve hangi kurala göre arama yapılacağını (Ad Soyada göre veya numaraya göre) Facade'e verir; filtrelenmiş yeni listeyi sonuc olarak alır.
                tblOgrenciler.setItems(FXCollections.observableArrayList(sonuc)); //TableView bileşeni standart Java List'i doğrudan izleyemediği için sonucu ObservableList'e çevirip tabloyu günceller.
            } catch (Exception ex) {
                MainApp.uyariGoster(Alert.AlertType.ERROR, "Hata", ex.getMessage());
            }
        });
        btnTumu.setOnAction(e -> { txtAra.clear(); tumTablolariYenile(); });

        TableColumn<Ogrenci, String> cNo = new TableColumn<>("Öğrenci No");
        cNo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOgrenciNo()));
        TableColumn<Ogrenci, String> cAd = new TableColumn<>("Ad Soyad");
        cAd.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTamAd()));
        TableColumn<Ogrenci, String> cBolum = new TableColumn<>("Bölüm");
        cBolum.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBolum()));
        TableColumn<Ogrenci, String> cTel = new TableColumn<>("Telefon");
        cTel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefon()));
        tblOgrenciler.getColumns().addAll(cNo, cAd, cBolum, cTel);
        tblOgrenciler.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tblOgrenciler.setRowFactory(tv -> {
            TableRow<Ogrenci> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    ogrenciDetayPenceresiAc(row.getItem());
                }
            });
            return row;
        });

        // Yeni ogrenci ekleme formu
        TextField fAd = new TextField(); fAd.setPromptText("Ad");
        TextField fSoyad = new TextField(); fSoyad.setPromptText("Soyad");
        TextField fNo = new TextField(); fNo.setPromptText("Öğrenci No");
        TextField fKadi = new TextField(); fKadi.setPromptText("Kullanıcı Adı");
        TextField fEmail = new TextField(); fEmail.setPromptText("E-posta");
        TextField fBolum = new TextField(); fBolum.setPromptText("Bölüm");
        Button btnEkle = new Button("Öğrenci Ekle (Şifre: 123456)");

        btnEkle.setOnAction(e -> {
            try {
                facade.yeniOgrenciEkle(fKadi.getText(), fEmail.getText(), "123456",
                        fAd.getText(), fSoyad.getText(), "", fNo.getText(), "", fBolum.getText());
                fAd.clear(); fSoyad.clear(); fNo.clear(); fKadi.clear(); fEmail.clear(); fBolum.clear();
                MainApp.uyariGoster(Alert.AlertType.INFORMATION, "Başarılı", "Yeni öğrenci kaydedildi.");
            } catch (Exception ex) {
                MainApp.uyariGoster(Alert.AlertType.ERROR, "Hata", ex.getMessage());
            }
        });

        HBox aramaBar = new HBox(8, cmbAramaKriteri ,txtAra, btnAra, btnTumu);
        HBox ekleBar = new HBox(6, fAd, fSoyad, fNo, fKadi, fEmail, fBolum, btnEkle);
        VBox box = new VBox(10, aramaBar, tblOgrenciler, new Label("Yeni Öğrenci Kaydı:"), ekleBar);
        box.setPadding(new Insets(15));
        return new Tab("Öğrenciler", box);
    }

    private Tab odaVeYerlestirmeSekmesi() {
        TextField txtOdaAra = new TextField();
        txtOdaAra.setPromptText("Oda No ile ara");
        Button btnOdaAra = new Button("Ara");
        btnOdaAra.setOnAction(e -> {
            try {
                List<Oda> sonuc = facade.ara(facade.tumOdalariGetir(), txtOdaAra.getText(), new OdaNoAramaStratejisi());
                tblOdalar.setItems(FXCollections.observableArrayList(sonuc));
            } catch (Exception ex) {
                MainApp.uyariGoster(Alert.AlertType.ERROR, "Hata", ex.getMessage());
            }
        });

        TableColumn<Oda, String> cNo = new TableColumn<>("Oda No");
        cNo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOdaNo()));
        TableColumn<Oda, String> cKap = new TableColumn<>("Doluluk / Kapasite");
        cKap.setCellValueFactory(d -> {
            try {
                int dolu = facade.odaDolulukSayisiGetir(d.getValue().getOdaId());
                return new SimpleStringProperty(dolu + " / " + d.getValue().getKapasite());
            } catch (Exception ex) {
                return new SimpleStringProperty("? / " + d.getValue().getKapasite());
            }
        });
        TableColumn<Oda, String> cOz = new TableColumn<>("Özellikler");
        cOz.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOzellikler()));
        tblOdalar.getColumns().addAll(cNo, cKap, cOz);
        tblOdalar.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // Yeni oda ekleme
        TextField txtYeniOdaNo = new TextField(); txtYeniOdaNo.setPromptText("Oda No");
        TextField txtKap = new TextField(); txtKap.setPromptText("Kapasite");
        TextField txtOz = new TextField(); txtOz.setPromptText("Özellikler");
        Button btnOdaEkle = new Button("Oda Ekle");
        btnOdaEkle.setOnAction(e -> {
            try {
                facade.yeniOdaEkle(1, txtYeniOdaNo.getText(), Integer.parseInt(txtKap.getText()), txtOz.getText());
                txtYeniOdaNo.clear(); txtKap.clear(); txtOz.clear();
                MainApp.uyariGoster(Alert.AlertType.INFORMATION, "Başarılı", "Yeni oda oluşturuldu.");
            } catch (Exception ex) {
                MainApp.uyariGoster(Alert.AlertType.ERROR, "Hata", ex.getMessage());
            }
        });

        // Ogrenci yerlestirme / oda degisikligi
        cbOgrenci.setPromptText("Öğrenci Seç");
        cbOda.setPromptText("Oda Seç");
        Button btnYerlestir = new Button("Odaya Yerleştir / Değiştir");
        btnYerlestir.setOnAction(e -> {
            try {
                Ogrenci seciliOgr = cbOgrenci.getValue();
                Oda seciliOda = cbOda.getValue();
                if (seciliOgr == null || seciliOda == null) {
                    throw new IllegalArgumentException("Lütfen öğrenci ve oda seçin.");
                }
                facade.ogrenciyiOdayaYerlestir(seciliOgr.getId(), seciliOda.getOdaId());
                MainApp.uyariGoster(Alert.AlertType.INFORMATION, "Başarılı", "Oda yerleşimi güncellendi.");
            } catch (Exception ex) {
                MainApp.uyariGoster(Alert.AlertType.WARNING, "Yerleştirme Engellendi", ex.getMessage());
            }
        });

        HBox aramaBar = new HBox(8, txtOdaAra, btnOdaAra);
        HBox odaEkleBar = new HBox(8, txtYeniOdaNo, txtKap, txtOz, btnOdaEkle);
        HBox yerlesimBar = new HBox(8, new Label("Yerleştirme:"), cbOgrenci, cbOda, btnYerlestir);
        VBox box = new VBox(10, aramaBar, tblOdalar, new Label("Yeni Oda Ekle:"), odaEkleBar, yerlesimBar);
        box.setPadding(new Insets(15));
        return new Tab("Odalar ve Yerleştirme", box);
    }

    private Tab izinYonetimSekmesi() {
        TableColumn<IzinTalebi, String> cId = new TableColumn<>("Talep ID");
        cId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        TableColumn<IzinTalebi, String> cOgr = new TableColumn<>("Öğrenci");
        cOgr.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOgrenciAdSoyad()));
        //TableColumn<IzinTalebi, String> cOgr = new TableColumn<>("Öğrenci ID");
        //cOgr.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getOgrenciId())));
        TableColumn<IzinTalebi, String> cTarih = new TableColumn<>("Tarih Aralığı");
        cTarih.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getBaslangicTarihi() + " / " + d.getValue().getBitisTarihi()));
        TableColumn<IzinTalebi, String> cNeden = new TableColumn<>("Neden");
        cNeden.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNeden()));
        TableColumn<IzinTalebi, String> cDurum = new TableColumn<>("Durum");
        cDurum.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDurumAdi()));
        tblIzinler.getColumns().addAll(cId, cOgr, cTarih, cNeden, cDurum);
        tblIzinler.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TextField txtAciklama = new TextField();
        txtAciklama.setPromptText("Personel açıklaması (isteğe bağlı)...");
        txtAciklama.setPrefWidth(300);
        Button btnOnayla = new Button("Onayla");
        Button btnReddet = new Button("Reddet");

        btnOnayla.setOnAction(e -> kararUygula(true, txtAciklama));
        btnReddet.setOnAction(e -> kararUygula(false, txtAciklama));

        // Tarih araligina gore izinli ogrenciler
        DatePicker dp1 = new DatePicker();
        DatePicker dp2 = new DatePicker();
        Button btnTarihFiltre = new Button("İzinli Öğrencileri Listele");
        btnTarihFiltre.setOnAction(e -> {
            try {
                if (dp1.getValue() == null || dp2.getValue() == null) return;
                List<String> liste = facade.tarihAraligiIzinliOgrenciler(dp1.getValue(), dp2.getValue());
                String metin = liste.isEmpty() ? "Bu tarih aralığında onaylı izinli öğrenci yok." : String.join("\n", liste);
                MainApp.uyariGoster(Alert.AlertType.INFORMATION, "İzinli Öğrenciler", metin);
            } catch (Exception ex) {
                MainApp.uyariGoster(Alert.AlertType.ERROR, "Hata", ex.getMessage());
            }
        });

        HBox kararBar = new HBox(8, txtAciklama, btnOnayla, btnReddet);
        HBox tarihBar = new HBox(8, new Label("Tarih Aralığı:"), dp1, dp2, btnTarihFiltre);
        VBox box = new VBox(10, tblIzinler, kararBar, tarihBar);
        box.setPadding(new Insets(15));
        return new Tab("İzin Talepleri", box);
    }

    private void ogrenciDetayPenceresiAc(Ogrenci ogr) {
        Stage pencere = new Stage();
        pencere.initModality(Modality.APPLICATION_MODAL);
        pencere.setTitle("Öğrenci Detayı ve İzin Geçmişi - " + ogr.getAd() + " " + ogr.getSoyad());

        // 1. Öğrenci Bilgileri Formu
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);

        TextField txtKullaniciAdi = new TextField(ogr.getKullaniciAdi());
        TextField txtAd = new TextField(ogr.getAd());
        TextField txtSoyad = new TextField(ogr.getSoyad());
        TextField txtOgrNo = new TextField(ogr.getOgrenciNo());
        TextField txtBolum = new TextField(ogr.getBolum());
        TextField txtEmail = new TextField(ogr.getEmail());
        TextField txtTelefon = new TextField(ogr.getTelefon());
        TextField txtAdres = new TextField(ogr.getAdres() != null ? ogr.getAdres() : "");
        PasswordField txtYeniSifre = new PasswordField();
        txtYeniSifre.setPromptText("Değiştirmek istemiyorsanız boş bırakın");

        form.addRow(0, new Label("Kullanıcı Adı:"), txtKullaniciAdi, new Label("Öğrenci No:"), txtOgrNo);
        form.addRow(1, new Label("Ad:"), txtAd, new Label("Soyad:"), txtSoyad);
        form.addRow(2, new Label("Bölüm:"), txtBolum, new Label("E-posta:"), txtEmail);
        form.addRow(3, new Label("Telefon:"), txtTelefon, new Label("Adres:"), txtAdres);
        form.addRow(4, new Label("Yeni Şifre:"), txtYeniSifre);

        Button btnKaydet = new Button("Bilgileri Güncelle");
        btnKaydet.setOnAction(e -> {
            try {
                facade.personelOgrenciGuncelle(
                        ogr.getId(),
                        txtKullaniciAdi.getText(),
                        txtAd.getText(),
                        txtSoyad.getText(),
                        txtOgrNo.getText(),
                        txtBolum.getText(),
                        txtEmail.getText(),
                        txtTelefon.getText(),
                        txtAdres.getText(),
                        txtYeniSifre.getText()
                );
                MainApp.uyariGoster(Alert.AlertType.INFORMATION, "Başarılı", "Öğrenci bilgileri güncellendi.");
                pencere.close();
            } catch (Exception ex) {
                MainApp.uyariGoster(Alert.AlertType.ERROR, "Hata", ex.getMessage());
            }
        });

        // 2. Aktif Oda Bilgisi
        Label lblOda = new Label();
        lblOda.setStyle("-fx-font-weight: bold;");
        try {
            lblOda.setText("Oda Bilgisi: " + facade.ogrenciOdaBilgisiGetir(ogr.getId()));
        } catch (Exception ex) {
            lblOda.setText("Oda bilgisi alınamadı.");
        }

        // 3. Öğrencinin İzin Geçmişi Tablosu
        TableView<IzinTalebi> tblGecmis = new TableView<>();
        TableColumn<IzinTalebi, String> cTarih = new TableColumn<>("Tarih Aralığı");
        cTarih.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getBaslangicTarihi() + " / " + d.getValue().getBitisTarihi()));

        TableColumn<IzinTalebi, String> cNeden = new TableColumn<>("Neden");
        cNeden.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNeden()));

        TableColumn<IzinTalebi, String> cDurum = new TableColumn<>("Durum");
        cDurum.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDurumAdi()));

        TableColumn<IzinTalebi, String> cAciklama = new TableColumn<>("Personel Açıklaması");
        cAciklama.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getPersonelAciklamasi() != null ? d.getValue().getPersonelAciklamasi() : "-"));

        tblGecmis.getColumns().addAll(cTarih, cNeden, cDurum, cAciklama);
        tblGecmis.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tblGecmis.setPrefHeight(220);

        try {
            tblGecmis.setItems(FXCollections.observableArrayList(
                    facade.ogrenciIzinTalepleriGetir(ogr.getId())));
        } catch (Exception ex) {
            MainApp.uyariGoster(Alert.AlertType.ERROR, "Hata", "İzin geçmişi yüklenemedi: " + ex.getMessage());
        }

        VBox icerik = new VBox(12,
                new Label("Öğrenci Bilgileri"), form, btnKaydet,
                new Separator(), lblOda,
                new Label("İzin Geçmişi"), tblGecmis);
        icerik.setPadding(new Insets(15));

        pencere.setScene(new Scene(icerik, 680, 520));
        pencere.showAndWait();
    }

    private void kararUygula(boolean onay, TextField txtAciklama) {
        IzinTalebi secili = tblIzinler.getSelectionModel().getSelectedItem();
        if (secili == null) {
            MainApp.uyariGoster(Alert.AlertType.WARNING, "Seçim Gerekli", "Lütfen tablodan bir izin talebi seçin.");
            return;
        }
        try {
            facade.izinTalebiKararVer(secili.getId(), onay, txtAciklama.getText());
            txtAciklama.clear();
            MainApp.uyariGoster(Alert.AlertType.INFORMATION, "Başarılı",
                    onay ? "İzin talebi onaylandı." : "İzin talebi reddedildi.");
        } catch (Exception ex) {
            // Onaylanmis veya reddedilmis bir talebe tekrar tiklanirsa State deseni burada hata verir
            MainApp.uyariGoster(Alert.AlertType.WARNING, "Durum Geçişi Hatası", ex.getMessage());
        }
    }

    private void tumTablolariYenile() {
        try {
            List<Ogrenci> ogrenciler = facade.tumOgrencileriGetir();
            List<Oda> odalar = facade.tumOdalariGetir();
            tblOgrenciler.setItems(FXCollections.observableArrayList(ogrenciler));
            tblOdalar.setItems(FXCollections.observableArrayList(odalar));
            tblIzinler.setItems(FXCollections.observableArrayList(facade.tumIzinTalepleriGetir(false)));
            cbOgrenci.setItems(FXCollections.observableArrayList(ogrenciler));
            cbOda.setItems(FXCollections.observableArrayList(odalar));
        } catch (Exception ex) {
            MainApp.uyariGoster(Alert.AlertType.ERROR, "Yenileme Hatası", ex.getMessage());
        }
    }
}