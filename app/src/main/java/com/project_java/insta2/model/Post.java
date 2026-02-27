package com.project_java.insta2.model;

import com.google.firebase.Timestamp;
import java.util.List;

public class Post {

    // 1. FİLTRELEME İÇİN GEREKLİ ALANLAR (AnaSayfaActivity'deki kodunuzdan)
    private String bolum;      // Bölüm filtresi için
    private String tip;        // "Gönderi" veya "Hikaye" filtresi için

    // 2. TEMEL İÇERİK ALANLARI (Sizin son gönderdiğiniz alanlar ve muhtemel resim URL'si)
    private String okulNo;     // Kullanıcıyı belirlemek için
    private String yorum;      // Yorum (açıklama)
    private String downloadurl; // Genellikle Base64 yerine Firebase Storage URL'si kullanılır
    private String imageBase64; // Sizin tanımladığınız alan

    // 3. İSTEĞE BAĞLI/STANDART ALANLAR (Genellikle bir sosyal medya postunda bulunur)
    private Timestamp date;
    private List<String> likes;

    // Diğer alanları (userFullName, documentId vb.) projenizin ihtiyacına göre ekleyebilirsiniz.

    // 1. GEREKLİ: Firebase için Boş Kurucu Metot
    public Post() {}

    // 2. İsteğe bağlı: Parametreli Kurucu Metot (Veri kaydederken kolaylık sağlar)
    public Post(String okulNo, String yorum, String tip, String imageBase64, String bolum, String downloadurl, Timestamp date) {
        this.okulNo = okulNo;
        this.yorum = yorum;
        this.tip = tip;
        this.imageBase64 = imageBase64;
        this.bolum = bolum;
        this.downloadurl = downloadurl;
        this.date = date;
    }

    // --- GETTER VE SETTER METOTLARI ---

    // FİLTRE ALANLARI
    public String getBolum() { return bolum; }
    public void setBolum(String bolum) { this.bolum = bolum; }

    public String getTip() { return tip; }
    public void setTip(String tip) { this.tip = tip; }

    // TEMEL ALANLAR
    public String getOkulNo() { return okulNo; }
    public void setOkulNo(String okulNo) { this.okulNo = okulNo; }

    public String getYorum() { return yorum; }
    public void setYorum(String yorum) { this.yorum = yorum; }

    public String getImageBase64() { return imageBase64; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }

    // STANDART ALANLAR
    public String getDownloadurl() { return downloadurl; }
    public void setDownloadurl(String downloadurl) { this.downloadurl = downloadurl; }

    public Timestamp getDate() { return date; }
    public void setDate(Timestamp date) { this.date = date; }

    public List<String> getLikes() { return likes; }
    public void setLikes(List<String> likes) { this.likes = likes; }
}